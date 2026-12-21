package de.robnice.alarmstrong.core

/**
 * Names shared by the phone and the watch app for the Wear OS Data Layer.
 * The phone publishes the connection (URL, token, chosen panels) as a DataItem; the watch
 * takes it over and asks for it with a message when it is missing.
 */
object WatchSyncContract {
    const val CAPABILITY_PHONE = "alarmstrong_phone"
    const val CAPABILITY_WATCH = "alarmstrong_watch"

    const val PATH_STATE = "/alarmstrong/state"
    const val PATH_REQUEST_STATE = "/alarmstrong/request_state"
    const val PATH_ALARM = "/alarmstrong/alarm"

    const val KEY_HA_URL = "ha_url"
    const val KEY_HA_TOKEN = "ha_token"
    const val KEY_PANELS = "panels"
}
