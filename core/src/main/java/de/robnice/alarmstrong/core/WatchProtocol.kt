package de.robnice.alarmstrong.core

import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import org.json.JSONArray
import org.json.JSONObject

/** An entry delay ([alarm] false) or alarm the phone signals; [endMillis] = end of the entry delay, if known. */
data class WatchSignal(
    val panelId: String,
    val name: String,
    val alarm: Boolean,
    val endMillis: Long?,
    val muted: Boolean
)

/** The JSON that phone and watch exchange over the Data Layer. Broken data is read as "nothing". */
object WatchProtocol {

    fun encodeSignals(signals: List<WatchSignal>): String = JSONArray(
        signals.map {
            JSONObject()
                .put("panel", it.panelId)
                .put("name", it.name)
                .put("alarm", it.alarm)
                .put("end", it.endMillis ?: JSONObject.NULL)
                .put("muted", it.muted)
        }
    ).toString()

    fun decodeSignals(json: String?): List<WatchSignal> = objects(json) {
        WatchSignal(
            panelId = it.getString("panel"),
            name = it.getString("name"),
            alarm = it.getBoolean("alarm"),
            endMillis = if (it.isNull("end")) null else it.getLong("end"),
            muted = it.getBoolean("muted")
        )
    }

    /** With the open sensors: from them the watch sees why arming ended without being armed. */
    fun encodePanels(panels: List<AlarmPanel>): String = JSONArray(
        panels.map { panel ->
            panel.toState().apply { getJSONObject("attributes").put("open_sensors", JSONArray(panel.openSensors)) }
        }
    ).toString()

    fun decodePanels(json: String?): List<AlarmPanel> = objects(json, AlarmPanel::fromState)

    fun encodeCommand(command: PanelCommand): String = JSONObject()
        .put("panel", command.panelId)
        .put("mode", command.mode?.name ?: JSONObject.NULL)
        .put("force", command.force)
        .put("code", command.code ?: JSONObject.NULL)
        .toString()

    /** Null for broken data and for an unknown mode: never do something else than what was asked. */
    fun decodeCommand(json: String?): PanelCommand? = runCatching {
        val o = JSONObject(json.orEmpty())
        PanelCommand(
            panelId = o.getString("panel"),
            mode = if (o.isNull("mode")) null else ArmMode.valueOf(o.getString("mode")),
            code = if (o.isNull("code")) null else o.getString("code"),
            force = o.getBoolean("force")
        ).takeIf { o.has("mode") }
    }.getOrNull()

    fun encodeResult(result: CommandResult): String = when (result) {
        CommandResult.Done -> JSONObject().put("result", "done")
        is CommandResult.OpenSensors -> JSONObject().put("result", "open_sensors").put("sensors", JSONArray(result.names))
        is CommandResult.Failed -> JSONObject().put("result", "failed").put("reason", result.reason)
    }.toString()

    fun decodeResult(json: String?): CommandResult = runCatching {
        val o = JSONObject(json.orEmpty())
        when (o.getString("result")) {
            "done" -> CommandResult.Done
            "open_sensors" -> o.getJSONArray("sensors").let { list ->
                CommandResult.OpenSensors((0 until list.length()).map(list::getString))
            }
            else -> CommandResult.Failed(o.getString("reason"))
        }
    }.getOrDefault(CommandResult.Failed(CommandResult.NO_ANSWER))

    private fun <T> objects(json: String?, read: (JSONObject) -> T): List<T> = runCatching {
        val list = JSONArray(json.orEmpty())
        (0 until list.length()).map { read(list.getJSONObject(it)) }
    }.getOrDefault(emptyList())
}
