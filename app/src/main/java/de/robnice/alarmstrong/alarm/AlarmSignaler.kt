package de.robnice.alarmstrong.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import de.robnice.alarmstrong.MainActivity
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.AlarmoRepository
import de.robnice.alarmstrong.data.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the phone signals for a panel. */
enum class SignalKind {
    /** Alarmo's entry delay runs: disarm before the alarm goes off. */
    ENTRY_DELAY,
    /** The alarm went off. */
    ALARM
}

/** A panel that the phone signals: [endMillis] when the entry delay ends (if known), [muted] on this phone. */
data class PanelSignal(val kind: SignalKind, val endMillis: Long?, val muted: Boolean)

/** Sound settings of one kind of signal. */
data class SignalSound(val sound: String?, val loud: Boolean, val vibrate: Boolean)

/**
 * Signals on the phone what happens at the alarm system: the entry delay (someone came in without
 * disarming) and the alarm itself, each with its own sound. Plays the sound (also in silent mode,
 * if wanted), vibrates and shows a notification. The sound can be muted on the phone without
 * disarming; a new state (entry delay becomes alarm) rings again.
 *
 * Works as long as the app process runs and is connected.
 */
class AlarmSignaler(
    private val context: Context,
    private val alarmo: AlarmoRepository,
    settings: StateFlow<Settings?>,
    private val scope: CoroutineScope
) {
    private val _signals = MutableStateFlow<Map<String, PanelSignal>>(emptyMap())
    /** Chosen panels the phone signals, by entity id. */
    val signals: StateFlow<Map<String, PanelSignal>> = _signals.asStateFlow()

    private var current: Settings? = null
    private var ringtone: Ringtone? = null
    private var ringing: SignalKind? = null
    private var vibrating = false

    init {
        createChannel()
        scope.launch {
            combine(alarmo.panels, settings) { panels, s -> panels to s }.collect { (panels, s) ->
                current = s
                update(panels, s)
            }
        }
    }

    /** Stops sound and vibration on this phone; the hint stays and Alarmo is not touched. */
    fun mute(entityId: String) {
        _signals.update { all -> all[entityId]?.let { all + (entityId to it.copy(muted = true)) } ?: all }
        refreshSound()
    }

    /** Plays a sound for a few seconds, for the settings. */
    fun preview(sound: SignalSound) {
        scope.launch {
            val tone = createRingtone(sound) ?: return@launch
            tone.play()
            delay(PREVIEW_MILLIS)
            tone.stop()
        }
    }

    @Synchronized
    private fun update(panels: Map<String, AlarmPanel>, settings: Settings?) {
        val before = _signals.value
        val now = settings?.panels.orEmpty().mapNotNull { id ->
            val kind = when (panels[id]?.state) {
                AlarmState.PENDING -> SignalKind.ENTRY_DELAY.takeIf { settings?.entryWarning == true }
                AlarmState.TRIGGERED -> SignalKind.ALARM.takeIf { settings?.alarmSignal == true }
                else -> null
            } ?: return@mapNotNull null
            // Same kind as before: keep countdown and muting; a new kind starts afresh
            val previous = before[id]?.takeIf { it.kind == kind }
            id to (previous ?: PanelSignal(kind, null, muted = false))
        }.toMap()
        _signals.value = now
        now.filter { (id, signal) -> signal.kind == SignalKind.ENTRY_DELAY && before[id]?.kind != SignalKind.ENTRY_DELAY }
            .keys.forEach(::loadEnd)
        refreshSound()
        // A new alarm alerts again, unless one is already ringing (Alarmo's master follows its area)
        val ringingBefore = before.values.any { it.kind == SignalKind.ALARM && !it.muted }
        val newAlarm = now.any { (id, signal) -> signal.kind == SignalKind.ALARM && before[id]?.kind != SignalKind.ALARM }
        refreshNotifications(panels, newAlarm && !ringingBefore)
    }

    private fun loadEnd(entityId: String) {
        scope.launch {
            val countdown = try {
                alarmo.countdown(entityId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            } ?: return@launch
            val end = System.currentTimeMillis() + (countdown.remainingSeconds * 1000).toLong()
            _signals.update { all ->
                all[entityId]?.takeIf { it.kind == SignalKind.ENTRY_DELAY }
                    ?.let { all + (entityId to it.copy(endMillis = end)) } ?: all
            }
            refreshNotifications(alarmo.panels.value)
        }
    }

    /** Plays the sound of the most urgent unmuted signal: the alarm before the entry delay. */
    @Synchronized
    private fun refreshSound() {
        val settings = current
        val unmuted = _signals.value.values.filter { !it.muted }.map { it.kind }
        val wanted = when {
            settings == null -> null
            SignalKind.ALARM in unmuted -> SignalKind.ALARM
            SignalKind.ENTRY_DELAY in unmuted -> SignalKind.ENTRY_DELAY
            else -> null
        }
        if (wanted == ringing) return
        ringtone?.stop()
        ringtone = null
        stopVibration()
        ringing = wanted
        if (wanted == null || settings == null) return
        val sound = soundOf(settings, wanted)
        ringtone = createRingtone(sound)?.apply {
            isLooping = true
            play()
        }
        if (sound.vibrate) startVibration(if (wanted == SignalKind.ALARM) ALARM_PATTERN else ENTRY_PATTERN)
    }

    private fun soundOf(settings: Settings, kind: SignalKind): SignalSound = when (kind) {
        SignalKind.ENTRY_DELAY -> SignalSound(settings.entryWarningSound, settings.entryWarningLoud, settings.entryWarningVibrate)
        SignalKind.ALARM -> SignalSound(settings.alarmSound, settings.alarmLoud, settings.alarmVibrate)
    }

    private fun createRingtone(sound: SignalSound): Ringtone? {
        val uri = sound.sound?.let(Uri::parse)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return null
        val usage = if (sound.loud) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION_EVENT
        return RingtoneManager.getRingtone(context, uri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        }
    }

    private fun vibrator(): Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    private fun startVibration(pattern: LongArray) {
        vibrating = true
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        @Suppress("DEPRECATION")
        vibrator().vibrate(VibrationEffect.createWaveform(pattern, 0), attributes)
    }

    private fun stopVibration() {
        if (!vibrating) return
        vibrating = false
        vibrator().cancel()
    }

    /**
     * Entry delay and alarm have their own notifications: Android opens the full-screen view only
     * for a newly posted notification, not when a shown one (the entry delay) changes.
     */
    @Synchronized
    private fun refreshNotifications(panels: Map<String, AlarmPanel>, newAlarm: Boolean = false) {
        val manager = NotificationManagerCompat.from(context)
        val signals = _signals.value
        val alarms = signals.filterValues { it.kind == SignalKind.ALARM }
        // The alarm is more urgent: no hint about an entry delay next to it
        val delays = if (alarms.isEmpty()) signals else emptyMap()
        if (alarms.isEmpty() || newAlarm) manager.cancel(ALARM_NOTIFICATION_ID)
        if (delays.isEmpty()) manager.cancel(ENTRY_NOTIFICATION_ID)
        if (signals.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        fun names(shown: Map<String, PanelSignal>) =
            shown.keys.joinToString(", ") { id -> current?.panelNames?.get(id) ?: panels[id]?.name ?: id }
        val texts = context.localized()
        if (alarms.isNotEmpty()) {
            val builder = notificationBuilder()
                .setContentTitle(texts.getString(R.string.alarm_notification_title, names(alarms)))
                .setContentText(texts.getString(R.string.alarm_notification_text))
            if (current?.alarmFullScreen == true) builder.setFullScreenIntent(activityIntent(AlarmActivity::class.java), true)
            manager.notify(ALARM_NOTIFICATION_ID, builder.build())
        } else {
            val builder = notificationBuilder()
                .setContentTitle(texts.getString(R.string.entry_warning_notification_title, names(delays)))
                .setContentText(texts.getString(R.string.entry_warning_notification_text))
            delays.values.mapNotNull { it.endMillis }.minOrNull()?.let { end ->
                builder.setWhen(end).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
            }
            if (current?.entryWarningFullScreen == true) builder.setFullScreenIntent(activityIntent(AlarmActivity::class.java), true)
            manager.notify(ENTRY_NOTIFICATION_ID, builder.build())
        }
    }

    private fun notificationBuilder() = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setContentIntent(activityIntent(MainActivity::class.java))

    private fun activityIntent(activity: Class<*>): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, activity).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.localized().getString(R.string.signal_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            // The app plays the sound itself (with the chosen tone and volume rules)
            setSound(null, null)
            enableVibration(false)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "alarm_signal"
        const val ENTRY_NOTIFICATION_ID = 1001
        const val ALARM_NOTIFICATION_ID = 1003
        const val PREVIEW_MILLIS = 3_000L
        val ENTRY_PATTERN = longArrayOf(0, 600, 400)
        val ALARM_PATTERN = longArrayOf(0, 1000, 300)
    }
}
