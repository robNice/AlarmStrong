package de.robnice.alarmstrong.core

/**
 * Names shared by the phone and the watch app for the Wear OS Data Layer.
 * The phone publishes the connection (URL, token, chosen panels) and running signals (entry delay,
 * alarm) as DataItems. The watch asks for the connection with a message when it is opened, and
 * sends requests to the phone while it cannot reach Home Assistant itself.
 */
object WatchSyncContract {
    const val CAPABILITY_PHONE = "alarmstrong_phone"
    const val CAPABILITY_WATCH = "alarmstrong_watch"

    /** DataItem: the connection. */
    const val PATH_STATE = "/alarmstrong/state"
    /** DataItem: what the phone signals right now ([WatchSignal]). */
    const val PATH_SIGNALS = "/alarmstrong/signals"

    /** Message: the app on the watch was opened and wants current connection data. */
    const val PATH_REQUEST_STATE = "/alarmstrong/request_state"
    /** Message: the signal was muted on the watch. */
    const val PATH_MUTE = "/alarmstrong/mute"

    /** Link that opens the running signal on the watch, started by the phone. */
    const val LINK_SIGNAL = "alarmstrong://signal"

    /** Requests with an answer: chosen panels, countdown of a panel, [PanelCommand]. */
    const val PATH_PANELS = "/alarmstrong/panels"
    const val PATH_COUNTDOWN = "/alarmstrong/countdown"
    const val PATH_COMMAND = "/alarmstrong/command"

    const val KEY_HA_URL = "ha_url"
    const val KEY_HA_TOKEN = "ha_token"
    const val KEY_PANELS = "panels"
    const val KEY_PANEL_NAMES = "panel_names"
    const val KEY_SIGNALS = "signals"
}
