package de.robnice.alarmstrong.wear.sync

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import de.robnice.alarmstrong.core.WatchProtocol
import de.robnice.alarmstrong.core.WatchSyncContract
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.wear.data.Connection
import de.robnice.alarmstrong.wear.data.ConnectionStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/** The watch's side of the Data Layer: takes over the connection and asks the phone. */
class PhoneLink(context: Context, private val store: ConnectionStore) {

    private val dataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val capabilityClient = Wearable.getCapabilityClient(context)
    private val nodeClient = Wearable.getNodeClient(context)

    /**
     * Every phone with Alarmstrong on the same Google account publishes its own data and the watch
     * sees all of it. Only the phone it is paired with counts: the nearby one.
     */
    suspend fun accepts(nodeId: String?): Boolean {
        val paired = pairedPhone() ?: return true
        return nodeId == paired
    }

    private suspend fun pairedPhone(): String? =
        attempt("paired phone") { nodeClient.connectedNodes.await().firstOrNull { it.isNearby }?.id }

    fun take(data: DataMap) = store.save(
        Connection(
            haUrl = data.getString(WatchSyncContract.KEY_HA_URL).orEmpty(),
            haToken = data.getString(WatchSyncContract.KEY_HA_TOKEN).orEmpty(),
            panels = data.getStringArrayList(WatchSyncContract.KEY_PANELS).orEmpty(),
            panelNames = ConnectionStore.parseNames(data.getString(WatchSyncContract.KEY_PANEL_NAMES))
        )
    )

    /**
     * Data that arrived before the app was installed raises no event, so it is read when the app
     * opens. The phone is asked too: it then looks for panels that changed in Home Assistant.
     */
    suspend fun refresh() {
        attempt("refresh") {
            val uri = Uri.Builder().scheme(PutDataRequest.WEAR_URI_SCHEME).path(WatchSyncContract.PATH_STATE).build()
            val paired = pairedPhone()
            val items = dataClient.getDataItems(uri).await()
            val data = try {
                items.firstOrNull { paired == null || it.uri.host == paired }?.let { DataMapItem.fromDataItem(it).dataMap }
            } finally {
                items.release()
            }
            if (data != null) take(data)
            phone()?.let { messageClient.sendMessage(it, WatchSyncContract.PATH_REQUEST_STATE, null).await() }
        }
    }

    /** The chosen panels as the phone sees them; null if the phone cannot be reached or is offline itself. */
    suspend fun panels(): List<AlarmPanel>? =
        ask(WatchSyncContract.PATH_PANELS)?.takeIf { it.isNotEmpty() }?.let(WatchProtocol::decodePanels)

    suspend fun countdown(panelId: String): Double? =
        ask(WatchSyncContract.PATH_COUNTDOWN, panelId)?.toDoubleOrNull()

    suspend fun execute(command: PanelCommand): CommandResult =
        ask(WatchSyncContract.PATH_COMMAND, WatchProtocol.encodeCommand(command))?.let(WatchProtocol::decodeResult)
            ?: CommandResult.Failed(HaException.NOT_CONNECTED)

    suspend fun mute() {
        attempt("mute") { phone()?.let { messageClient.sendMessage(it, WatchSyncContract.PATH_MUTE, null).await() } }
    }

    private suspend fun ask(path: String, request: String = ""): String? = attempt(path) {
        withTimeout(ANSWER_MILLIS) {
            phone()?.let { messageClient.sendRequest(it, path, request.encodeToByteArray()).await().decodeToString() }
        }
    }

    private suspend fun phone(): String? {
        val nodes = capabilityClient
            .getCapability(WatchSyncContract.CAPABILITY_PHONE, CapabilityClient.FILTER_REACHABLE).await().nodes
        return (nodes.firstOrNull { it.isNearby } ?: nodes.firstOrNull())?.id
    }

    private suspend fun <T> attempt(what: String, block: suspend () -> T): T? = try {
        block()
    } catch (e: TimeoutCancellationException) {
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.i(TAG, "Phone ($what): ${e.message}")
        null
    }

    private companion object {
        const val TAG = "AlarmstrongPhoneLink"
        // The phone may have to start the app and connect first (up to 8 s), then carry out the command
        const val ANSWER_MILLIS = 15_000L
    }
}
