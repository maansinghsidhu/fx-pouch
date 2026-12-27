package com.northfield.fxpouch.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private object DataStoreRegistry {
    private val stores = ConcurrentHashMap<String, DataStore<Preferences>>()

    fun get(context: Context): DataStore<Preferences> {
        val appContext = context.applicationContext
        val key = appContext.filesDir.absolutePath
        return stores.getOrPut(key) {
            PreferenceDataStoreFactory.create(
                produceFile = { appContext.preferencesDataStoreFile("fxpouch_prefs") },
            )
        }
    }
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class AppPreferences(
    val activeTripId: String? = null,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val useDynamicColor: Boolean = false,
    val debugProOverride: Boolean = false,
    val playEntitledPro: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val widgetTripName: String = "",
    val widgetAllowanceLocal: Double = 0.0,
    val widgetCurrencyCode: String = "JPY",
    val widgetRunwayDays: Double = 0.0,
    val widgetMidRate: Double = 1.0,
    val widgetHomeCurrency: String = "USD",
) {
    val isProUnlocked: Boolean
        get() = playEntitledPro || debugProOverride
}

class PreferencesStore(context: Context) {

    private val dataStore: DataStore<Preferences> = DataStoreRegistry.get(context)

    private object Keys {
        val ACTIVE_TRIP_ID = stringPreferencesKey("active_trip_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEBUG_PRO_OVERRIDE = booleanPreferencesKey("debug_pro_override")
        val PLAY_ENTITLED_PRO = booleanPreferencesKey("play_entitled_pro")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val WIDGET_TRIP_NAME = stringPreferencesKey("widget_trip_name")
        val WIDGET_ALLOWANCE_LOCAL = doublePreferencesKey("widget_allowance_local")
        val WIDGET_CURRENCY_CODE = stringPreferencesKey("widget_currency_code")
        val WIDGET_RUNWAY_DAYS = doublePreferencesKey("widget_runway_days")
        val WIDGET_MID_RATE = doublePreferencesKey("widget_mid_rate")
        val WIDGET_HOME_CURRENCY = stringPreferencesKey("widget_home_currency")
        val WIDGET_REMAINING_DAYS = intPreferencesKey("widget_remaining_days")
    }

    val preferencesFlow: Flow<AppPreferences> = dataStore.data.map { prefs ->
        AppPreferences(
            activeTripId = prefs[Keys.ACTIVE_TRIP_ID],
            themePreference = prefs[Keys.THEME_MODE]?.let { raw ->
                runCatching { ThemePreference.valueOf(raw) }.getOrNull()
            } ?: ThemePreference.SYSTEM,
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            debugProOverride = prefs[Keys.DEBUG_PRO_OVERRIDE] ?: false,
            playEntitledPro = prefs[Keys.PLAY_ENTITLED_PRO] ?: false,
            lastSyncEpochMs = prefs[Keys.LAST_SYNC_MS] ?: 0L,
            widgetTripName = prefs[Keys.WIDGET_TRIP_NAME] ?: "",
            widgetAllowanceLocal = prefs[Keys.WIDGET_ALLOWANCE_LOCAL] ?: 0.0,
            widgetCurrencyCode = prefs[Keys.WIDGET_CURRENCY_CODE] ?: "JPY",
            widgetRunwayDays = prefs[Keys.WIDGET_RUNWAY_DAYS] ?: 0.0,
            widgetMidRate = prefs[Keys.WIDGET_MID_RATE] ?: 1.0,
            widgetHomeCurrency = prefs[Keys.WIDGET_HOME_CURRENCY] ?: "USD",
        )
    }

    suspend fun getSnapshot(): AppPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveTripId(tripId: String?) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            if (tripId.isNullOrBlank()) {
                prefs.remove(Keys.ACTIVE_TRIP_ID)
            } else {
                prefs[Keys.ACTIVE_TRIP_ID] = tripId
            }
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = theme.name
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setDebugProOverride(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.DEBUG_PRO_OVERRIDE] = enabled
        }
    }

    suspend fun setPlayEntitledPro(entitled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.PLAY_ENTITLED_PRO] = entitled
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MS] = epochMs
        }
    }

    suspend fun updateWidgetSnapshot(
        tripName: String,
        allowanceLocal: Double,
        currencyCode: String,
        runwayDays: Double,
        midRate: Double,
        homeCurrency: String,
        remainingDays: Int,
    ) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.WIDGET_TRIP_NAME] = tripName
            prefs[Keys.WIDGET_ALLOWANCE_LOCAL] = allowanceLocal
            prefs[Keys.WIDGET_CURRENCY_CODE] = currencyCode
            prefs[Keys.WIDGET_RUNWAY_DAYS] = runwayDays
            prefs[Keys.WIDGET_MID_RATE] = midRate
            prefs[Keys.WIDGET_HOME_CURRENCY] = homeCurrency
            prefs[Keys.WIDGET_REMAINING_DAYS] = remainingDays
        }
    }
}
