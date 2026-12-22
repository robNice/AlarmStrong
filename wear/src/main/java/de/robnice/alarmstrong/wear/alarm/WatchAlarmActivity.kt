package de.robnice.alarmstrong.wear.alarm

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import de.robnice.alarmstrong.core.WatchSignal
import de.robnice.alarmstrong.wear.R
import de.robnice.alarmstrong.wear.ui.AlarmstrongWearTheme
import de.robnice.alarmstrong.wear.WearMainActivity
import de.robnice.alarmstrong.wear.container
import de.robnice.alarmstrong.wear.ui.StateColors
import de.robnice.alarmstrong.wear.ui.secondsUntil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Entry delay or alarm, full screen: muting stops the vibration, disarming is a separate step in the app. */
class WatchAlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val container = container
        setContent {
            val signals by container.alarm.signals.collectAsStateWithLifecycle()
            val unmuted = signals.filter { !it.muted }
            var hadSignal by remember { mutableStateOf(false) }
            LaunchedEffect(unmuted.isEmpty()) {
                if (unmuted.isEmpty()) {
                    // The phone may open this before the signal itself has arrived
                    if (!hadSignal) delay(ARRIVAL_MILLIS)
                    finish()
                } else {
                    hadSignal = true
                }
            }
            val alarm = unmuted.any { it.alarm }
            val shown = unmuted.filter { it.alarm == alarm }
            AlarmstrongWearTheme {
                if (shown.isNotEmpty()) SignalScreen(shown, alarm, onMute = ::mute) {
                    mute()
                    startActivity(WearMainActivity.disarmIntent(this, shown.first().panelId))
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        container.alarm.activityStarted()
    }

    override fun onStop() {
        container.alarm.activityStopped()
        super.onStop()
    }

    private fun mute() {
        val container = container
        container.alarm.mute()
        container.scope.launch { container.phone.mute() }
    }

    companion object {
        private const val ARRIVAL_MILLIS = 4_000L

        fun intent(context: Context): Intent =
            Intent(context, WatchAlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

@Composable
private fun SignalScreen(signals: List<WatchSignal>, alarm: Boolean, onMute: () -> Unit, onDisarm: () -> Unit) {
    val color = if (alarm) StateColors.Triggered else StateColors.Delay
    val seconds = secondsUntil(signals.mapNotNull { it.endMillis }.minOrNull())
    Column(
        Modifier
            .fillMaxSize()
            .background(color)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            if (alarm) Icons.Filled.NotificationsActive else Icons.Filled.Timer,
            contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)
        )
        // One line on small watches too, so without the soft hyphens for the narrow card in the app
        BasicText(
            stringResource(if (alarm) R.string.state_triggered else R.string.state_pending).replace("\u00AD", ""),
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            ),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 17.sp, stepSize = 0.5.sp)
        )
        if (seconds != null) Text(
            "%d:%02d".format(seconds / 60, seconds % 60),
            color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge
        )
        Text(
            signals.joinToString(", ") { it.name },
            color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onDisarm,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text(stringResource(R.string.action_disarm), Modifier.fillMaxWidth(), textAlign = TextAlign.Center, maxLines = 1) }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onMute,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.35f), contentColor = Color.White),
            contentPadding = PaddingValues(6.dp),
            modifier = Modifier.size(width = 64.dp, height = 36.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.VolumeOff, contentDescription = stringResource(R.string.action_mute),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
