package dev.kometa.launcher.data.store

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.kometa.launcher.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.kometaPreferences by preferencesDataStore(name = "kometa")

data class StoredSettings(
    val themeMode: ThemeMode = ThemeMode.Auto,
    val pins: Set<String> = emptySet(),
    val pinsReady: Boolean = false,
    val homeQuery: String = "",
    val workQuery: String = "",
)

class KometaStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val pinsKey = stringSetPreferencesKey("pins")
    private val readyKey = booleanPreferencesKey("pins_ready")
    private val homeKey = stringPreferencesKey("place_home")
    private val workKey = stringPreferencesKey("place_work")

    val settings: Flow<StoredSettings> = context.kometaPreferences.data
        .map { prefs -> prefs.toSettings() }
        .catch { emit(StoredSettings()) }

    suspend fun setTheme(mode: ThemeMode) {
        context.kometaPreferences.edit { prefs -> prefs[themeKey] = mode.id }
    }

    suspend fun setPins(pins: Set<String>) {
        context.kometaPreferences.edit { prefs ->
            prefs[pinsKey] = pins
            prefs[readyKey] = true
        }
    }

    suspend fun savePlace(id: String, query: String) {
        val key = when (id) {
            HOME_ID -> homeKey
            WORK_ID -> workKey
            else -> return
        }
        context.kometaPreferences.edit { prefs -> prefs[key] = query.trim() }
    }

    private fun Preferences.toSettings(): StoredSettings = StoredSettings(
        themeMode = ThemeMode.fromId(this[themeKey]),
        pins = this[pinsKey].orEmpty(),
        pinsReady = this[readyKey] == true,
        homeQuery = this[homeKey].orEmpty(),
        workQuery = this[workKey].orEmpty(),
    )

    companion object {
        const val HOME_ID = "home"
        const val WORK_ID = "work"
    }
}
