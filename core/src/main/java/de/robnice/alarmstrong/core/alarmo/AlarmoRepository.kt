package de.robnice.alarmstrong.core.alarmo

import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject

/** Alarmo refused to arm, e.g. because of open sensors or a wrong code. */
data class FailedToArm(val entityId: String?, val reason: String, val sensors: List<String>)

/**
 * All Alarmo panels of the connected Home Assistant, kept up to date.
 *
 * With [knownPanels] (the watch) only these panels are followed, without looking for others and
 * without sensors: that saves loading all states of Home Assistant over a slow connection.
 */
class AlarmoRepository(
    private val client: HaWebSocketClient,
    scope: CoroutineScope,
    private val knownPanels: (() -> List<String>)? = null
) {
    private val _panels = MutableStateFlow<Map<String, AlarmPanel>>(emptyMap())
    /** Alarmo panels by entity id, in the order Home Assistant lists them. */
    val panels: StateFlow<Map<String, AlarmPanel>> = _panels.asStateFlow()

    private val _entityNames = MutableStateFlow<Map<String, String>>(emptyMap())
    /** Friendly names of all entities, e.g. for the open sensors. */
    val entityNames: StateFlow<Map<String, String>> = _entityNames.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    /** The panels of the current connection are known (until then [panels] may be stale or empty). */
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _sensorsLoaded = MutableStateFlow(false)
    /** The sensors are loaded; they come after the panels, so the panels can be used earlier. */
    val sensorsLoaded: StateFlow<Boolean> = _sensorsLoaded.asStateFlow()

    private val _sensors = MutableStateFlow<Map<String, AlarmoSensor>>(emptyMap())
    /** Sensors configured in Alarmo with their live state; empty if Alarmo does not tell them. */
    val sensors: StateFlow<Map<String, AlarmoSensor>> = _sensors.asStateFlow()

    // Alarmo area per panel; null = master panel (all areas). Missing panel = unknown.
    @Volatile private var panelAreas: Map<String, String?> = emptyMap()
    private var sensorConfig: Map<String, JSONObject> = emptyMap()

    private val _stateChanges = MutableSharedFlow<HistoryEntry>(extraBufferCapacity = 32)
    /** Live state changes of panels and sensors, to extend the loaded history. */
    val stateChanges: SharedFlow<HistoryEntry> = _stateChanges.asSharedFlow()

    private val _failedToArm = MutableSharedFlow<FailedToArm>(extraBufferCapacity = 8)
    val failedToArm: SharedFlow<FailedToArm> = _failedToArm.asSharedFlow()

    @Volatile private var stateSubscription = -1
    @Volatile private var sensorSubscription = -1
    @Volatile private var failedSubscription = -1

    init {
        scope.launch {
            client.state.collect { state ->
                if (state != HaWebSocketClient.State.Connected) {
                    _loaded.value = false
                    _sensorsLoaded.value = false
                }
            }
        }
        // Every new connection needs a new load and new subscriptions; a newer one replaces a running load
        scope.launch {
            client.session.collectLatest { session ->
                if (session > 0) {
                    try {
                        load()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // Connection lost meanwhile: the next session loads again
                    }
                }
            }
        }
        scope.launch { client.events.collect(::onEvent) }
    }

    private suspend fun load() {
        _loaded.value = false
        _sensorsLoaded.value = false
        if (knownPanels != null) {
            synchronized(this) {
                rawStates.clear()
                _panels.value = emptyMap()
            }
            client.subscribeEvents(EVENT_FAILED_TO_ARM) { failedSubscription = it }
            // Loaded once the first event with the current states is there
            val ids = knownPanels.invoke()
            if (ids.isNotEmpty()) subscribeEntities(ids) { stateSubscription = it }
            return
        }
        val snapshot = fetchAlarmo(client)
        val found = snapshot.panels
        synchronized(this) {
            rawStates.clear()
            sensorConfig = emptyMap()
            _sensors.value = emptyMap()
        }
        _entityNames.value = snapshot.names
        _panels.value = found.associateBy { it.entityId }
        _loaded.value = true
        client.subscribeEvents(EVENT_FAILED_TO_ARM) { failedSubscription = it }
        // Only the Alarmo panels and their sensors, not every state change of Home Assistant:
        // saves battery and data
        if (found.isNotEmpty()) subscribeEntities(found.map { it.entityId }) { stateSubscription = it }

        // Sensors afterwards: the panels can already be used meanwhile
        val config = fetchSensorConfig()
        panelAreas = fetchPanelAreas()
        synchronized(this) {
            sensorConfig = config
            _sensors.value = config.mapValues { (id, c) -> AlarmoSensor.from(c, rawStates[id]) }
        }
        if (config.isNotEmpty()) subscribeEntities(config.keys.toList()) { sensorSubscription = it }
        _sensorsLoaded.value = true
    }

    /**
     * Subscribes to the states of [ids]. The first event (all current states) can come before the
     * result has been handled: [onId] keeps the id before sending, otherwise it would be dropped and
     * every later change ignored, as it only applies to a known state.
     */
    private suspend fun subscribeEntities(ids: List<String>, onId: (Int) -> Unit) {
        client.request(
            JSONObject()
                .put("type", "subscribe_entities")
                .put("entity_ids", JSONArray(ids)),
            beforeSend = onId
        )
    }

    /** Alarmo's sensor configuration ("alarmo/sensors"); empty if Alarmo is too old or refuses. */
    private suspend fun fetchSensorConfig(): Map<String, JSONObject> = try {
        val result = client.request(JSONObject().put("type", "alarmo/sensors")).optJSONObject("result")
        result?.keys()?.asSequence()?.mapNotNull { id ->
            result.optJSONObject(id)?.takeIf { it.optBoolean("enabled", true) }?.let { id to it.put("entity_id", id) }
        }?.toMap().orEmpty()
    } catch (e: HaException) {
        if (e.code == HaException.NOT_CONNECTED) throw e
        emptyMap()
    }

    /** Area of each Alarmo panel ("alarmo/entities"); area 0 is the master panel. */
    private suspend fun fetchPanelAreas(): Map<String, String?> = try {
        val list = client.request(JSONObject().put("type", "alarmo/entities")).optJSONArray("result") ?: JSONArray()
        list.objects().associate { entry ->
            val area = entry.opt("area_id")?.toString()?.takeIf { it != "0" && it != "null" && it.isNotEmpty() }
            entry.optString("entity_id") to area
        }
    } catch (e: HaException) {
        if (e.code == HaException.NOT_CONNECTED) throw e
        emptyMap()
    }

    /** Alarmo's master panel (area 0, covering all areas), if Alarmo told the areas. */
    val masterPanelId: String?
        get() = panelAreas.entries.firstOrNull { it.value == null }?.key

    /**
     * Sensors watched by a panel: those of its area, all for the master panel.
     * If Alarmo does not tell the areas, all sensors are shown.
     */
    fun sensorsFor(panelId: String, all: Map<String, AlarmoSensor> = sensors.value): List<AlarmoSensor> {
        val areas = panelAreas
        if (panelId !in areas) return all.values.toList()
        val area = areas[panelId] ?: return all.values.toList()
        return all.values.filter { it.areaId == area }
    }

    /**
     * The last [limit] state changes of a panel and its sensors, newest first.
     *
     * Home Assistant's history has no limit, so a busy motion sensor would send thousands of
     * entries. The panel (few changes) is read for [days] days with attributes ("changed_by");
     * the sensors only state and time, first for a short window that grows only while it holds
     * fewer than [limit] changes.
     */
    suspend fun history(panelId: String, sensorIds: List<String>, days: Int = 7, limit: Int = 30): List<HistoryEntry> {
        val now = Instant.now()
        val panelEntries = historyRequest(listOf(panelId), now.minus(Duration.ofDays(days.toLong())), limit, attributes = true)
        var sensorEntries = emptyList<HistoryEntry>()
        if (sensorIds.isNotEmpty()) {
            val windows = SENSOR_WINDOWS_HOURS.filter { it < days * 24L } + (days * 24L)
            for (hours in windows) {
                sensorEntries = historyRequest(sensorIds, now.minus(Duration.ofHours(hours)), limit, attributes = false)
                if (sensorEntries.size >= limit) break
            }
        }
        return (panelEntries + sensorEntries).sortedByDescending { it.time }.take(limit)
    }

    private suspend fun historyRequest(entityIds: List<String>, start: Instant, limit: Int, attributes: Boolean): List<HistoryEntry> {
        val result = client.request(
            JSONObject()
                .put("type", "history/history_during_period")
                .put("start_time", start.toString())
                .put("entity_ids", JSONArray(entityIds))
                .put("minimal_response", !attributes)
                .put("no_attributes", !attributes)
                .put("significant_changes_only", true),
            timeoutMillis = 30_000
        ).optJSONObject("result") ?: return emptyList()
        // Can be thousands of entries: not on the caller's (UI) thread
        return withContext(Dispatchers.Default) { parseHistory(result, limit) }
    }

    /** Alarmo's countdown while arming or pending; null if there is none. */
    suspend fun countdown(entityId: String): Countdown? {
        val result = client.request(
            JSONObject().put("type", "alarmo/countdown").put("entity_id", entityId)
        ).optJSONObject("result") ?: return null
        val total = result.optInt("delay", 0)
        val remaining = result.optDouble("remaining", 0.0)
        return if (total > 0 && remaining > 0) Countdown(total, remaining) else null
    }

    // Last known state per entity in the compressed form of subscribe_entities ("s", "a", "lc", "lu")
    private val rawStates = mutableMapOf<String, JSONObject>()

    private fun onEvent(message: JSONObject) {
        val event = message.optJSONObject("event") ?: return
        when (message.optInt("id")) {
            stateSubscription, sensorSubscription -> applyEntityChanges(event)
            failedSubscription -> {
                val data = event.optJSONObject("data") ?: return
                _failedToArm.tryEmit(
                    FailedToArm(
                        entityId = data.optStringOrNull("entity_id"),
                        reason = data.optString("reason"),
                        sensors = entityIds(data.opt("sensors") ?: data.opt("open_sensors"))
                    )
                )
            }
        }
    }

    @Synchronized
    private fun applyEntityChanges(event: JSONObject) {
        event.optJSONObject("a")?.let { added ->
            added.keys().forEach { id -> rawStates[id] = added.getJSONObject(id) }
        }
        event.optJSONObject("c")?.let { changed ->
            changed.keys().forEach { id ->
                val current = rawStates[id] ?: return@forEach
                val diff = changed.getJSONObject(id)
                val before = current.optString("s")
                applyDiff(current, diff)
                val after = current.optString("s")
                if (after != before) {
                    _stateChanges.tryEmit(
                        HistoryEntry(
                            entityId = id,
                            state = after,
                            time = current.changedAtMillis() ?: System.currentTimeMillis(),
                            changedBy = current.optJSONObject("a")?.optStringOrNull("changed_by")
                        )
                    )
                }
            }
        }
        val removed = event.optJSONArray("r")?.let { r -> (0 until r.length()).map { r.optString(it) } }.orEmpty()
        removed.forEach { rawStates.remove(it) }
        val panelIds = knownPanels?.invoke()?.toSet() ?: _panels.value.keys
        _panels.update { panels ->
            panels.filterKeys { it !in removed } +
                rawStates.filterKeys { it in panelIds }.mapValues { (id, raw) -> AlarmPanel.fromCompressed(id, raw) }
        }
        _sensors.value = sensorConfig.mapValues { (id, config) -> AlarmoSensor.from(config, rawStates[id]) }
        if (knownPanels != null) _loaded.value = true
    }

    /** Friendly names of [entityIds]; asks Home Assistant for those not known. Falls back to the ids. */
    suspend fun namesOf(entityIds: List<String>): List<String> {
        val missing = entityIds.filter { it !in _entityNames.value }
        if (missing.isNotEmpty()) {
            try {
                fetchNames(missing).let { found -> _entityNames.update { it + found } }
            } catch (e: HaException) {
                // Then the ids have to do
            }
        }
        return entityIds.map { _entityNames.value[it] ?: it }
    }

    /** One-off read of single entities: a subscription whose first event has their states. */
    private suspend fun fetchNames(entityIds: List<String>): Map<String, String> = coroutineScope {
        val subscription = CompletableDeferred<Int>()
        val first = async(start = CoroutineStart.UNDISPATCHED) {
            client.events.first { it.optInt("id") == subscription.getCompletedOrNull() }
        }
        try {
            subscribeEntities(entityIds) { subscription.complete(it) }
            val added = withTimeoutOrNull(NAMES_MILLIS) { first.await() }?.optJSONObject("event")?.optJSONObject("a")
            try {
                client.request(JSONObject().put("type", "unsubscribe_events").put("subscription", subscription.await()))
            } catch (e: HaException) {
                // The names are there; the subscription ends with the connection
            }
            entityIds.mapNotNull { id ->
                added?.optJSONObject(id)?.optJSONObject("a")?.optStringOrNull("friendly_name")?.let { id to it }
            }.toMap()
        } finally {
            first.cancel()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun CompletableDeferred<Int>.getCompletedOrNull(): Int? = if (isCompleted) getCompleted() else null

    suspend fun arm(entityId: String, mode: ArmMode, code: String?) =
        callService(mode.service, entityId, code)

    suspend fun disarm(entityId: String, code: String?) =
        callService("alarm_disarm", entityId, code)

    /** Arms despite open sensors, with Alarmo's own service (alarmo.arm, force). */
    suspend fun forceArm(entityId: String, mode: ArmMode, code: String?) {
        val data = JSONObject()
            .put("entity_id", entityId)
            .put("mode", mode.alarmoMode)
            .put("force", true)
        if (!code.isNullOrEmpty()) data.put("code", code)
        client.request(
            JSONObject()
                .put("type", "call_service")
                .put("domain", "alarmo")
                .put("service", "arm")
                .put("service_data", data)
        )
    }

    private suspend fun callService(service: String, entityId: String, code: String?) {
        val data = JSONObject()
        if (!code.isNullOrEmpty()) data.put("code", code)
        client.request(
            JSONObject()
                .put("type", "call_service")
                .put("domain", "alarm_control_panel")
                .put("service", service)
                .put("service_data", data)
                .put("target", JSONObject().put("entity_id", entityId))
        )
    }

    companion object {
        /** Applies a "c" entry of subscribe_entities: "+" sets state and attributes, "-" removes attributes. */
        internal fun applyDiff(current: JSONObject, diff: JSONObject) {
            diff.optJSONObject("+")?.let { plus ->
                if (plus.has("s")) current.put("s", plus.get("s"))
                if (plus.has("lc")) current.put("lc", plus.get("lc"))
                if (plus.has("lu")) {
                    current.put("lu", plus.get("lu"))
                    // A new state without "lc" means last_changed == last_updated
                    if (plus.has("s") && !plus.has("lc")) current.remove("lc")
                }
                plus.optJSONObject("a")?.let { attrs ->
                    val target = current.optJSONObject("a") ?: JSONObject().also { current.put("a", it) }
                    attrs.keys().forEach { key -> target.put(key, attrs.get(key)) }
                }
            }
            diff.optJSONObject("-")?.optJSONArray("a")?.let { keys ->
                val target = current.optJSONObject("a") ?: return@let
                (0 until keys.length()).forEach { target.remove(keys.optString(it)) }
            }
        }

        const val EVENT_FAILED_TO_ARM = "alarmo_failed_to_arm"
        private const val NAMES_MILLIS = 3_000L

        /** Growing history windows for sensors, in hours; the last one is the full period. */
        private val SENSOR_WINDOWS_HOURS = listOf(1L, 6L, 24L, 72L)
    }
}

/** Alarmo panels and the friendly names of all entities, from one get_states. */
class AlarmoSnapshot(val panels: List<AlarmPanel>, val names: Map<String, String>)

suspend fun discoverAlarmoPanels(client: HaWebSocketClient): List<AlarmPanel> = fetchAlarmo(client).panels

/**
 * Finds all Alarmo panels: alarm_control_panel entities of the platform "alarmo" in the entity
 * registry. If the registry cannot be read (e.g. user without admin rights), Alarmo's own
 * attributes decide.
 */
suspend fun fetchAlarmo(client: HaWebSocketClient): AlarmoSnapshot {
    val alarmoIds: Set<String>? = try {
        val entries = client.request(JSONObject().put("type", "config/entity_registry/list")).optJSONArray("result")
        entries?.objects()
            ?.filter { it.optString("platform") == "alarmo" && it.optString("entity_id").startsWith(DOMAIN) }
            ?.map { it.getString("entity_id") }
            ?.toSet()
    } catch (e: HaException) {
        if (e.code == HaException.NOT_CONNECTED) throw e
        null
    }
    val states = client.request(JSONObject().put("type", "get_states")).optJSONArray("result") ?: JSONArray()
    val all = states.objects()
    val panels = all
        .filter { it.optString("entity_id").startsWith(DOMAIN) }
        .filter { if (alarmoIds != null) it.getString("entity_id") in alarmoIds else AlarmPanel.looksLikeAlarmo(it) }
        .map(AlarmPanel::fromState)
    val names = all.mapNotNull { state ->
        val name = state.optJSONObject("attributes")?.optStringOrNull("friendly_name") ?: return@mapNotNull null
        state.optString("entity_id") to name
    }.toMap()
    return AlarmoSnapshot(panels, names)
}

private const val DOMAIN = "alarm_control_panel."

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).mapNotNull { optJSONObject(it) }
