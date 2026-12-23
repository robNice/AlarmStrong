package de.robnice.alarmstrong.widget

import android.app.KeyguardManager
import android.content.Context
import androidx.core.content.edit
import androidx.glance.appwidget.updateAll
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.alarm.MonitorService
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmoRepository
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import de.robnice.alarmstrong.core.alarmo.execute
import de.robnice.alarmstrong.core.alarmo.lateOpenSensors
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/** Message in place of the state, until it changes or some time has passed. */
sealed interface WidgetNotice {
    data object Busy : WidgetNotice
    /** [names]: those that ended arming after the exit delay. Without them a tap tries again and asks Alarmo. */
    data class OpenSensors(val mode: ArmMode, val count: Int, val names: List<String> = emptyList()) : WidgetNotice
    data class Failed(val text: Int) : WidgetNotice
}

/** Last known state of a panel; [seenAt] is when it was known to be right. */
data class PanelSnapshot(val panel: AlarmPanel, val seenAt: Long)

/** What the user has chosen for a widget. */
data class WidgetConfig(val panelId: String, val look: WidgetLook = WidgetLook())

/** Everything the widgets show. */
data class WidgetContent(
    val snapshots: Map<String, PanelSnapshot> = emptyMap(),
    /** Changes arrive at once; otherwise the widget tells how old the state is. */
    val live: Boolean = false,
    val notices: Map<String, WidgetNotice> = emptyMap(),
    /** By widget id. */
    val configs: Map<Int, WidgetConfig> = emptyMap(),
    val settings: Settings? = null
)

/**
 * The data behind the widgets. Keeps the last state of the panels, as Android also draws the widgets
 * while there is no connection, and draws them again when something they show has changed.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PanelWidgets(
    private val context: Context,
    private val client: HaWebSocketClient,
    private val alarmo: AlarmoRepository,
    private val settings: StateFlow<Settings?>,
    private val scope: CoroutineScope
) {
    private val prefs = context.getSharedPreferences("widgets", Context.MODE_PRIVATE)
    private val snapshots = MutableStateFlow(storedSnapshots())
    private val notices = MutableStateFlow<Map<String, WidgetNotice>>(emptyMap())
    private val configs = MutableStateFlow(storedConfigs())

    // A short loss of the connection, e.g. from Wi-Fi to mobile, does not count
    private val live = combine(alarmo.loaded, settings) { loaded, s -> loaded && s != null && MonitorService.wanted(s) }
        .distinctUntilChanged()
        .transformLatest { live ->
            if (!live) delay(OFFLINE_MILLIS)
            emit(live)
        }
        .stateIn(scope, SharingStarted.Eagerly, false)

    val content: StateFlow<WidgetContent> =
        combine(snapshots, live, notices, configs, settings) { snapshots, live, notices, configs, settings ->
            // The time is not shown while live: no reason to draw again
            val shown = if (live) snapshots.mapValues { it.value.copy(seenAt = 0) } else snapshots
            WidgetContent(shown, live, notices, configs, settings)
        }.stateIn(scope, SharingStarted.Eagerly, WidgetContent())

    init {
        scope.launch {
            var wasLoaded = false
            combine(alarmo.loaded, alarmo.panels) { loaded, panels -> panels.takeIf { loaded } }.collect { panels ->
                if (panels != null) store(panels.values) else if (wasLoaded) store(snapshots.value.values.map { it.panel })
                wasLoaded = panels != null
            }
        }
        scope.launch {
            combine(settings.filterNotNull(), configs) { s, _ -> s.knownPanels }.collect(::followRenamed)
        }
        scope.launch {
            content.collect { if (it.settings != null && it.configs.isNotEmpty()) PanelWidget().updateAll(context) }
        }
    }

    fun configOf(widgetId: Int): WidgetConfig? = configs.value[widgetId]

    @Synchronized
    fun assign(widgetId: Int, config: WidgetConfig) {
        prefs.edit {
            remove(AREA + widgetId)
            putString(PANEL + widgetId, config.panelId)
            putString(LOOK + widgetId, config.look.encode())
        }
        configs.update { it + (widgetId to config) }
    }

    /** Keeps the widgets on their panel when its entity id changes; Alarmo's area tells which one it is. */
    @Synchronized
    private fun followRenamed(knownPanels: Map<String, String>) {
        configs.value.forEach { (widgetId, config) ->
            val area = prefs.getString(AREA + widgetId, null)
            val panelId = area?.let { a -> knownPanels.entries.find { it.value == a }?.key }
            if (panelId != null && panelId != config.panelId) {
                assign(widgetId, config.copy(panelId = panelId))
            } else {
                val known = knownPanels[config.panelId].orEmpty()
                if (known.isNotEmpty() && known != area) prefs.edit { putString(AREA + widgetId, known) }
            }
        }
    }

    @Synchronized
    fun forget(widgetIds: IntArray) {
        prefs.edit { widgetIds.forEach { remove(PANEL + it).remove(LOOK + it).remove(AREA + it) } }
        configs.update { it - widgetIds.toSet() }
    }

    /** Arms from the widget. Checks again whether that is allowed: the widget may have shown an old state. */
    suspend fun arm(panelId: String, mode: ArmMode) = whileBusy(panelId) {
        if (panelId !in settings.filterNotNull().first().panels) return@whileBusy WidgetNotice.Failed(R.string.error_not_allowed)
        if (!awaitLoaded()) return@whileBusy WidgetNotice.Failed(R.string.error_not_connected)
        val panel = alarmo.panels.value[panelId] ?: return@whileBusy WidgetNotice.Failed(R.string.error_not_allowed)
        val locked = context.getSystemService(KeyguardManager::class.java).isKeyguardLocked
        val allowed = WidgetRules.isDirect(panel, mode) || (!locked && !WidgetRules.needsCode(panel, mode))
        // Not allowed: the widget now shows the current state, whose buttons ask for what is needed
        if (!allowed) return@whileBusy null
        when (val result = alarmo.execute(PanelCommand(panelId, mode))) {
            CommandResult.Done -> null.also { followArming(panelId, mode) }
            is CommandResult.OpenSensors -> WidgetNotice.OpenSensors(mode, result.names.size)
            is CommandResult.Failed -> WidgetNotice.Failed(
                when (result.reason) {
                    CommandResult.INVALID_CODE -> R.string.error_invalid_code
                    CommandResult.NOT_ALLOWED -> R.string.error_not_allowed
                    HaException.NOT_CONNECTED -> R.string.error_not_connected
                    else -> R.string.widget_no_answer
                }
            )
        }
    }

    /** Arming was started from a widget and can still fail after the exit delay: then the widget says so. */
    fun followArming(panelId: String, mode: ArmMode) {
        scope.launch {
            val open = lateOpenSensors(alarmo.panels.map { it[panelId] }, mode) ?: return@launch
            val names = alarmo.namesOf(open)
            // The new state clears the messages: comes after it
            delay(AFTER_STATE_MILLIS)
            show(panelId, WidgetNotice.OpenSensors(mode, names.size, names))
        }
    }

    /** Fetches the current state, for the time without watching in the background. */
    suspend fun refresh(panelId: String) = whileBusy(panelId) {
        if (awaitLoaded()) null else WidgetNotice.Failed(R.string.error_not_connected)
    }

    private suspend fun whileBusy(panelId: String, action: suspend () -> WidgetNotice?) {
        if (notices.value[panelId] == WidgetNotice.Busy) return
        notices.update { it + (panelId to WidgetNotice.Busy) }
        var notice: WidgetNotice? = null
        try {
            notice = action()
        } finally {
            val shown = notice
            notices.update { if (shown == null) it - panelId else it + (panelId to shown) }
        }
        notice?.let { expire(panelId, it) }
    }

    private fun show(panelId: String, notice: WidgetNotice) {
        notices.update { it + (panelId to notice) }
        expire(panelId, notice)
    }

    private fun expire(panelId: String, notice: WidgetNotice) {
        scope.launch {
            delay(NOTICE_MILLIS)
            notices.update { if (it[panelId] === notice) it - panelId else it }
        }
    }

    /** The tap may just have started the app: gives the connection a moment. */
    private suspend fun awaitLoaded(): Boolean {
        client.reconnectNow()
        return withTimeoutOrNull(CONNECT_MILLIS) { alarmo.loaded.first { it } } == true
    }

    private fun store(panels: Collection<AlarmPanel>) {
        val now = System.currentTimeMillis()
        val before = snapshots.value
        // Without what the widget does not show, e.g. the open sensors: they would draw it again for nothing
        val new = panels.associate { it.entityId to PanelSnapshot(AlarmPanel.fromState(it.toState()), now) }
        snapshots.value = new
        val changed = new.filter { (id, snapshot) -> before[id]?.panel?.state.let { it != null && it != snapshot.panel.state } }.keys
        if (changed.isNotEmpty()) notices.update { all -> all.filter { (id, notice) -> id !in changed || notice == WidgetNotice.Busy } }
        val json = JSONObject()
        new.forEach { (id, snapshot) -> json.put(id, snapshot.panel.toState()) }
        prefs.edit {
            putString(SNAPSHOTS, json.toString())
            putLong(SEEN_AT, now)
        }
    }

    private fun storedSnapshots(): Map<String, PanelSnapshot> = runCatching {
        val seenAt = prefs.getLong(SEEN_AT, 0)
        val json = JSONObject(prefs.getString(SNAPSHOTS, null) ?: return emptyMap())
        json.keys().asSequence().associateWith { PanelSnapshot(AlarmPanel.fromState(json.getJSONObject(it)), seenAt) }
    }.getOrDefault(emptyMap())

    private fun storedConfigs(): Map<Int, WidgetConfig> = prefs.all.entries
        .filter { it.key.startsWith(PANEL) }
        .mapNotNull { (key, panelId) ->
            val id = key.removePrefix(PANEL).toIntOrNull() ?: return@mapNotNull null
            id to WidgetConfig(panelId.toString(), WidgetLook.decode(prefs.getString(LOOK + id, null)))
        }
        .toMap()

    private companion object {
        const val SNAPSHOTS = "snapshots"
        const val SEEN_AT = "seen_at"
        const val PANEL = "panel_"
        const val LOOK = "look_"
        const val AREA = "area_"
        const val OFFLINE_MILLIS = 5_000L
        const val CONNECT_MILLIS = 10_000L
        const val NOTICE_MILLIS = 60_000L
        const val AFTER_STATE_MILLIS = 500L
    }
}
