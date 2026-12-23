package de.robnice.alarmstrong.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import de.robnice.alarmstrong.MainActivity
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.data.Settings
import de.robnice.alarmstrong.ui.main.stateLabel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Keeps the connection to Home Assistant open while the app is closed, so that the entry delay
 * warning and the alarm also come then ([AlarmSignaler] does the signalling; this service only keeps
 * the process and its connection alive). Shows the state of the chosen panels in a quiet, ongoing
 * notification, which Android requires for a foreground service.
 */
class MonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate() {
        super.onCreate()
        createChannel(this)
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID, notification(localized().getString(R.string.monitor_connecting)),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
        )
        val container = container
        scope.launch {
            combine(container.alarmo.panels, container.settings, container.haClient.state) { panels, settings, state ->
                val texts = localized()
                when (state) {
                    HaWebSocketClient.State.Connected -> settings?.panels.orEmpty().joinToString(" · ") { id ->
                        val name = container.panelName(id)
                        val panelState = panels[id]?.state
                        if (panelState == null) name else "$name: ${texts.getString(stateLabel(panelState))}"
                    }
                    HaWebSocketClient.State.AuthFailed -> texts.getString(R.string.monitor_auth_failed)
                    else -> texts.getString(R.string.monitor_connecting)
                }
            }.collect { text ->
                getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification(text))
            }
        }
        // Network back or changed (Wi-Fi ↔ mobile): connect again at once instead of waiting for the backoff
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = container.haClient.reconnectNow()
        }
        // Without it only the backoff of the client reconnects: slower, but no reason to stop watching
        runCatching { getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(callback) }
            .onSuccess { networkCallback = callback }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        container.haClient.reconnectNow()
        return START_STICKY
    }

    override fun onDestroy() {
        networkCallback?.let { runCatching { getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(it) } }
        scope.cancel()
        // Android removes the notification when the service is stopped, but an update may still have posted it again
        getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun notification(text: String) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(localized().getString(R.string.monitor_title))
        .setContentText(text)
        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .setContentIntent(
            PendingIntent.getActivity(
                this, 0,
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        )
        .build()

    companion object {
        private const val CHANNEL_ID = "monitor"
        private const val NOTIFICATION_ID = 1002

        /** Whether the settings ask for watching in the background (and there is something to watch). */
        fun wanted(settings: Settings): Boolean =
            // Also for panels that are missing right now, to notice when they are back
            settings.isConnectionSet && (settings.panels.isNotEmpty() || settings.hiddenPanels.isNotEmpty()) &&
                settings.backgroundMonitoring &&
                (settings.entryWarning || settings.alarmSignal)

        /**
         * Starts the service. Android allows this only from the foreground (or right after boot or an
         * update); otherwise it is started the next time the app is opened.
         */
        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, MonitorService::class.java))
            } catch (e: IllegalStateException) {
                // ForegroundServiceStartNotAllowedException: the app is in the background
            } catch (e: SecurityException) {
                // Foreground service permission missing
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, MonitorService::class.java))
        }

        private fun createChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.localized().getString(R.string.monitor_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}

/** Starts watching again after the phone was switched on and after an update of the app. */
class MonitorStartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        val container = context.container
        container.scope.launch {
            try {
                if (MonitorService.wanted(container.settings.filterNotNull().first())) MonitorService.start(context)
            } finally {
                pending.finish()
            }
        }
    }
}
