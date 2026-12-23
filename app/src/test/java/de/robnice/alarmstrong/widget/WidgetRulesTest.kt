package de.robnice.alarmstrong.widget

import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CodeFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetRulesTest {
    private fun panel(state: AlarmState, format: CodeFormat = CodeFormat.NONE, codeToArm: Boolean = false) = AlarmPanel(
        "alarm_control_panel.house", "House", state, ArmMode.entries, format, codeToArm, null, emptyList(), emptyList(), null
    )

    @Test
    fun `without a code only arming a disarmed panel is direct`() {
        AlarmState.entries.forEach { state ->
            assertEquals(state.name, state == AlarmState.DISARMED, WidgetRules.isDirect(panel(state), ArmMode.AWAY))
            assertFalse(state.name, WidgetRules.isDirect(panel(state), null))
        }
    }

    @Test
    fun `without a code disarming and switching the mode need an unlocked phone`() {
        val armed = panel(AlarmState.ARMED_AWAY)
        assertTrue(WidgetRules.needsUnlock(armed, null))
        assertTrue(WidgetRules.needsUnlock(armed, ArmMode.HOME))
        assertFalse(WidgetRules.needsUnlock(panel(AlarmState.DISARMED), ArmMode.HOME))
    }

    @Test
    fun `the code takes the place of unlocking`() {
        val armed = panel(AlarmState.ARMED_AWAY, CodeFormat.NUMBER, codeToArm = true)
        assertTrue(WidgetRules.needsCode(armed, null))
        assertFalse(WidgetRules.needsUnlock(armed, null))
        assertFalse(WidgetRules.needsUnlock(armed, ArmMode.HOME))
        assertFalse(WidgetRules.isDirect(panel(AlarmState.DISARMED, CodeFormat.NUMBER, codeToArm = true), ArmMode.HOME))
    }

    @Test
    fun `a code only for disarming leaves arming direct but not switching`() {
        assertTrue(WidgetRules.isDirect(panel(AlarmState.DISARMED, CodeFormat.NUMBER), ArmMode.AWAY))
        assertTrue(WidgetRules.needsUnlock(panel(AlarmState.ARMED_AWAY, CodeFormat.NUMBER), ArmMode.HOME))
    }

    @Test
    fun `arming counts as reached`() {
        assertTrue(WidgetRules.isReached(panel(AlarmState.ARMING), ArmMode.AWAY))
        assertFalse(WidgetRules.isReached(panel(AlarmState.ARMING), null))
        assertFalse(WidgetRules.isReached(panel(AlarmState.ARMED_HOME), ArmMode.AWAY))
        assertTrue(WidgetRules.isReached(panel(AlarmState.DISARMED), null))
    }
}
