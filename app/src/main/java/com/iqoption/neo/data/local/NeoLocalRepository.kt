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
import com.iqoption.neo.domain.model.AppThemeOption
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
        val APP_THEME = stringPreferencesKey("app_theme_option")
        val TRADES_JSON = stringPreferencesKey("trades_history_json")
        val DISABLED_STRATEGIES = stringSetPreferencesKey("disabled_strategy_ids")
        val SAVED_EMAIL = stringPreferencesKey("saved_iq_email")
        val REMEMBER_EMAIL = booleanPreferencesKey("remember_iq_email")
    }

    val settingsFlow: Flow<BotSettings> = context.neoDataStore.data.map { prefs ->
        val themeRaw = prefs[Keys.APP_THEME] ?: AppThemeOption.NEO_DARK.name
        val theme = runCatching { AppThemeOption.valueOf(themeRaw) }
            .getOrDefault(AppThemeOption.NEO_DARK)

        BotSettings(
            baseStakeUsd = prefs[Keys.BASE_STAKE] ?: 1.00,
            stopLossPct = prefs[Keys.STOP_LOSS_PCT] ?: 0.20,
            takeProfitPct = prefs[Keys.TAKE_PROFIT_PCT] ?: 0.25,
            maxGaleLevel = (prefs[Keys.MAX_GALE] ?: 2).coerceIn(0, 2),
            smartMartingaleEnabled = prefs[Keys.SMART_MARTINGALE] ?: true,
            defaultTicketMinutes = prefs[Keys.TICKET_MINUTES] ?: 1,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            appTheme = theme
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

    val savedEmailFlow: Flow<Pair<String, Boolean>> = context.neoDataStore.data.map { prefs ->
        val email = prefs[Keys.SAVED_EMAIL] ?: ""
        val remember = prefs[Keys.REMEMBER_EMAIL] ?: true
        email to remember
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
            prefs[Keys.APP_THEME] = settings.appTheme.name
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

    suspend fun saveLoginPreference(email: String, remember: Boolean) {
        context.neoDataStore.edit { prefs ->
            prefs[Keys.REMEMBER_EMAIL] = remember
            prefs[Keys.SAVED_EMAIL] = if (remember) email.trim() else ""
        }
    }
}
