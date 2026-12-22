package de.robnice.alarmstrong.wear.sync

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import de.robnice.alarmstrong.core.WatchProtocol
import de.robnice.alarmstrong.core.WatchSyncContract
import de.robnice.alarmstrong.wear.container
import kotlinx.coroutines.runBlocking

/** Google Play services starts it when the phone changes its data, also while the app is closed. */
class PhoneListenerService : WearableListenerService() {

    // Runs on a background thread
    override fun onDataChanged(events: DataEventBuffer) {
        class Change(val path: String?, val node: String?, val data: DataMap?)

        val changes = events.map { event ->
            val item = event.dataItem
            Change(
                item.uri.path, item.uri.host,
                if (event.type == DataEvent.TYPE_CHANGED) DataMapItem.fromDataItem(item).dataMap else null
            )
        }
        val container = container
        runBlocking {
            changes.forEach { change ->
                if (!container.phone.accepts(change.node)) return@forEach
                when (change.path) {
                    WatchSyncContract.PATH_STATE ->
                        if (change.data != null) container.phone.take(change.data) else container.connection.clear()
                    WatchSyncContract.PATH_SIGNALS -> container.alarm.update(
                        WatchProtocol.decodeSignals(change.data?.getString(WatchSyncContract.KEY_SIGNALS))
                    )
                }
            }
        }
    }
}
