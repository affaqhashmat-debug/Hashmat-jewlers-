package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PakistanCity
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hashmat_prefs")

data class UserSettings(
    val selectedCity: PakistanCity = PakistanCity.KARACHI,
    val useCustomShopRate: Boolean = false,
    val custom24kTolaPkr: Double = 285000.0,
    val themePreference: ThemePreference = ThemePreference.DARK,
    val defaultMakingPerGramPkr: Double = 1800.0
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val USE_CUSTOM_RATE = booleanPreferencesKey("use_custom_rate")
        val CUSTOM_24K_TOLA = doublePreferencesKey("custom_24k_tola")
        val THEME_PREF = stringPreferencesKey("theme_pref")
        val DEFAULT_MAKING_PER_GRAM = doublePreferencesKey("default_making_per_gram")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val cityName = prefs[Keys.SELECTED_CITY] ?: PakistanCity.KARACHI.name
        val city = PakistanCity.entries.firstOrNull { it.name == cityName } ?: PakistanCity.KARACHI
        val themeName = prefs[Keys.THEME_PREF] ?: ThemePreference.DARK.name
        val theme = ThemePreference.entries.firstOrNull { it.name == themeName } ?: ThemePreference.DARK

        UserSettings(
            selectedCity = city,
            useCustomShopRate = prefs[Keys.USE_CUSTOM_RATE] ?: false,
            custom24kTolaPkr = prefs[Keys.CUSTOM_24K_TOLA] ?: 285000.0,
            themePreference = theme,
            defaultMakingPerGramPkr = prefs[Keys.DEFAULT_MAKING_PER_GRAM] ?: 1800.0
        )
    }

    suspend fun setSelectedCity(city: PakistanCity) {
        context.dataStore.edit { it[Keys.SELECTED_CITY] = city.name }
    }

    suspend fun setCustomShopRate(enabled: Boolean, rate24kTolaPkr: Double) {
        context.dataStore.edit {
            it[Keys.USE_CUSTOM_RATE] = enabled
            if (rate24kTolaPkr > 0.0) {
                it[Keys.CUSTOM_24K_TOLA] = rate24kTolaPkr
            }
        }
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_PREF] = preference.name }
    }

    suspend fun setDefaultMakingPerGram(amountPkr: Double) {
        context.dataStore.edit { it[Keys.DEFAULT_MAKING_PER_GRAM] = amountPkr }
    }
}
