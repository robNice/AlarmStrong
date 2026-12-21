package de.robnice.alarmstrong.core.alarmo

import org.json.JSONObject

/** Sensor types of Alarmo ("type" in the sensor configuration). */
enum class SensorType(val alarmoValue: String) {
    DOOR("door"),
    WINDOW("window"),
    MOTION("motion"),
    TAMPER("tamper"),
    ENVIRONMENTAL("environmental"),
    OTHER("other");

    companion object {
        fun from(value: String?): SensorType = entries.firstOrNull { it.alarmoValue == value } ?: OTHER
    }
}

/** A sensor configured in Alarmo, with its live state from Home Assistant. */
data class AlarmoSensor(
    val entityId: String,
    val name: String,
    val type: SensorType,
    /** Alarmo area id the sensor belongs to. */
    val areaId: String?,
    /** Arm modes in which the sensor is watched. */
    val modes: List<AlarmState>,
    /** Watched in every state, also when disarmed (e.g. smoke, tamper). */
    val alwaysOn: Boolean,
    /** Home Assistant state, e.g. "on", "off", "unavailable". */
    val state: String,
    /** When the state last changed, epoch milliseconds. */
    val lastChanged: Long?
) {
    val isUnavailable: Boolean get() = state == "unavailable" || state == "unknown"

    /** Open, motion detected, alarm: the states that would trigger or block Alarmo. */
    val isActive: Boolean get() = state in ACTIVE_STATES

    companion object {
        private val ACTIVE_STATES = setOf("on", "open", "opening", "unlocked", "detected")

        /** Builds the sensor from an entry of "alarmo/sensors" and the compressed state ("s", "lc", "lu", "a"). */
        fun from(config: JSONObject, raw: JSONObject?): AlarmoSensor {
            val entityId = config.getString("entity_id")
            val modes = config.optJSONArray("modes")
            return AlarmoSensor(
                entityId = entityId,
                name = raw?.optJSONObject("a")?.optStringOrNull("friendly_name")
                    ?: config.optStringOrNull("name")
                    ?: entityId.substringAfter('.'),
                type = SensorType.from(config.optStringOrNull("type")),
                areaId = config.optStringOrNull("area"),
                modes = if (modes == null) emptyList()
                else (0 until modes.length()).map { AlarmState.from(modes.optString(it)) }.filter { it.isArmed },
                alwaysOn = config.optBoolean("always_on", false),
                state = raw?.optString("s").orEmpty().ifEmpty { "unknown" },
                lastChanged = raw?.changedAtMillis()
            )
        }
    }
}

/** last_changed of a compressed state: "lc", or "lu" if both are the same (then HA leaves "lc" out). */
internal fun JSONObject.changedAtMillis(): Long? {
    val seconds = when {
        has("lc") -> optDouble("lc")
        has("lu") -> optDouble("lu")
        else -> return null
    }
    return if (seconds.isNaN()) null else (seconds * 1000).toLong()
}
