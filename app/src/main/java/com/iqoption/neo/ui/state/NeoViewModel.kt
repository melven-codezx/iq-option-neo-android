package com.iqoption.neo.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iqoption.neo.data.local.NeoLocalRepository
import com.iqoption.neo.domain.engine.DemoBotSimulator
import com.iqoption.neo.domain.engine.SeedTradeData
import com.iqoption.neo.domain.model.AccountMode
import com.iqoption.neo.domain.model.BotExecutionState
import com.iqoption.neo.domain.model.BotSettings
import com.iqoption.neo.domain.model.EquityTimeframe
import com.iqoption.neo.domain.model.NewsArticle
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
    val pendingVictoryTrade: TradeRecord? = null,
    val securityAlertMessage: String? = null
)

private data class QuadInput(
    val trades: List<TradeRecord>,
    val settings: BotSettings,
    val disabledIds: Set<String>,
    val timeframe: EquityTimeframe
)

class NeoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NeoLocalRepository(application.applicationContext)
    private val simulator = DemoBotSimulator()

    private val selectedTimeframe = MutableStateFlow(EquityTimeframe.D1)
    private val botRuntime = MutableStateFlow(BotRuntimeUiState())
    private val pendingVictoryTrade = MutableStateFlow<TradeRecord?>(null)
    private val securityAlertMessage = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null
    private var botLoopJob: Job? = null
    private var activeRiskManager: RiskManager? = null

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
            securityAlertMessage
        ) { runtime, victory, alert ->
            Triple(runtime, victory, alert)
        }
    ) { (trades, settings, disabledIds, timeframe), (runtime, victory, alert) ->

        val chronoTrades = trades.asReversed()
        val currentBal = chronoTrades.lastOrNull()?.balanceAfterUsd ?: SeedTradeData.INITIAL_REPORT_BALANCE
        val netPnl = RiskManager.round2(currentBal - SeedTradeData.INITIAL_REPORT_BALANCE)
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
            pendingVictoryTrade = victory,
            securityAlertMessage = alert
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NeoUiState()
    )

    fun selectEquityTimeframe(tf: EquityTimeframe) {
        selectedTimeframe.value = tf
    }

    fun startOrResumeBot() {
        val current = uiState.value
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")

        if (botRuntime.value.executionState == BotExecutionState.RUNNING) return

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
                    statusDetail = "Walk-Forward ativo: escaneando 25 ativos Turbo ≥ 84%"
                )
            }
        }

        botRuntime.value = botRuntime.value.copy(
            executionState = BotExecutionState.RUNNING,
            currentStakeUsd = rm.getStake(current.settings.minPayout),
            stopReason = null
        )

        startTimer()
        startSimulationLoop()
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

                    // Verifica imediatamente se o circuit breaker ou stop foi atingido após o resultado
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
        super.onCleared()
    }
}
