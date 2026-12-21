package de.robnice.alarmstrong.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class Settings(
    val haUrl: String = "",
    val haToken: String = "",
    /** Entity ids of the chosen Alarmo panels, in the order they are shown. */
    val panels: List<String> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val isConnectionSet: Boolean get() = haUrl.isNotBlank() && haToken.isNotBlank()
}

/** App settings in DataStore; the token is stored encrypted with a key of the Android Keystore. */
class SettingsRepository(private val context: Context, private val cipher: SecretCipher = SecretCipher()) {

    val settings: Flow<Settings> = context.dataStore.data.map { prefs ->
        Settings(
            haUrl = prefs[HA_URL].orEmpty(),
            haToken = prefs[HA_TOKEN]?.let(cipher::decrypt).orEmpty(),
            panels = prefs[PANELS]?.split(PANEL_SEPARATOR)?.filter(String::isNotBlank).orEmpty(),
            themeMode = prefs[THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
        )
    }

    suspend fun save(settings: Settings) {
        context.dataStore.edit { prefs ->
            prefs[HA_URL] = settings.haUrl
            prefs[HA_TOKEN] = cipher.encrypt(settings.haToken)
            prefs[PANELS] = settings.panels.joinToString(PANEL_SEPARATOR)
            prefs[THEME] = settings.themeMode.name
        }
    }

    private companion object {
        val HA_URL = stringPreferencesKey("ha_url")
        val HA_TOKEN = stringPreferencesKey("ha_token_encrypted")
        val PANELS = stringPreferencesKey("panels")
        val THEME = stringPreferencesKey("theme_mode")
        const val PANEL_SEPARATOR = "\n"
    }
}
