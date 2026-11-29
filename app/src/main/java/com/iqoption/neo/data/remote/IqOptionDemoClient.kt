package com.iqoption.neo.data.remote

import com.iqoption.neo.domain.engine.Candle
import com.iqoption.neo.domain.model.TradeDirection
import com.iqoption.neo.domain.model.TradeResult
import com.iqoption.neo.domain.risk.AccountSafetyGuard
import com.iqoption.neo.domain.risk.RealAccountBlockedException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

data class LiveTurboAsset(
    val activeId: Int,
    val name: String,
    val payout: Double
)

data class LiveOrderOutcome(
    val orderId: Long,
    val result: TradeResult,
    val profitUsd: Double
)

sealed class DemoConnectResult {
    data class Success(val balanceUsd: Double, val balanceId: Long, val userId: Long) : DemoConnectResult()
    data class Error(val message: String) : DemoConnectResult()
}

/**
 * Cliente nativo 100% Kotlin para a API HTTP + WebSocket da IQ Option,
 * travado exclusivamente na conta DEMO (PRACTICE, balance type == 4).
 */
class IqOptionDemoClient {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private val requestSeq = AtomicInteger(100)
    private val serverTimeSec = AtomicLong(System.currentTimeMillis() / 1000L)

    @Volatile
    private var practiceBalanceId: Long = -1L

    @Volatile
    private var currentDemoBalance: Double = 0.0

    @Volatile
    private var currentUserId: Long = 0L

    @Volatile
    private var lastEmail: String = ""

    @Volatile
    private var lastPassword: String = ""

    private var profileDeferred: CompletableDeferred<Boolean>? = null
    private var initAllDeferred: CompletableDeferred<JSONObject?>? = null
    private var candlesDeferred: CompletableDeferred<List<Candle>>? = null
    private val pendingOrderOpen = ConcurrentHashMap<String, CompletableDeferred<Pair<Long?, String?>>>()
    private val pendingOrderClose = ConcurrentHashMap<Long, CompletableDeferred<LiveOrderOutcome>>()

    val isConnected: Boolean
        get() = webSocket != null && practiceBalanceId > 0L

    fun currentBalance(): Double = currentDemoBalance

    suspend fun connectDemo(email: String, password: String): DemoConnectResult = withContext(Dispatchers.IO) {
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")
        disconnect()

        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return@withContext DemoConnectResult.Error("Informe seu e-mail e senha da IQ Option.")
        }

        val loginResult = performHttpLogin(cleanEmail, password)
        val ssid = loginResult.first
            ?: return@withContext DemoConnectResult.Error(loginResult.second ?: "Falha na autenticação.")

        lastEmail = cleanEmail
        lastPassword = password

        val deferred = CompletableDeferred<Boolean>()
        profileDeferred = deferred

        val wsRequest = Request.Builder()
            .url("wss://iqoption.com/echo/websocket")
            .build()

        webSocket = httpClient.newWebSocket(wsRequest, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val msg = JSONObject().apply {
                    put("name", "ssid")
                    put("msg", ssid)
                }
                webSocket.send(msg.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleWsMessage(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                profileDeferred?.complete(false)
                initAllDeferred?.complete(null)
                candlesDeferred?.complete(emptyList())
            }
        })

        val ok = withTimeoutOrNull(15_000L) { deferred.await() } ?: false
        if (!ok || practiceBalanceId <= 0L) {
            disconnect()
            return@withContext DemoConnectResult.Error(
                "Não foi possível validar o saldo DEMO (PRACTICE) na conta."
            )
        }

        DemoConnectResult.Success(
            balanceUsd = currentDemoBalance,
            balanceId = practiceBalanceId,
            userId = currentUserId
        )
    }

    suspend fun ensureConnected(): Boolean {
        if (isConnected) return true
        if (lastEmail.isBlank() || lastPassword.isBlank()) return false
        return connectDemo(lastEmail, lastPassword) is DemoConnectResult.Success
    }

    private fun performHttpLogin(email: String, password: String): Pair<String?, String?> {
        val payload = JSONObject().apply {
            put("identifier", email)
            put("password", password)
        }.toString()

        val req = Request.Builder()
            .url("https://auth.iqoption.com/api/v2/login")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .header("User-Agent", "Mozilla/5.0")
            .build()

        return try {
            httpClient.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(bodyStr) }.getOrNull()
                val code = json?.optString("code").orEmpty()
                when {
                    resp.isSuccessful && code == "success" && json?.has("ssid") == true -> {
                        json.getString("ssid") to null
                    }
                    code.contains("two_factor", ignoreCase = true) || code == "verify" -> {
                        null to "Conta possui 2FA ativo. Desative a verificação em 2 etapas na conta DEMO."
                    }
                    else -> {
                        val msg = json?.optString("message").takeUnless { it.isNullOrBlank() }
                            ?: "Credenciais inválidas ou bloqueio temporário (${resp.code})."
                        null to msg
                    }
                }
            }
        } catch (ex: Exception) {
            null to "Erro de rede ao conectar à IQ Option: ${ex.message ?: "sem conexão"}"
        }
    }

    private fun handleWsMessage(raw: String) {
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return
        val name = json.optString("name")

        when (name) {
            "timeSync" -> {
                val tsMs = json.optLong("msg", 0L)
                if (tsMs > 0L) serverTimeSec.set(tsMs / 1000L)
            }

            "profile" -> {
                val msg = json.optJSONObject("msg") ?: return
                currentUserId = msg.optLong("user_id", 0L)
                val balances = msg.optJSONArray("balances") ?: JSONArray()
                var foundPracticeId = -1L
                var foundPracticeAmount = 0.0
                for (i in 0 until balances.length()) {
                    val b = balances.optJSONObject(i) ?: continue
                    // type == 4 é EXCLUSIVAMENTE conta PRACTICE (DEMO); nunca aceitar type == 1 (REAL)
                    if (b.optInt("type", -1) == 4) {
                        foundPracticeId = b.optLong("id", -1L)
                        foundPracticeAmount = b.optDouble("amount", 0.0)
                        break
                    }
                }
                if (foundPracticeId <= 0L) {
                    profileDeferred?.complete(false)
                    throw RealAccountBlockedException(
                        "BLOQUEIO: Nenhum saldo DEMO (type=4) encontrado no perfil."
                    )
                }
                practiceBalanceId = foundPracticeId
                currentDemoBalance = foundPracticeAmount
                profileDeferred?.complete(true)
            }

            "balance-changed" -> {
                val curBal = json.optJSONObject("msg")?.optJSONObject("current_balance")
                if (curBal != null && curBal.optInt("type", -1) == 4 && curBal.optLong("id", -1L) == practiceBalanceId) {
                    currentDemoBalance = curBal.optDouble("amount", currentDemoBalance)
                }
            }

            "api_option_init_all_result" -> {
                initAllDeferred?.complete(json.optJSONObject("msg"))
            }

            "candles" -> {
                val arr = json.optJSONObject("msg")?.optJSONArray("candles") ?: JSONArray()
                val parsed = ArrayList<Candle>(arr.length())
                for (i in 0 until arr.length()) {
                    val c = arr.optJSONObject(i) ?: continue
                    parsed.add(
                        Candle(
                            fromSec = c.optLong("from", 0L),
                            toSec = c.optLong("to", 0L),
                            open = c.optDouble("open", 0.0),
                            close = c.optDouble("close", 0.0),
                            max = c.optDouble("max", 0.0),
                            min = c.optDouble("min", 0.0),
                            volume = c.optDouble("volume", 0.0)
                        )
                    )
                }
                candlesDeferred?.complete(parsed)
            }

            "option" -> {
                val reqId = json.optString("request_id")
                val msg = json.optJSONObject("msg")
                if (reqId.isNotBlank() && msg != null) {
                    val deferred = pendingOrderOpen[reqId]
                    if (deferred != null) {
                        val id = if (msg.has("id") && !msg.isNull("id")) msg.optLong("id", -1L) else -1L
                        if (id > 0L) {
                            deferred.complete(id to null)
                        } else {
                            deferred.complete(null to msg.optString("message", "Ordem rejeitada"))
                        }
                    }
                }
            }

            "socket-option-closed" -> {
                val msg = json.optJSONObject("msg") ?: return
                val id = msg.optLong("id", -1L)
                val balanceId = msg.optLong("user_balance_id", practiceBalanceId)
                if (balanceId != practiceBalanceId) return

                val winStr = msg.optString("win").lowercase()
                val stakeSum = msg.optDouble("sum", 0.0)
                val winAmount = msg.optDouble("win_amount", 0.0)
                val (result, profit) = when (winStr) {
                    "win" -> TradeResult.WIN to (winAmount - stakeSum)
                    "equal" -> TradeResult.TIE to 0.0
                    else -> TradeResult.LOSS to (-stakeSum)
                }
                currentDemoBalance += when (result) {
                    TradeResult.WIN -> profit
                    TradeResult.LOSS -> profit
                    TradeResult.TIE -> 0.0
                }
                pendingOrderClose[id]?.complete(
                    LiveOrderOutcome(
                        orderId = id,
                        result = result,
                        profitUsd = profit
                    )
                )
            }
        }
    }

    suspend fun fetchOpenTurboAssets(minPayout: Double = 0.84): List<LiveTurboAsset> = withContext(Dispatchers.IO) {
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")
        val ws = webSocket ?: return@withContext emptyList()
        val deferred = CompletableDeferred<JSONObject?>()
        initAllDeferred = deferred

        ws.send(
            JSONObject().apply {
                put("name", "api_option_init_all")
                put("msg", "")
            }.toString()
        )

        val msg = withTimeoutOrNull(12_000L) { deferred.await() } ?: return@withContext emptyList()
        val actives = msg.optJSONObject("result")
            ?.optJSONObject("turbo")
            ?.optJSONObject("actives")
            ?: return@withContext emptyList()

        val list = mutableListOf<LiveTurboAsset>()
        val keys = actives.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val item = actives.optJSONObject(key) ?: continue
            val enabled = item.optBoolean("enabled", false)
            val suspended = item.optBoolean("is_suspended", false)
            if (!enabled || suspended) continue

            val rawName = item.optString("name", "")
            val cleanName = if (rawName.contains('.')) rawName.substringAfter('.') else rawName
            val activeId = item.optInt("id", key.toIntOrNull() ?: -1)
            val commission = item.optJSONObject("option")
                ?.optJSONObject("profit")
                ?.optDouble("commission", 100.0) ?: 100.0
            val payout = (100.0 - commission) / 100.0

            if (activeId > 0 && cleanName.isNotBlank() && payout >= minPayout) {
                list.add(LiveTurboAsset(activeId = activeId, name = cleanName, payout = payout))
            }
        }
        list.sortedByDescending { it.payout }
    }

    suspend fun fetchClosedCandles(
        activeId: Int,
        timeframeSec: Int,
        count: Int = 120
    ): List<Candle> = withContext(Dispatchers.IO) {
        val ws = webSocket ?: return@withContext emptyList()
        val deferred = CompletableDeferred<List<Candle>>()
        candlesDeferred = deferred

        val nowSec = serverTimeSec.get()
        val req = JSONObject().apply {
            put("name", "sendMessage")
            put(
                "msg",
                JSONObject().apply {
                    put("name", "get-candles")
                    put("version", "2.0")
                    put(
                        "body",
                        JSONObject().apply {
                            put("active_id", activeId)
                            put("split_normalization", true)
                            put("size", timeframeSec)
                            put("to", nowSec)
                            put("count", count)
                            put("", activeId)
                        }
                    )
                }
            )
        }
        ws.send(req.toString())

        val all = withTimeoutOrNull(10_000L) { deferred.await() } ?: emptyList()
        val latestServer = serverTimeSec.get()
        all.filter { it.toSec <= latestServer }
    }

    suspend fun buyBinaryDemo(
        activeId: Int,
        direction: TradeDirection,
        amount: Double,
        expirationMinutes: Int
    ): Pair<Long?, String?> = withContext(Dispatchers.IO) {
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")
        val balId = practiceBalanceId
        if (balId <= 0L) {
            throw RealAccountBlockedException("Saldo PRACTICE inválido para abertura de ordem.")
        }
        val ws = webSocket ?: return@withContext (null to "WebSocket desconectado.")

        val srv = serverTimeSec.get()
        val dur = expirationMinutes.coerceIn(1, 5)
        val expEpoch = if ((srv % 60L) > 30L) {
            srv - (srv % 60L) + 60L * (dur + 1)
        } else {
            srv - (srv % 60L) + 60L * dur
        }

        val reqId = requestSeq.incrementAndGet().toString()
        val openDeferred = CompletableDeferred<Pair<Long?, String?>>()
        pendingOrderOpen[reqId] = openDeferred

        val payload = JSONObject().apply {
            put("name", "sendMessage")
            put("request_id", reqId)
            put(
                "msg",
                JSONObject().apply {
                    put("name", "binary-options.open-option")
                    put("version", "1.0")
                    put(
                        "body",
                        JSONObject().apply {
                            put("price", amount)
                            put("active_id", activeId)
                            put("expired", expEpoch)
                            put("direction", direction.name.lowercase())
                            put("option_type_id", 3) // Turbo (1–5 min)
                            put("user_balance_id", balId) // Exclusivo DEMO (type == 4)
                        }
                    )
                }
            )
        }
        ws.send(payload.toString())

        val result = withTimeoutOrNull(8_000L) { openDeferred.await() }
            ?: (null to "Timeout na confirmação da ordem DEMO.")
        pendingOrderOpen.remove(reqId)
        result
    }

    suspend fun awaitOrderResult(orderId: Long, expirationMinutes: Int): LiveOrderOutcome? =
        withContext(Dispatchers.IO) {
            val deferred = pendingOrderClose.getOrPut(orderId) { CompletableDeferred() }
            val waitMs = (expirationMinutes * 60_000L) + 35_000L
            val out = withTimeoutOrNull(waitMs) { deferred.await() }
            pendingOrderClose.remove(orderId)
            out
        }

    fun disconnect() {
        runCatching { webSocket?.close(1000, "Session closed") }
        webSocket = null
        practiceBalanceId = -1L
        profileDeferred = null
        initAllDeferred = null
        candlesDeferred = null
        pendingOrderOpen.clear()
        pendingOrderClose.clear()
    }
}
