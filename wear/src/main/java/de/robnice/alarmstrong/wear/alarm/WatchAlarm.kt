package de.robnice.alarmstrong.wear.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import de.robnice.alarmstrong.core.WatchSignal
import de.robnice.alarmstrong.wear.R
import de.robnice.alarmstrong.wear.WearMainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Signals entry delay and alarm on the wrist, as the phone reports them: vibrates until muted or
 * disarmed and shows a notification that opens [WatchAlarmActivity].
 */
class WatchAlarm(private val context: Context) {

    private val _signals = MutableStateFlow<List<WatchSignal>>(emptyList())
    val signals: StateFlow<List<WatchSignal>> = _signals.asStateFlow()

    /** What the watch vibrates for: null, entry delay (false) or alarm (true). */
    private var vibratingForAlarm: Boolean? = null

    /** Visible activities of the app: there a notification would only cover the buttons. */
    private var visible = 0
    private val onScreen get() = visible > 0

    init {
        val channel = NotificationChannel(
            CHANNEL_ID, context.getString(R.string.signal_channel), NotificationManager.IMPORTANCE_HIGH
        ).apply {
            // Wear OS lights up only for a notification that alerts; the app itself keeps vibrating after that
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** The phone's signals changed; empty = all over. */
    @Synchronized
    fun update(now: List<WatchSignal>) {
        val before = _signals.value.associateBy { it.panelId }
        // Muted on the watch counts here even if the phone has not heard of it; a new kind starts afresh
        _signals.value = now.map { signal ->
            val previous = before[signal.panelId]
            if (previous?.muted == true && previous.alarm == signal.alarm) signal.copy(muted = true) else signal
        }
        refresh()
    }

    /** Stops the vibration; the hint stays and Alarmo is not touched. */
    @Synchronized
    fun mute() {
        _signals.value = _signals.value.map { it.copy(muted = true) }
        refresh()
    }

    @Synchronized
    fun activityStarted() {
        visible++
        notify(_signals.value, isNew = false)
    }

    @Synchronized
    fun activityStopped() {
        visible--
        notify(_signals.value, isNew = false)
    }

    private fun refresh() {
        val signals = _signals.value
        val unmuted = signals.filter { !it.muted }
        val wanted = if (unmuted.isEmpty()) null else unmuted.any { it.alarm }
        val started = wanted != null && wanted != vibratingForAlarm
        if (wanted != vibratingForAlarm) {
            vibratingForAlarm = wanted
            vibrator().cancel()
            if (wanted != null) vibrate(if (wanted) ALARM_PATTERN else ENTRY_PATTERN)
        }
        notify(signals, started)
    }

    private fun notify(signals: List<WatchSignal>, isNew: Boolean) {
        val manager = NotificationManagerCompat.from(context)
        // Only a newly posted notification opens full screen, so the entry delay makes room for the alarm
        if (signals.isEmpty() || isNew || onScreen) manager.cancel(NOTIFICATION_ID)
        if (signals.isEmpty() || onScreen) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val alarm = signals.any { it.alarm }
        val shown = signals.filter { it.alarm == alarm }
        // Once muted there is nothing left to show full screen: open the app
        val target = if (signals.any { !it.muted }) WatchAlarmActivity.intent(context)
        else Intent(context, WearMainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val open = PendingIntent.getActivity(
            context, 0, target, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(if (alarm) R.string.state_triggered else R.string.state_pending).replace("\u00AD", ""))
            .setContentText(shown.joinToString(", ") { it.name })
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(!isNew)
            .setContentIntent(open)
        if (isNew) builder.setFullScreenIntent(open, true)
        manager.notify(NOTIFICATION_ID, builder.build())
    }

    private fun vibrator(): Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    // USAGE_ALARM: allowed while the app is in the background, and in silent mode too
    private fun vibrate(pattern: LongArray) {
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        @Suppress("DEPRECATION")
        vibrator().vibrate(VibrationEffect.createWaveform(pattern, 0), attributes)
    }

    private companion object {
        const val CHANNEL_ID = "alarm_signal"
        const val NOTIFICATION_ID = 1001
        val ENTRY_PATTERN = longArrayOf(0, 400, 600)
        val ALARM_PATTERN = longArrayOf(0, 1000, 300)
    }
}
