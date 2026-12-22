package de.robnice.alarmstrong.wear

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.robnice.alarmstrong.wear.alarm.WatchAlarmActivity
import de.robnice.alarmstrong.wear.ui.WearRoot
import de.robnice.alarmstrong.wear.ui.WearViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class WearMainActivity : ComponentActivity() {

    private val viewModel: WearViewModel by lazy {
        ViewModelProvider(this, viewModelFactory { initializer { WearViewModel(container) } })[WearViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate, as the library requires
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) disarmFrom(intent)
        setContent { WearRoot(viewModel) }
        val container = container
        // Needed for alarms; asked once the watch has something to show (Android asks only once or twice)
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            lifecycleScope.launch {
                container.connection.value.filterNotNull().first()
                // Without the result API: it wants a newer Fragment library than Play services brings
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
            }
        }
        // While the app is open Android shows only the notification, so it opens the alarm itself
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                container.alarm.signals
                    .map { all -> all.filter { !it.muted }.map { it.panelId to it.alarm }.toSet() }
                    .distinctUntilChanged()
                    .collect { if (it.isNotEmpty()) startActivity(WatchAlarmActivity.intent(this@WearMainActivity)) }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        disarmFrom(intent)
    }

    override fun onStart() {
        super.onStart()
        container.alarm.activityStarted()
        container.remote.start()
        lifecycleScope.launch { container.phone.refresh() }
    }

    override fun onStop() {
        container.remote.stop()
        container.alarm.activityStopped()
        super.onStop()
    }

    private fun disarmFrom(intent: Intent) {
        intent.getStringExtra(EXTRA_DISARM)?.let(viewModel::disarmWhenReady)
    }

    companion object {
        private const val EXTRA_DISARM = "disarm"

        /** Opens the app at a panel and starts disarming it (with the code, if one is needed). */
        fun disarmIntent(context: Context, panelId: String): Intent =
            Intent(context, WearMainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(EXTRA_DISARM, panelId)
    }
}
