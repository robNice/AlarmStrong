package de.robnice.alarmstrong.sync

import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.core.WatchProtocol
import de.robnice.alarmstrong.core.WatchSyncContract
import de.robnice.alarmstrong.core.alarmo.CommandResult
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.asTask

/** Messages and requests of the watch app; Google Play services starts it, also while the app is closed. */
class WatchRequestService : WearableListenerService() {

    override fun onMessageReceived(event: MessageEvent) {
        val container = container
        when (event.path) {
            WatchSyncContract.PATH_REQUEST_STATE -> container.scope.launch { container.watchSync.publishNow() }
            WatchSyncContract.PATH_MUTE -> container.watchSync.muteAll()
        }
    }

    override fun onRequest(nodeId: String, path: String, request: ByteArray): Task<ByteArray>? {
        val container = container
        val sync = container.watchSync
        val text = request.decodeToString()
        val answer: suspend () -> String = when (path) {
            WatchSyncContract.PATH_PANELS -> {
                { sync.panels()?.let(WatchProtocol::encodePanels).orEmpty() }
            }
            WatchSyncContract.PATH_COUNTDOWN -> {
                { sync.countdown(text)?.toString().orEmpty() }
            }
            WatchSyncContract.PATH_COMMAND -> {
                {
                    val command = WatchProtocol.decodeCommand(text)
                    WatchProtocol.encodeResult(
                        if (command == null) CommandResult.Failed(CommandResult.NOT_ALLOWED) else sync.execute(command)
                    )
                }
            }
            else -> return null
        }
        return container.scope.async { answer().encodeToByteArray() }.asTask()
    }
}
