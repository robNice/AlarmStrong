package de.robnice.alarmstrong

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.robnice.alarmstrong.ui.main.MainScreen
import de.robnice.alarmstrong.ui.main.MainViewModel
import de.robnice.alarmstrong.ui.settings.SettingsScreen
import de.robnice.alarmstrong.ui.settings.SettingsViewModel
import de.robnice.alarmstrong.ui.theme.AlarmstrongTheme
import de.robnice.alarmstrong.ui.theme.SystemBarsLikeTheme
import de.robnice.alarmstrong.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = container
        setContent {
            val settings by container.settings.collectAsStateWithLifecycle()
            AskForNotifications(settings?.let { it.entryWarning || it.alarmSignal } == true)
            var showSettings by rememberSaveable { mutableStateOf(false) }
            var openImport by rememberSaveable { mutableStateOf(false) }
            // A new key for each opening, so the settings start from the stored values again
            var settingsSession by rememberSaveable { mutableIntStateOf(0) }
            AlarmstrongTheme(themeMode = settings?.themeMode ?: ThemeMode.SYSTEM) {
                SystemBarsLikeTheme()
                if (showSettings) {
                    val viewModel: SettingsViewModel = viewModel(key = "settings-$settingsSession") { SettingsViewModel(container) }
                    SettingsScreen(viewModel, openImport, onClose = { showSettings = false })
                } else {
                    val mainViewModel: MainViewModel = viewModel { MainViewModel(container) }
                    MainScreen(container, mainViewModel, onOpenSettings = { import ->
                        openImport = import
                        settingsSession++
                        showSettings = true
                    })
                }
            }
        }
    }

    /** Entry delay warning and alarm show a notification: ask once for the permission (Android 13+). */
    @Composable
    private fun AskForNotifications(wanted: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
        var asked by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(wanted) {
            val granted = ContextCompat.checkSelfPermission(
                this@MainActivity, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (wanted && !granted && !asked) {
                asked = true
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Back in the foreground: do not wait for the next scheduled reconnect
        container.haClient.reconnectNow()
        // A start from the background may have been refused (e.g. after the app was stopped)
        container.startMonitorIfWanted()
    }
}
