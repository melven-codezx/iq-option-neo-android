package com.iqoption.neo.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.iqoption.neo.domain.engine.SeedTradeData
import com.iqoption.neo.domain.model.BotSettings
import com.iqoption.neo.domain.model.TradeRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.neoDataStore: DataStore<Preferences> by preferencesDataStore(name = "iq_neo_demo_store")

class NeoLocalRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val BASE_STAKE = doublePreferencesKey("base_stake_usd")
        val STOP_LOSS_PCT = doublePreferencesKey("stop_loss_pct")
        val TAKE_PROFIT_PCT = doublePreferencesKey("take_profit_pct")
        val MAX_GALE = intPreferencesKey("max_gale_level")
        val SMART_MARTINGALE = booleanPreferencesKey("smart_martingale")
        val TICKET_MINUTES = intPreferencesKey("default_ticket_minutes")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val TRADES_JSON = stringPreferencesKey("trades_history_json")
        val DISABLED_STRATEGIES = stringSetPreferencesKey("disabled_strategy_ids")
    }

    val settingsFlow: Flow<BotSettings> = context.neoDataStore.data.map { prefs ->
        BotSettings(
            baseStakeUsd = prefs[Keys.BASE_STAKE] ?: 1.00,
            stopLossPct = prefs[Keys.STOP_LOSS_PCT] ?: 0.20,
            takeProfitPct = prefs[Keys.TAKE_PROFIT_PCT] ?: 0.25,
            maxGaleLevel = (prefs[Keys.MAX_GALE] ?: 2).coerceIn(0, 2),
            smartMartingaleEnabled = prefs[Keys.SMART_MARTINGALE] ?: true,
            defaultTicketMinutes = prefs[Keys.TICKET_MINUTES] ?: 1,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true
        )
    }

    val tradesFlow: Flow<List<TradeRecord>> = context.neoDataStore.data.map { prefs ->
        val raw = prefs[Keys.TRADES_JSON]
        if (raw.isNullOrBlank()) {
            SeedTradeData.initialAuditedTrades()
        } else {
            runCatching { json.decodeFromString<List<TradeRecord>>(raw) }
                .getOrElse { SeedTradeData.initialAuditedTrades() }
        }
    }

    val disabledStrategiesFlow: Flow<Set<String>> = context.neoDataStore.data.map { prefs ->
        prefs[Keys.DISABLED_STRATEGIES] ?: emptySet()
    }

    suspend fun saveSettings(settings: BotSettings) {
        context.neoDataStore.edit { prefs ->
            prefs[Keys.BASE_STAKE] = settings.baseStakeUsd.coerceIn(1.0, 25.0)
            prefs[Keys.STOP_LOSS_PCT] = settings.stopLossPct.coerceIn(0.05, 0.50)
            prefs[Keys.TAKE_PROFIT_PCT] = settings.takeProfitPct.coerceIn(0.05, 0.50)
            prefs[Keys.MAX_GALE] = settings.maxGaleLevel.coerceIn(0, 2)
            prefs[Keys.SMART_MARTINGALE] = settings.smartMartingaleEnabled
            prefs[Keys.TICKET_MINUTES] = if (settings.defaultTicketMinutes == 5) 5 else 1
            prefs[Keys.NOTIFICATIONS] = settings.notificationsEnabled
        }
    }

    suspend fun saveTrades(trades: List<TradeRecord>) {
        context.neoDataStore.edit { prefs ->
            prefs[Keys.TRADES_JSON] = json.encodeToString(trades)
        }
    }

    suspend fun resetToAuditedSeed() {
        context.neoDataStore.edit { prefs ->
            prefs[Keys.TRADES_JSON] = json.encodeToString(SeedTradeData.initialAuditedTrades())
        }
    }

    suspend fun toggleStrategy(strategyId: String, enabled: Boolean) {
        context.neoDataStore.edit { prefs ->
            val current = prefs[Keys.DISABLED_STRATEGIES]?.toMutableSet() ?: mutableSetOf()
            if (enabled) current.remove(strategyId) else current.add(strategyId)
            prefs[Keys.DISABLED_STRATEGIES] = current
        }
    }
}
