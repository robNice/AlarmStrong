package de.robnice.alarmstrong.core.alarmo

import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/** Alarmo refused to arm, e.g. because of open sensors or a wrong code. */
data class FailedToArm(val entityId: String?, val reason: String, val sensors: List<String>)

/** All Alarmo panels of the connected Home Assistant, kept up to date. */
class AlarmoRepository(
    private val client: HaWebSocketClient,
    scope: CoroutineScope
) {
    private val _panels = MutableStateFlow<Map<String, AlarmPanel>>(emptyMap())
    /** Alarmo panels by entity id, in the order Home Assistant lists them. */
    val panels: StateFlow<Map<String, AlarmPanel>> = _panels.asStateFlow()

    private val _entityNames = MutableStateFlow<Map<String, String>>(emptyMap())
    /** Friendly names of all entities, e.g. for the open sensors. */
    val entityNames: StateFlow<Map<String, String>> = _entityNames.asStateFlow()

    private val _failedToArm = MutableSharedFlow<FailedToArm>(extraBufferCapacity = 8)
    val failedToArm: SharedFlow<FailedToArm> = _failedToArm.asSharedFlow()

    @Volatile private var stateSubscription = -1
    @Volatile private var failedSubscription = -1

    init {
        scope.launch {
            client.state.collect { state ->
                if (state == HaWebSocketClient.State.Connected) {
                    runCatching { load() }
                }
            }
        }
        scope.launch { client.events.collect(::onEvent) }
    }

    private suspend fun load() {
        val snapshot = fetchAlarmo(client)
        val found = snapshot.panels
        _entityNames.value = snapshot.names
        rawStates.clear()
        _panels.value = found.associateBy { it.entityId }
        failedSubscription = client.subscribeEvents(EVENT_FAILED_TO_ARM)
        if (found.isEmpty()) return
        // Only the Alarmo panels, not every state change of Home Assistant: saves battery and data
        val result = client.request(
            JSONObject()
                .put("type", "subscribe_entities")
                .put("entity_ids", JSONArray(found.map { it.entityId }))
        )
        stateSubscription = result.getInt("id")
    }

    // Last known state per panel in the compressed form of subscribe_entities ("s", "a")
    private val rawStates = mutableMapOf<String, JSONObject>()

    private fun onEvent(message: JSONObject) {
        val event = message.optJSONObject("event") ?: return
        when (message.optInt("id")) {
            stateSubscription -> applyEntityChanges(event)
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
                applyDiff(current, changed.getJSONObject(id))
            }
        }
        val removed = event.optJSONArray("r")?.let { r -> (0 until r.length()).map { r.optString(it) } }.orEmpty()
        removed.forEach { rawStates.remove(it) }
        _panels.update { panels ->
            panels.filterKeys { it !in removed } + rawStates.mapValues { (id, raw) -> AlarmPanel.fromCompressed(id, raw) }
        }
    }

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
