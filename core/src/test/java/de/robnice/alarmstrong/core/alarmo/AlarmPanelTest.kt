package de.robnice.alarmstrong.core.alarmo

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmPanelTest {

    @Test
    fun namesFromEntityIds() {
        assertEquals("Living room", nameFromEntityId("alarm_control_panel.living_room"))
        assertEquals("Keller", nameFromEntityId("alarm_control_panel.keller"))
        assertEquals("alarm_control_panel.", nameFromEntityId("alarm_control_panel."))
    }

    private val alarmoState = JSONObject(
        """
        {
          "entity_id": "alarm_control_panel.alarmo",
          "state": "arming",
          "attributes": {
            "friendly_name": "Alarmo",
            "code_format": "number",
            "code_arm_required": false,
            "supported_features": 63,
            "arm_mode": "armed_away",
            "open_sensors": {"binary_sensor.front_door": "on"},
            "changed_by": null
          }
        }
        """
    )

    @Test
    fun `parses an Alarmo panel`() {
        val panel = AlarmPanel.fromState(alarmoState)
        assertEquals("Alarmo", panel.name)
        assertEquals(AlarmState.ARMING, panel.state)
        assertEquals(ArmMode.entries.toList(), panel.modes)
        assertEquals(CodeFormat.NUMBER, panel.codeFormat)
        assertEquals(ArmMode.AWAY, panel.armMode)
        assertEquals(listOf("binary_sensor.front_door"), panel.openSensors)
        assertNull(panel.changedBy)
        assertTrue(panel.codeNeededToDisarm)
        assertFalse(panel.codeNeededToArm)
        assertTrue(AlarmPanel.looksLikeAlarmo(alarmoState))
    }

    @Test
    fun `only supported modes and no code`() {
        val panel = AlarmPanel.fromState(
            JSONObject("""{"entity_id":"alarm_control_panel.house","state":"disarmed","attributes":{"supported_features":3,"code_format":null}}""")
        )
        assertEquals("house", panel.name)
        assertEquals(listOf(ArmMode.HOME, ArmMode.AWAY), panel.modes)
        assertEquals(CodeFormat.NONE, panel.codeFormat)
        assertFalse(panel.codeNeededToDisarm)
        assertFalse(AlarmPanel.looksLikeAlarmo(JSONObject("""{"attributes":{"supported_features":3}}""")))
    }

    @Test
    fun `switching the armed mode can need a code although disarming needs none`() {
        val panel = AlarmPanel.fromState(
            JSONObject("""{"entity_id":"alarm_control_panel.house","state":"armed_home","attributes":{"supported_features":3,"code_format":null,"code_arm_required":true}}""")
        )
        assertTrue(panel.codeNeededToArm)
        assertFalse(panel.codeNeededToDisarm)
    }

    @Test
    fun `applies a compressed diff`() {
        val raw = JSONObject("""{"s":"disarmed","a":{"friendly_name":"Alarmo","arm_mode":null,"open_sensors":null}}""")
        AlarmoRepository.applyDiff(raw, JSONObject("""{"+":{"s":"armed_home","a":{"arm_mode":"armed_home"}},"-":{"a":["open_sensors"]}}"""))
        val panel = AlarmPanel.fromCompressed("alarm_control_panel.alarmo", raw)
        assertEquals(AlarmState.ARMED_HOME, panel.state)
        assertEquals(ArmMode.HOME, panel.armMode)
        assertFalse(raw.getJSONObject("a").has("open_sensors"))
    }
}
