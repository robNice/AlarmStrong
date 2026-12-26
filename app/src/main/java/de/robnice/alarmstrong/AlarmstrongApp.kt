package de.robnice.alarmstrong

import android.app.Application
import android.content.Context
import androidx.compose.foundation.ComposeFoundationFlags
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.core.content.edit
import de.robnice.alarmstrong.alarm.AlarmSignaler
import de.robnice.alarmstrong.alarm.MonitorService
import de.robnice.alarmstrong.core.alarmo.AlarmoRepository
import de.robnice.alarmstrong.core.alarmo.nameFromEntityId
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.core.ha.haHttpClient
import de.robnice.alarmstrong.data.Settings
import de.robnice.alarmstrong.data.SettingsRepository
import de.robnice.alarmstrong.sync.WatchSync
import de.robnice.alarmstrong.widget.PanelWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmstrongApp : Application() {
    lateinit var container: AppContainer
        private set

    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate() {
        super.onCreate()
        // Compose crashes if the text of a field gets shorter during a long press: it then asks Android for a
        // better selection with positions beyond the end of the text (still the case in foundation 1.13.1).
        // This also keeps the token away from the text classifier of Android.
        ComposeFoundationFlags.isSmartSelectionEnabled = false
        container = AppContainer(this)
    }
}

val Context.container: AppContainer get() = (applicationContext as AlarmstrongApp).container

/** Objects that live as long as the app process. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settingsRepository = SettingsRepository(context)
    val httpClient = haHttpClient(allowInsecure = BuildConfig.ALLOW_INSECURE_HA)
    val haClient = HaWebSocketClient(httpClient, scope)
    val alarmo = AlarmoRepository(haClient, scope)

    /** Null until the settings are loaded. */
    val settings: StateFlow<Settings?> = settingsRepository.settings.stateIn(scope, SharingStarted.Eagerly, null)

    val signaler = AlarmSignaler(appContext, alarmo, settings, scope)

    val watchSync = WatchSync(appContext, haClient, alarmo, settings, signaler, scope)

    val widgets = PanelWidgets(appContext, haClient, alarmo, settings, scope)

    /** Small UI state that only matters on this phone (not part of the settings or their export). */
    val uiPrefs = appContext.getSharedPreferences("ui", Context.MODE_PRIVATE)

    init {
        // Connects whenever URL and token are set, and again after they changed
        scope.launch {
            settings.filterNotNull()
                .map { it.haUrl to it.haToken }
                .distinctUntilChanged()
                .collect { (url, token) ->
                    if (url.isNotBlank() && token.isNotBlank()) haClient.connect(url, token) else haClient.disconnect()
                }
        }
        // Takes over new, renamed and missing panels of Home Assistant
        scope.launch {
            combine(alarmo.found.filterNotNull(), settings.filterNotNull()) { found, _ -> found }
                .collect(settingsRepository::syncPanels)
        }
        // Remembers the names, so that they are there at the next start before the connection is
        scope.launch {
            alarmo.panels
                .map { panels -> panels.mapValues { it.value.name } }
                .distinctUntilChanged()
                .collect { names ->
                    if (names.isNotEmpty()) uiPrefs.edit { names.forEach { (id, name) -> putString(LAST_NAME + id, name) } }
                }
        }
        // Watching in the background on or off, as the settings say
        scope.launch {
            settings.filterNotNull()
                .map(MonitorService::wanted)
                .distinctUntilChanged()
                .collect { wanted -> if (wanted) MonitorService.start(appContext) else MonitorService.stop(appContext) }
        }
    }

    /**
     * Name of a panel, also while its state is not known: the user's own name, the one from Home
     * Assistant, the last one seen there, or one made from the entity id.
     */
    fun panelName(id: String): String =
        settings.value?.panelNames?.get(id)
            ?: alarmo.panels.value[id]?.name
            ?: uiPrefs.getString(LAST_NAME + id, null)
            ?: nameFromEntityId(id)

    /** Starts watching if wanted; for the moment the app comes to the foreground, where Android allows it. */
    fun startMonitorIfWanted() {
        if (settings.value?.let(MonitorService::wanted) == true) MonitorService.start(appContext)
    }

    private companion object {
        const val LAST_NAME = "panel_name_"
    }
}
