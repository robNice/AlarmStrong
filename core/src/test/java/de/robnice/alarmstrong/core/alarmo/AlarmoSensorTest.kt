package de.robnice.alarmstrong.core.alarmo

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmoSensorTest {

    @Test
    fun `sensor from Alarmo config and compressed state`() {
        val config = JSONObject(
            """{"entity_id":"binary_sensor.door","type":"door","modes":["armed_away","armed_home"],
               "always_on":false,"area":"1797887371","enabled":true}"""
        )
        val raw = JSONObject("""{"s":"on","lu":1797887545.5,"a":{"friendly_name":"Haustür"}}""")
        val sensor = AlarmoSensor.from(config, raw)
        assertEquals("Haustür", sensor.name)
        assertEquals(SensorType.DOOR, sensor.type)
        assertEquals("1797887371", sensor.areaId)
        assertEquals(listOf(AlarmState.ARMED_AWAY, AlarmState.ARMED_HOME), sensor.modes)
        assertTrue(sensor.isActive)
        assertEquals(1797887545500L, sensor.lastChanged)
    }

    @Test
    fun `sensor without state yet`() {
        val sensor = AlarmoSensor.from(JSONObject("""{"entity_id":"binary_sensor.smoke","type":"environmental","always_on":true}"""), null)
        assertEquals("smoke", sensor.name)
        assertTrue(sensor.isUnavailable)
        assertFalse(sensor.isActive)
        assertNull(sensor.lastChanged)
    }

    @Test
    fun `history skips the start state and attribute-only entries`() {
        val result = JSONObject(
            """{
              "alarm_control_panel.master":[
                {"s":"disarmed","lu":100.0,"a":{}},
                {"s":"arming","lu":200.0,"a":{"changed_by":"Robert"}},
                {"s":"arming","lu":205.0,"a":{"changed_by":"Robert"}},
                {"s":"armed_away","lu":260.0,"a":{"changed_by":"Robert"}}
              ],
              "binary_sensor.door":[
                {"s":"off","lu":50.0,"a":{}},
                {"s":"on","lc":230.0,"lu":231.0,"a":{}}
              ]
            }"""
        )
        val entries = parseHistory(result, limit = 10)
        assertEquals(listOf("armed_away", "on", "arming"), entries.map { it.state })
        assertEquals(230_000L, entries[1].time)
        assertEquals("Robert", entries[2].changedBy)
        assertEquals(2, parseHistory(result, limit = 2).size)
    }

    @Test
    fun `diff with a new state drops an old last_changed`() {
        val current = JSONObject("""{"s":"off","lc":10.0,"lu":20.0}""")
        AlarmoRepository.applyDiff(current, JSONObject("""{"+":{"s":"on","lu":30.0}}"""))
        assertEquals("on", current.getString("s"))
        assertEquals(30_000L, current.changedAtMillis())
    }
}
