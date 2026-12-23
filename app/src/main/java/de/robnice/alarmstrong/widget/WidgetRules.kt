package de.robnice.alarmstrong.widget

import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode

/** What a tap in the widget may do; the widget can be on the lock screen, where anyone can tap it. */
object WidgetRules {
    /** Setting the panel to [mode] (null = disarm) needs an Alarmo code. */
    fun needsCode(panel: AlarmPanel, mode: ArmMode?): Boolean =
        if (mode == null) panel.codeNeededToDisarm else panel.codeNeededToArm

    /**
     * Lowers the protection, or may do so: disarming, and switching an armed panel to another mode,
     * which may watch fewer sensors.
     */
    private fun mayWeaken(panel: AlarmPanel, mode: ArmMode?): Boolean = mode == null || panel.state != AlarmState.DISARMED

    /** Without a code only the lock of the phone protects these actions: it has to be unlocked first. */
    fun needsUnlock(panel: AlarmPanel, mode: ArmMode?): Boolean = mayWeaken(panel, mode) && !needsCode(panel, mode)

    /** Can be done from the widget itself, without a screen for the code or for unlocking. */
    fun isDirect(panel: AlarmPanel, mode: ArmMode?): Boolean = !mayWeaken(panel, mode) && !needsCode(panel, mode)

    /** Alarmo has done what was asked (or is on its way to it). */
    fun isReached(panel: AlarmPanel, mode: ArmMode?): Boolean =
        if (mode == null) panel.state == AlarmState.DISARMED
        else panel.state == mode.state || panel.state == AlarmState.ARMING
}
