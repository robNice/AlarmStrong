package de.robnice.alarmstrong.core.alarmo

import org.json.JSONArray
import org.json.JSONObject

/** States of an alarm_control_panel entity. */
enum class AlarmState(val haValue: String) {
    DISARMED("disarmed"),
    ARMED_HOME("armed_home"),
    ARMED_AWAY("armed_away"),
    ARMED_NIGHT("armed_night"),
    ARMED_VACATION("armed_vacation"),
    ARMED_CUSTOM_BYPASS("armed_custom_bypass"),
    ARMING("arming"),
    PENDING("pending"),
    TRIGGERED("triggered"),
    UNAVAILABLE("unavailable"),
    UNKNOWN("unknown");

    val isArmed: Boolean get() = name.startsWith("ARMED_")

    companion object {
        fun from(value: String?): AlarmState = entries.firstOrNull { it.haValue == value } ?: UNKNOWN
    }
}

/**
 * Arm modes with their service and the bit in "supported_features"
 * (AlarmControlPanelEntityFeature of Home Assistant).
 */
enum class ArmMode(val service: String, val featureBit: Int, val state: AlarmState, val alarmoMode: String) {
    HOME("alarm_arm_home", 1, AlarmState.ARMED_HOME, "home"),
    AWAY("alarm_arm_away", 2, AlarmState.ARMED_AWAY, "away"),
    NIGHT("alarm_arm_night", 4, AlarmState.ARMED_NIGHT, "night"),
    VACATION("alarm_arm_vacation", 32, AlarmState.ARMED_VACATION, "vacation"),
    CUSTOM_BYPASS("alarm_arm_custom_bypass", 16, AlarmState.ARMED_CUSTOM_BYPASS, "custom");

    companion object {
        fun fromState(state: AlarmState): ArmMode? = entries.firstOrNull { it.state == state }

        fun supported(features: Int): List<ArmMode> = entries.filter { features and it.featureBit != 0 }
    }
}

/** Attribute "code_format": no code, digits (keypad) or free text. */
enum class CodeFormat(val haValue: String?) {
    NONE(null), NUMBER("number"), TEXT("text");

    companion object {
        fun from(value: String?): CodeFormat = when (value) {
            "number" -> NUMBER
            "text" -> TEXT
            else -> NONE
        }
    }
}

/** Readable name for an entity whose real name is not known: "alarm_control_panel.living_room" -> "Living room". */
fun nameFromEntityId(entityId: String): String =
    entityId.substringAfter('.').replace('_', ' ').trim().replaceFirstChar { it.uppercase() }.ifEmpty { entityId }

data class AlarmPanel(
    val entityId: String,
    val name: String,
    val state: AlarmState,
    val modes: List<ArmMode>,
    val codeFormat: CodeFormat,
    /** A code is also needed to arm (Alarmo: "Require code for arming"). */
    val codeArmRequired: Boolean,
    /** Alarmo: the mode that is being armed (during "arming") or that is active. */
    val armMode: ArmMode?,
    /** Alarmo: sensors that are open right now (entity ids). */
    val openSensors: List<String>,
    /** Alarmo: sensors that are bypassed in the current arm mode (entity ids). */
    val bypassedSensors: List<String>,
    val changedBy: String?
) {
    val codeNeededToDisarm: Boolean get() = codeFormat != CodeFormat.NONE
    /**
     * While armed, Alarmo reports here whether switching the mode needs a code; the code format is then
     * missing if disarming needs none.
     */
    val codeNeededToArm: Boolean get() = codeArmRequired && (codeFormat != CodeFormat.NONE || state.isArmed)

    /** The state object [fromState] reads: what is needed to show and switch the panel. */
    fun toState(): JSONObject = JSONObject()
        .put("entity_id", entityId)
        .put("state", state.haValue)
        .put(
            "attributes",
            JSONObject()
                .put("friendly_name", name)
                .put("supported_features", modes.sumOf { it.featureBit })
                .put("code_format", codeFormat.haValue ?: JSONObject.NULL)
                .put("code_arm_required", codeArmRequired)
                .put("arm_mode", armMode?.state?.haValue ?: JSONObject.NULL)
        )

    companion object {
        /** Builds a panel from a state object of "get_states" or "state_changed". */
        fun fromState(state: JSONObject): AlarmPanel {
            val entityId = state.getString("entity_id")
            val attributes = state.optJSONObject("attributes") ?: JSONObject()
            return AlarmPanel(
                entityId = entityId,
                name = attributes.optString("friendly_name").ifBlank { entityId.substringAfter('.') },
                state = AlarmState.from(state.optString("state")),
                modes = ArmMode.supported(attributes.optInt("supported_features")),
                codeFormat = CodeFormat.from(attributes.optStringOrNull("code_format")),
                codeArmRequired = attributes.optBoolean("code_arm_required", false),
                armMode = attributes.optStringOrNull("arm_mode")?.let { ArmMode.fromState(AlarmState.from(it)) },
                openSensors = entityIds(attributes.opt("open_sensors")),
                bypassedSensors = entityIds(attributes.opt("bypassed_sensors")),
                changedBy = attributes.optStringOrNull("changed_by")
            )
        }

        /** Builds a panel from the compressed form of subscribe_entities ("s" = state, "a" = attributes). */
        fun fromCompressed(entityId: String, raw: JSONObject): AlarmPanel = fromState(
            JSONObject()
                .put("entity_id", entityId)
                .put("state", raw.optString("s"))
                .put("attributes", raw.optJSONObject("a") ?: JSONObject())
        )

        /** Alarmo marks its panels with these attributes; used when the entity registry is not readable. */
        fun looksLikeAlarmo(state: JSONObject): Boolean {
            val attributes = state.optJSONObject("attributes") ?: return false
            return attributes.has("arm_mode") || attributes.has("open_sensors")
        }
    }
}

internal fun JSONObject.optStringOrNull(key: String): String? =
    if (isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }

/** Entity ids from a list or from the keys of an object ({"binary_sensor.door": "on"}). */
internal fun entityIds(value: Any?): List<String> = when (value) {
    is JSONArray -> (0 until value.length()).mapNotNull { value.optString(it).takeIf(String::isNotEmpty) }
    is JSONObject -> value.keys().asSequence().toList()
    else -> emptyList()
}
