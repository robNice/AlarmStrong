package de.robnice.alarmstrong.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import de.robnice.alarmstrong.core.SecretCipher
import de.robnice.alarmstrong.core.alarmo.FoundPanels
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class Settings(
    val haUrl: String = "",
    val haToken: String = "",
    /** Entity ids of the chosen Alarmo panels, in the order they are shown. */
    val panels: List<String> = emptyList(),
    /** Own names of panels by entity id; panels without one keep their Home Assistant name. */
    val panelNames: Map<String, String> = emptyMap(),
    /** Icons of panels by entity id (names of [de.robnice.alarmstrong.ui.PanelIcon]); panels without one show none. */
    val panelIcons: Map<String, String> = emptyMap(),
    /** All panels seen so far, also deselected ones, with their Alarmo area (empty = not known). */
    val knownPanels: Map<String, String> = emptyMap(),
    /** Chosen panels that Home Assistant does not have right now, with their place in [panels]. */
    val hiddenPanels: Map<String, Int> = emptyMap(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Warn on the phone while Alarmo's entry delay runs (state "pending"). */
    val entryWarning: Boolean = true,
    /** Sound of the warning (content uri); null = the phone's default alarm sound. */
    val entryWarningSound: String? = null,
    /** Play the warning on the alarm channel, so it is heard in silent mode too. */
    val entryWarningLoud: Boolean = true,
    val entryWarningVibrate: Boolean = true,
    /** Show the entry delay full screen while the phone is locked or its screen is off. */
    val entryWarningFullScreen: Boolean = true,
    /** Ring on the phone when the alarm goes off (state "triggered"). */
    val alarmSignal: Boolean = true,
    /** Sound of the alarm (content uri); null = the phone's default alarm sound. */
    val alarmSound: String? = null,
    val alarmLoud: Boolean = true,
    val alarmVibrate: Boolean = true,
    /** Show the alarm full screen while the phone is locked or its screen is off. */
    val alarmFullScreen: Boolean = true,
    /** Keep the connection open while the app is closed (foreground service), so the signals also come then. */
    val backgroundMonitoring: Boolean = true,
    /** Disarm Alarmo's master without asking if it stays triggered after an area was disarmed. */
    val autoDisarmMaster: Boolean = false,
    /** Pass entry delay and alarm on to a watch with Alarmstrong, which then vibrates. */
    val watchAlarm: Boolean = true
) {
    val isConnectionSet: Boolean get() = haUrl.isNotBlank() && haToken.isNotBlank()
}

/** App settings in DataStore; the token is stored encrypted with a key of the Android Keystore. */
class SettingsRepository(private val context: Context, private val cipher: SecretCipher = SecretCipher()) {

    val settings: Flow<Settings> = context.dataStore.data.map(::read)

    private fun read(prefs: Preferences) =
        Settings(
            haUrl = prefs[HA_URL].orEmpty(),
            haToken = prefs[HA_TOKEN]?.let(cipher::decrypt).orEmpty(),
            panels = prefs[PANELS]?.split(PANEL_SEPARATOR)?.filter(String::isNotBlank).orEmpty(),
            panelNames = prefs[PANEL_NAMES]?.let(::parseNames).orEmpty(),
            panelIcons = prefs[PANEL_ICONS]?.let(::parseNames).orEmpty(),
            knownPanels = prefs[KNOWN_PANELS]?.let(::parseNames).orEmpty(),
            hiddenPanels = prefs[HIDDEN_PANELS]?.let(::parseNames).orEmpty().mapValues { it.value.toIntOrNull() ?: 0 },
            themeMode = prefs[THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            entryWarning = prefs[ENTRY_WARNING] ?: true,
            entryWarningSound = prefs[ENTRY_WARNING_SOUND]?.takeIf { it.isNotEmpty() },
            entryWarningLoud = prefs[ENTRY_WARNING_LOUD] ?: true,
            entryWarningVibrate = prefs[ENTRY_WARNING_VIBRATE] ?: true,
            entryWarningFullScreen = prefs[ENTRY_WARNING_FULL_SCREEN] ?: true,
            alarmSignal = prefs[ALARM_SIGNAL] ?: true,
            alarmSound = prefs[ALARM_SOUND]?.takeIf { it.isNotEmpty() },
            alarmLoud = prefs[ALARM_LOUD] ?: true,
            alarmVibrate = prefs[ALARM_VIBRATE] ?: true,
            alarmFullScreen = prefs[ALARM_FULL_SCREEN] ?: true,
            backgroundMonitoring = prefs[BACKGROUND_MONITORING] ?: true,
            autoDisarmMaster = prefs[AUTO_DISARM_MASTER] ?: false,
            watchAlarm = prefs[WATCH_ALARM] ?: true
        )

    /** Takes over the panels of the Home Assistant in the settings; those of another one are ignored. */
    suspend fun syncPanels(found: FoundPanels) {
        context.dataStore.edit { prefs ->
            val before = read(prefs)
            if (before.haUrl != found.url || before.haToken != found.token) return@edit
            val after = before.withFound(found.panels)
            if (after != before) writePanels(prefs, after)
        }
    }

    private fun writePanels(prefs: MutablePreferences, settings: Settings) {
        prefs[PANELS] = settings.panels.joinToString(PANEL_SEPARATOR)
        prefs[PANEL_NAMES] = JSONObject(settings.panelNames as Map<*, *>).toString()
        prefs[PANEL_ICONS] = JSONObject(settings.panelIcons as Map<*, *>).toString()
        prefs[KNOWN_PANELS] = JSONObject(settings.knownPanels as Map<*, *>).toString()
        prefs[HIDDEN_PANELS] = JSONObject(settings.hiddenPanels as Map<*, *>).toString()
    }

    suspend fun save(settings: Settings) {
        context.dataStore.edit { prefs ->
            prefs[HA_URL] = settings.haUrl
            prefs[HA_TOKEN] = cipher.encrypt(settings.haToken)
            writePanels(prefs, settings)
            prefs[THEME] = settings.themeMode.name
            prefs[ENTRY_WARNING] = settings.entryWarning
            prefs[ENTRY_WARNING_SOUND] = settings.entryWarningSound.orEmpty()
            prefs[ENTRY_WARNING_LOUD] = settings.entryWarningLoud
            prefs[ENTRY_WARNING_VIBRATE] = settings.entryWarningVibrate
            prefs[ENTRY_WARNING_FULL_SCREEN] = settings.entryWarningFullScreen
            prefs[ALARM_SIGNAL] = settings.alarmSignal
            prefs[ALARM_SOUND] = settings.alarmSound.orEmpty()
            prefs[ALARM_LOUD] = settings.alarmLoud
            prefs[ALARM_VIBRATE] = settings.alarmVibrate
            prefs[ALARM_FULL_SCREEN] = settings.alarmFullScreen
            prefs[BACKGROUND_MONITORING] = settings.backgroundMonitoring
            prefs[AUTO_DISARM_MASTER] = settings.autoDisarmMaster
            prefs[WATCH_ALARM] = settings.watchAlarm
        }
    }

    private fun parseNames(json: String): Map<String, String> = runCatching {
        val obj = JSONObject(json)
        obj.keys().asSequence().associateWith { obj.getString(it) }
    }.getOrDefault(emptyMap())

    private companion object {
        val HA_URL = stringPreferencesKey("ha_url")
        val HA_TOKEN = stringPreferencesKey("ha_token_encrypted")
        val PANELS = stringPreferencesKey("panels")
        val PANEL_NAMES = stringPreferencesKey("panel_names")
        val PANEL_ICONS = stringPreferencesKey("panel_icons")
        val KNOWN_PANELS = stringPreferencesKey("known_panels")
        val HIDDEN_PANELS = stringPreferencesKey("hidden_panels")
        val THEME = stringPreferencesKey("theme_mode")
        val ENTRY_WARNING = booleanPreferencesKey("entry_warning")
        val ENTRY_WARNING_SOUND = stringPreferencesKey("entry_warning_sound")
        val ENTRY_WARNING_LOUD = booleanPreferencesKey("entry_warning_loud")
        val ENTRY_WARNING_VIBRATE = booleanPreferencesKey("entry_warning_vibrate")
        val ENTRY_WARNING_FULL_SCREEN = booleanPreferencesKey("entry_warning_full_screen")
        val ALARM_SIGNAL = booleanPreferencesKey("alarm_signal")
        val ALARM_SOUND = stringPreferencesKey("alarm_sound")
        val ALARM_LOUD = booleanPreferencesKey("alarm_loud")
        val ALARM_VIBRATE = booleanPreferencesKey("alarm_vibrate")
        val ALARM_FULL_SCREEN = booleanPreferencesKey("alarm_full_screen")
        val BACKGROUND_MONITORING = booleanPreferencesKey("background_monitoring")
        val AUTO_DISARM_MASTER = booleanPreferencesKey("auto_disarm_master")
        val WATCH_ALARM = booleanPreferencesKey("watch_alarm")
        const val PANEL_SEPARATOR = "\n"
    }
}
