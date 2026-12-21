package de.robnice.alarmstrong.core.alarmo

import org.json.JSONObject

/** A state change of a panel or sensor. */
data class HistoryEntry(
    val entityId: String,
    val state: String,
    /** Epoch milliseconds. */
    val time: Long,
    /** Alarmo panels: who armed or disarmed. */
    val changedBy: String?
)

/** Countdown of Alarmo while arming (exit delay) or pending (entry delay). */
data class Countdown(val totalSeconds: Int, val remainingSeconds: Double)

/**
 * Parses the result of "history/history_during_period" (compressed: "s", "a", "lu", "lc").
 * The first entry of each entity is the state at the start time, not a change, so it is skipped;
 * so are entries whose state did not change (attribute updates).
 */
internal fun parseHistory(result: JSONObject, limit: Int): List<HistoryEntry> {
    val entries = mutableListOf<HistoryEntry>()
    result.keys().forEach { entityId ->
        val list = result.optJSONArray(entityId) ?: return@forEach
        var previous: String? = null
        for (i in 0 until list.length()) {
            val item = list.optJSONObject(i) ?: continue
            val state = item.optString("s")
            if (i > 0 && state != previous) {
                val time = item.changedAtMillis() ?: continue
                entries += HistoryEntry(
                    entityId = entityId,
                    state = state,
                    time = time,
                    changedBy = item.optJSONObject("a")?.optStringOrNull("changed_by")
                )
            }
            previous = state
        }
    }
    return entries.sortedByDescending { it.time }.take(limit)
}
