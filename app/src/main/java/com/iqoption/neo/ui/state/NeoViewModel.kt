package com.iqoption.neo.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iqoption.neo.data.local.NeoLocalRepository
import com.iqoption.neo.data.remote.DemoConnectResult
import com.iqoption.neo.data.remote.IqOptionDemoClient
import com.iqoption.neo.data.remote.LiveTurboAsset
import com.iqoption.neo.domain.engine.DemoBotSimulator
import com.iqoption.neo.domain.engine.KotlinStrategyEngine
import com.iqoption.neo.domain.engine.SeedTradeData
import com.iqoption.neo.domain.model.AccountMode
import com.iqoption.neo.domain.model.BotExecutionState
import com.iqoption.neo.domain.model.BotSettings
import com.iqoption.neo.domain.model.EquityTimeframe
import com.iqoption.neo.domain.model.NewsArticle
import com.iqoption.neo.domain.model.SessionConnectionMode
import com.iqoption.neo.domain.model.TradeRecord
import com.iqoption.neo.domain.model.TradeResult
import com.iqoption.neo.domain.model.TradingStrategyInfo
import com.iqoption.neo.domain.risk.AccountSafetyGuard
import com.iqoption.neo.domain.risk.RiskManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BotRuntimeUiState(
    val executionState: BotExecutionState = BotExecutionState.IDLE,
    val elapsedSeconds: Long = 0L,
    val currentStakeUsd: Double = 1.00,
    val currentGaleLevel: Int = 0,
    val statusDetail: String = "Pronto para escanear ativos OTC (payout ≥ 84%)",
    val sessionTrades: Int = 0,
    val sessionPnl: Double = 0.0,
    val stopReason: String? = null
)

data class LoginUiState(
    val savedEmail: String = "",
    val rememberEmail: Boolean = true,
    val isConnecting: Boolean = false,
    val errorMessage: String? = null,
    val connectionMode: SessionConnectionMode = SessionConnectionMode.NONE,
    val liveDemoBalanceUsd: Double? = null
)

data class NeoUiState(
    val accountMode: AccountMode = AccountSafetyGuard.lockedMode,
    val demoBalanceUsd: Double = 53.54,
    val netProfitUsd: Double = 9.66,
    val netProfitPct: Double = 22.01,
    val winRatePct: Double = 63.2,
    val totalTrades: Int = 38,
    val selectedTimeframe: EquityTimeframe = EquityTimeframe.D1,
    val equityPoints: List<Double> = listOf(43.88, 53.54),
    val trades: List<TradeRecord> = emptyList(),
    val strategies: List<TradingStrategyInfo> = SeedTradeData.initialStrategies(),
    val bestStrategy: TradingStrategyInfo? = null,
    val news: List<NewsArticle> = SeedTradeData.initialNews(),
    val settings: BotSettings = BotSettings(),
    val botRuntime: BotRuntimeUiState = BotRuntimeUiState(),
    val loginState: LoginUiState = LoginUiState(),
    val pendingVictoryTrade: TradeRecord? = null,
    val securityAlertMessage: String? = null
)

private data class QuadInput(
    val trades: List<TradeRecord>,
    val settings: BotSettings,
    val disabledIds: Set<String>,
    val timeframe: EquityTimeframe
)

private data class RuntimeBundle(
    val runtime: BotRuntimeUiState,
    val victory: TradeRecord?,
    val alert: String?,
    val login: LoginUiState
)

class NeoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NeoLocalRepository(application.applicationContext)
    private val iqClient = IqOptionDemoClient()
    private val simulator = DemoBotSimulator()

    private val selectedTimeframe = MutableStateFlow(EquityTimeframe.D1)
    private val botRuntime = MutableStateFlow(BotRuntimeUiState())
    private val pendingVictoryTrade = MutableStateFlow<TradeRecord?>(null)
    private val securityAlertMessage = MutableStateFlow<String?>(null)
    private val loginUiState = MutableStateFlow(LoginUiState())

    private var timerJob: Job? = null
    private var botLoopJob: Job? = null
    private var activeRiskManager: RiskManager? = null

    init {
        viewModelScope.launch {
            repository.savedEmailFlow.collect { (email, remember) ->
                loginUiState.value = loginUiState.value.copy(
                    savedEmail = email,
                    rememberEmail = remember
                )
            }
        }
    }

    val uiState: StateFlow<NeoUiState> = combine(
        combine(
            repository.tradesFlow,
            repository.settingsFlow,
            repository.disabledStrategiesFlow,
            selectedTimeframe
        ) { trades, settings, disabledIds, timeframe ->
            QuadInput(trades, settings, disabledIds, timeframe)
        },
        combine(
            botRuntime,
            pendingVictoryTrade,
            securityAlertMessage,
            loginUiState
        ) { runtime, victory, alert, login ->
            RuntimeBundle(runtime, victory, alert, login)
        }
    ) { (trades, settings, disabledIds, timeframe), (runtime, victory, alert, login) ->

        val chronoTrades = trades.asReversed()
        val offlineBal = chronoTrades.lastOrNull()?.balanceAfterUsd ?: SeedTradeData.INITIAL_REPORT_BALANCE
        val currentBal = if (login.connectionMode == SessionConnectionMode.LIVE_IQ_DEMO && login.liveDemoBalanceUsd != null) {
            login.liveDemoBalanceUsd
        } else {
            offlineBal
        }
        val netPnl = RiskManager.round2(offlineBal - SeedTradeData.INITIAL_REPORT_BALANCE)
        val netPct = (netPnl / SeedTradeData.INITIAL_REPORT_BALANCE) * 100.0

        val wins = trades.count { it.result == TradeResult.WIN }
        val losses = trades.count { it.result == TradeResult.LOSS }
        val decided = wins + losses
        val wr = if (decided == 0) 0.0 else (wins.toDouble() / decided) * 100.0

        val fullCurve = buildList {
            add(SeedTradeData.INITIAL_REPORT_BALANCE)
            chronoTrades.forEach { add(it.balanceAfterUsd) }
        }
        val filteredCurve = when (timeframe) {
            EquityTimeframe.H1 -> fullCurve.takeLast(8)
            EquityTimeframe.D1 -> fullCurve.takeLast(20)
            EquityTimeframe.W1 -> fullCurve
            EquityTimeframe.M1 -> fullCurve
        }.let { if (it.size < 2) fullCurve else it }

        val dynamicStrategies = SeedTradeData.initialStrategies().map { base ->
            val stratTrades = trades.filter { it.strategyId == base.id }
            val sWins = stratTrades.count { it.result == TradeResult.WIN }
            val sLosses = stratTrades.count { it.result == TradeResult.LOSS }
            val sTotal = stratTrades.size
            val sWr = if (sWins + sLosses > 0) (sWins.toDouble() / (sWins + sLosses)) * 100.0 else base.winRatePct
            val sPnl = RiskManager.round2(stratTrades.sumOf { it.profitUsd })
            base.copy(
                totalTrades = sTotal,
                wins = sWins,
                losses = sLosses,
                winRatePct = sWr,
                netProfitUsd = sPnl,
                isEnabled = base.id !in disabledIds
            )
        }
        val leader = dynamicStrategies
            .filter { it.totalTrades > 0 }
            .maxByOrNull { it.netProfitUsd }
            ?: dynamicStrategies.firstOrNull()

        val updatedStrategies = dynamicStrategies.map {
            it.copy(isBestStrategy = it.id == leader?.id)
        }

        NeoUiState(
            accountMode = AccountSafetyGuard.enforceDemoOnly("PRACTICE"),
            demoBalanceUsd = currentBal,
            netProfitUsd = netPnl,
            netProfitPct = netPct,
            winRatePct = wr,
            totalTrades = trades.size,
            selectedTimeframe = timeframe,
            equityPoints = filteredCurve,
            trades = trades,
            strategies = updatedStrategies,
            bestStrategy = updatedStrategies.firstOrNull { it.isBestStrategy },
            settings = settings,
            botRuntime = runtime,
            loginState = login,
            pendingVictoryTrade = victory,
            securityAlertMessage = alert
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NeoUiState()
    )

    fun loginToIqDemo(
        email: String,
        password: String,
        rememberEmail: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            AccountSafetyGuard.enforceDemoOnly("PRACTICE")
            repository.saveLoginPreference(email, rememberEmail)
            loginUiState.value = loginUiState.value.copy(isConnecting = true, errorMessage = null)

            when (val res = iqClient.connectDemo(email, password)) {
                is DemoConnectResult.Success -> {
                    loginUiState.value = loginUiState.value.copy(
                        isConnecting = false,
                        errorMessage = null,
                        connectionMode = SessionConnectionMode.LIVE_IQ_DEMO,
                        liveDemoBalanceUsd = res.balanceUsd
                    )
                    onSuccess()
                }
                is DemoConnectResult.Error -> {
                    loginUiState.value = loginUiState.value.copy(
                        isConnecting = false,
                        errorMessage = res.message
                    )
                }
            }
        }
    }

    fun continueInOfflineSimulator(onSuccess: () -> Unit) {
        iqClient.disconnect()
        loginUiState.value = loginUiState.value.copy(
            isConnecting = false,
            errorMessage = null,
            connectionMode = SessionConnectionMode.OFFLINE_SIMULATOR,
            liveDemoBalanceUsd = null
        )
        onSuccess()
    }

    fun logoutToLogin() {
        stopAllBot()
        iqClient.disconnect()
        loginUiState.value = loginUiState.value.copy(
            connectionMode = SessionConnectionMode.NONE,
            liveDemoBalanceUsd = null,
            errorMessage = null
        )
    }

    fun selectEquityTimeframe(tf: EquityTimeframe) {
        selectedTimeframe.value = tf
    }

    fun startOrResumeBot() {
        val current = uiState.value
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")

        if (botRuntime.value.executionState == BotExecutionState.RUNNING) return

        val isLiveApi = current.loginState.connectionMode == SessionConnectionMode.LIVE_IQ_DEMO
        val rm = if (botRuntime.value.executionState == BotExecutionState.PAUSED && activeRiskManager != null) {
            activeRiskManager!!
        } else {
            simulator.createRiskManager(current.demoBalanceUsd, current.settings).also {
                activeRiskManager = it
                botRuntime.value = BotRuntimeUiState(
                    executionState = BotExecutionState.RUNNING,
                    elapsedSeconds = 0L,
                    currentStakeUsd = it.getStake(current.settings.minPayout),
                    currentGaleLevel = 0,
                    statusDetail = if (isLiveApi) {
                        "Conectado à IQ Option DEMO — buscando ativos abertos..."
                    } else {
                        "Walk-Forward ativo: escaneando ativos OTC ≥ 84%"
                    }
                )
            }
        }

        botRuntime.value = botRuntime.value.copy(
            executionState = BotExecutionState.RUNNING,
            currentStakeUsd = rm.getStake(current.settings.minPayout),
            stopReason = null
        )

        startTimer()
        if (isLiveApi) {
            startLiveIqDemoLoop()
        } else {
            startSimulationLoop()
        }
    }

    fun pauseBot() {
        if (botRuntime.value.executionState != BotExecutionState.RUNNING) return
        timerJob?.cancel()
        botLoopJob?.cancel()
        botRuntime.value = botRuntime.value.copy(
            executionState = BotExecutionState.PAUSED,
            statusDetail = "Bot pausado pelo supervisor (posição segura em DEMO)"
        )
    }

    fun stopAllBot() {
        timerJob?.cancel()
        botLoopJob?.cancel()
        activeRiskManager = null
        botRuntime.value = BotRuntimeUiState(
            executionState = BotExecutionState.IDLE,
            elapsedSeconds = 0L,
            currentStakeUsd = uiState.value.settings.baseStakeUsd,
            statusDetail = "Sessão encerrada pelo supervisor"
        )
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (botRuntime.value.executionState == BotExecutionState.RUNNING) {
                delay(1_000L)
                botRuntime.value = botRuntime.value.copy(
                    elapsedSeconds = botRuntime.value.elapsedSeconds + 1L
                )
            }
        }
    }

    /**
     * Loop real conectado via WebSocket na conta DEMO (PRACTICE) da IQ Option:
     * busca ativos Turbo abertos >= 84%, analisa candles fechados pelas estratégias
     * ativas e envia ordens automáticas exclusivamente na carteira PRACTICE.
     */
    private fun startLiveIqDemoLoop() {
        botLoopJob?.cancel()
        botLoopJob = viewModelScope.launch {
            var watchlist: List<Pair<LiveTurboAsset, String>> = emptyList()
            var lastScanMs = 0L

            while (botRuntime.value.executionState == BotExecutionState.RUNNING) {
                val snapshot = uiState.value
                val rm = activeRiskManager ?: break
                val enabledIds = snapshot.strategies.filter { it.isEnabled }.map { it.id }
                if (enabledIds.isEmpty()) {
                    botRuntime.value = botRuntime.value.copy(
                        statusDetail = "Ative ao menos 1 estratégia na aba Estratégias."
                    )
                    delay(2_000L)
                    continue
                }

                if (!iqClient.ensureConnected()) {
                    botRuntime.value = botRuntime.value.copy(
                        statusDetail = "Reconectando WebSocket DEMO da IQ Option..."
                    )
                    delay(3_000L)
                    continue
                }

                val nowMs = System.currentTimeMillis()
                if (watchlist.isEmpty() || nowMs - lastScanMs > 900_000L) {
                    botRuntime.value = botRuntime.value.copy(
                        statusDetail = "Escaneando ativos Turbo abertos (payout ≥ ${(snapshot.settings.minPayout * 100).toInt()}%)..."
                    )
                    val openAssets = iqClient.fetchOpenTurboAssets(snapshot.settings.minPayout).take(14)
                    val qualified = mutableListOf<Triple<LiveTurboAsset, String, Double>>()
                    val tfSec = snapshot.settings.defaultTicketMinutes * 60

                    for (asset in openAssets) {
                        if (botRuntime.value.executionState != BotExecutionState.RUNNING) break
                        val candles = iqClient.fetchClosedCandles(asset.activeId, tfSec, count = 200)
                        if (candles.size < 100) continue
                        for (stratId in enabledIds) {
                            val wf = KotlinStrategyEngine.evaluateWalkForward(
                                strategyId = stratId,
                                candles = candles,
                                payout = asset.payout,
                                candleMinutes = snapshot.settings.defaultTicketMinutes
                            )
                            if (wf != null) {
                                qualified.add(Triple(asset, stratId, wf.score))
                            }
                        }
                    }

                    watchlist = if (qualified.isNotEmpty()) {
                        qualified.sortedByDescending { it.third }
                            .distinctBy { it.first.activeId }
                            .take(8)
                            .map { it.first to it.second }
                    } else {
                        // Fallback seguro: monitora ativos de maior payout com a estratégia líder
                        openAssets.take(6).map { it to enabledIds.first() }
                    }
                    lastScanMs = System.currentTimeMillis()
                }

                if (watchlist.isEmpty()) {
                    botRuntime.value = botRuntime.value.copy(
                        statusDetail = "Nenhum ativo Turbo aberto com payout ≥ ${(snapshot.settings.minPayout * 100).toInt()}%."
                    )
                    delay(5_000L)
                    continue
                }

                var executedThisCycle = false
                val tfSec = snapshot.settings.defaultTicketMinutes * 60

                for ((asset, stratId) in watchlist) {
                    if (botRuntime.value.executionState != BotExecutionState.RUNNING) break

                    val nowSec = System.currentTimeMillis() / 1000L
                    val gate = rm.canTrade(asset.payout, asset.name, nowSec)
                    if (!gate.allowed) {
                        if (gate.reason.contains("Cooldown")) continue
                        timerJob?.cancel()
                        botRuntime.value = botRuntime.value.copy(
                            executionState = BotExecutionState.STOPPED_BY_RISK,
                            statusDetail = gate.reason,
                            stopReason = gate.reason
                        )
                        return@launch
                    }

                    botRuntime.value = botRuntime.value.copy(
                        statusDetail = "Analisando ${asset.name} (${(asset.payout * 100).toInt()}%)..."
                    )
                    val candles = iqClient.fetchClosedCandles(asset.activeId, tfSec, count = 120)
                    val signal = KotlinStrategyEngine.analyze(
                        strategyId = stratId,
                        candles = candles,
                        expirationMinutes = snapshot.settings.defaultTicketMinutes
                    ) ?: continue

                    val galeBefore = rm.stats.galeLevel
                    val stake = rm.getStake(asset.payout)
                    botRuntime.value = botRuntime.value.copy(
                        currentStakeUsd = stake,
                        currentGaleLevel = galeBefore,
                        statusDetail = "Enviando ordem DEMO ${asset.name} (${signal.direction.name} • $${"%.2f".format(stake)})..."
                    )

                    val (orderId, errMsg) = iqClient.buyBinaryDemo(
                        activeId = asset.activeId,
                        direction = signal.direction,
                        amount = stake,
                        expirationMinutes = signal.expirationMinutes
                    )
                    if (orderId == null) {
                        botRuntime.value = botRuntime.value.copy(
                            statusDetail = errMsg ?: "Ordem recusada pela corretora"
                        )
                        delay(1_500L)
                        continue
                    }

                    botRuntime.value = botRuntime.value.copy(
                        statusDetail = "Ordem DEMO #$orderId aberta em ${asset.name}. Aguardando expiração..."
                    )
                    val outcome = iqClient.awaitOrderResult(orderId, signal.expirationMinutes)
                    if (outcome != null) {
                        rm.recordResult(
                            result = outcome.result,
                            profitUsd = outcome.profitUsd,
                            asset = asset.name,
                            nowEpochSec = System.currentTimeMillis() / 1000L
                        )
                        val liveBal = RiskManager.round2(iqClient.currentBalance())
                        loginUiState.value = loginUiState.value.copy(liveDemoBalanceUsd = liveBal)

                        val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        val record = TradeRecord(
                            id = orderId,
                            timestampLabel = timeLabel,
                            epochMillis = System.currentTimeMillis(),
                            asset = asset.name,
                            timeframeMinutes = signal.expirationMinutes,
                            strategyId = signal.strategyId,
                            strategyDisplayName = signal.strategyDisplayName,
                            direction = signal.direction,
                            stakeUsd = stake,
                            galeLevel = galeBefore,
                            payout = asset.payout,
                            result = outcome.result,
                            profitUsd = RiskManager.round2(outcome.profitUsd),
                            balanceAfterUsd = liveBal,
                            reason = signal.reason
                        )
                        repository.saveTrades(listOf(record) + uiState.value.trades)

                        botRuntime.value = botRuntime.value.copy(
                            currentStakeUsd = rm.getStake(snapshot.settings.minPayout),
                            currentGaleLevel = rm.stats.galeLevel,
                            sessionTrades = rm.stats.tradesCount,
                            sessionPnl = rm.stats.netProfit,
                            statusDetail = if (outcome.result == TradeResult.WIN) {
                                "WIN real DEMO em ${asset.name}: +$${"%.2f".format(outcome.profitUsd)}"
                            } else {
                                "LOSS em ${asset.name} -> próximo nível G${rm.stats.galeLevel}"
                            }
                        )
                        if (outcome.result == TradeResult.WIN && snapshot.settings.notificationsEnabled) {
                            pendingVictoryTrade.value = record
                        }

                        val postGate = rm.canTrade(snapshot.settings.minPayout)
                        if (!postGate.allowed) {
                            timerJob?.cancel()
                            botRuntime.value = botRuntime.value.copy(
                                executionState = BotExecutionState.STOPPED_BY_RISK,
                                statusDetail = postGate.reason,
                                stopReason = postGate.reason
                            )
                            return@launch
                        }
                        executedThisCycle = true
                        break
                    }
                }

                if (!executedThisCycle) {
                    delay(4_000L)
                }
            }
        }
    }

    private fun startSimulationLoop() {
        botLoopJob?.cancel()
        botLoopJob = viewModelScope.launch {
            while (botRuntime.value.executionState == BotExecutionState.RUNNING) {
                val snapshot = uiState.value
                val enabled = snapshot.strategies.filter { it.isEnabled }
                val (candidate, strategy) = simulator.pickQualifiedPair(
                    enabledStrategies = enabled,
                    defaultTicketMinutes = snapshot.settings.defaultTicketMinutes
                )
                val rm = activeRiskManager ?: break

                botRuntime.value = botRuntime.value.copy(
                    statusDetail = "Analisando ${candidate.asset} (${strategy.displayName})..."
                )
                delay(2_200L)
                if (botRuntime.value.executionState != BotExecutionState.RUNNING) break

                val nowSec = System.currentTimeMillis() / 1000L
                val gate = rm.canTrade(candidate.payout, candidate.asset, nowSec)
                if (!gate.allowed) {
                    if (gate.reason.contains("Cooldown")) {
                        botRuntime.value = botRuntime.value.copy(statusDetail = gate.reason)
                        delay(1_200L)
                        continue
                    }
                    timerJob?.cancel()
                    botRuntime.value = botRuntime.value.copy(
                        executionState = BotExecutionState.STOPPED_BY_RISK,
                        statusDetail = gate.reason,
                        stopReason = gate.reason
                    )
                    break
                }

                val galeBefore = rm.stats.galeLevel
                val stakeUsed = rm.getStake(candidate.payout)
                botRuntime.value = botRuntime.value.copy(
                    currentStakeUsd = stakeUsed,
                    currentGaleLevel = galeBefore,
                    statusDetail = "Ordem DEMO ${candidate.asset} (G$galeBefore • $${"%.2f".format(stakeUsed)})..."
                )
                delay(2_500L)
                if (botRuntime.value.executionState != BotExecutionState.RUNNING) break

                val nextId = (snapshot.trades.maxOfOrNull { it.id } ?: 0L) + 1L
                val record = simulator.executeSimulatedTrade(
                    nextTradeId = nextId,
                    riskManager = rm,
                    candidate = candidate,
                    strategy = strategy,
                    nowEpochSec = System.currentTimeMillis() / 1000L
                )

                if (record != null) {
                    val updatedTrades = listOf(record) + snapshot.trades
                    repository.saveTrades(updatedTrades)

                    val nextStake = rm.getStake(snapshot.settings.minPayout)
                    botRuntime.value = botRuntime.value.copy(
                        currentStakeUsd = nextStake,
                        currentGaleLevel = rm.stats.galeLevel,
                        sessionTrades = rm.stats.tradesCount,
                        sessionPnl = rm.stats.netProfit,
                        statusDetail = if (record.result == TradeResult.WIN) {
                            "WIN em ${record.asset}: +$${"%.2f".format(record.profitUsd)}"
                        } else {
                            "LOSS em ${record.asset} -> próximo nível G${rm.stats.galeLevel}"
                        }
                    )

                    if (record.result == TradeResult.WIN && snapshot.settings.notificationsEnabled) {
                        pendingVictoryTrade.value = record
                    }

                    val postGate = rm.canTrade(snapshot.settings.minPayout)
                    if (!postGate.allowed) {
                        timerJob?.cancel()
                        botRuntime.value = botRuntime.value.copy(
                            executionState = BotExecutionState.STOPPED_BY_RISK,
                            statusDetail = postGate.reason,
                            stopReason = postGate.reason
                        )
                        break
                    }
                }
            }
        }
    }

    fun dismissVictoryModal() {
        pendingVictoryTrade.value = null
    }

    fun toggleStrategy(strategyId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleStrategy(strategyId, enabled)
        }
    }

    fun updateSettings(transform: (BotSettings) -> BotSettings) {
        viewModelScope.launch {
            repository.saveSettings(transform(uiState.value.settings))
        }
    }

    fun resetHistoryToAuditedBaseline() {
        viewModelScope.launch {
            stopAllBot()
            repository.resetToAuditedSeed()
        }
    }

    fun attemptSwitchToRealAccountBlocked() {
        try {
            AccountSafetyGuard.enforceDemoOnly("REAL")
        } catch (ex: Exception) {
            securityAlertMessage.value = ex.message
        }
    }

    fun clearSecurityAlert() {
        securityAlertMessage.value = null
    }

    override fun onCleared() {
        timerJob?.cancel()
        botLoopJob?.cancel()
        iqClient.disconnect()
        super.onCleared()
    }
}
