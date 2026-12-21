package de.robnice.alarmstrong

import android.os.Bundle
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
import de.robnice.alarmstrong.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = container
        setContent {
            val settings by container.settings.collectAsStateWithLifecycle()
            var showSettings by rememberSaveable { mutableStateOf(false) }
            // A new key for each opening, so the settings start from the stored values again
            var settingsSession by rememberSaveable { mutableIntStateOf(0) }
            AlarmstrongTheme(themeMode = settings?.themeMode ?: ThemeMode.SYSTEM) {
                if (showSettings) {
                    val viewModel: SettingsViewModel = viewModel(key = "settings-$settingsSession") { SettingsViewModel(container) }
                    SettingsScreen(viewModel, onClose = { showSettings = false })
                } else {
                    val mainViewModel: MainViewModel = viewModel { MainViewModel(container) }
                    MainScreen(container, mainViewModel, onOpenSettings = {
                        settingsSession++
                        showSettings = true
                    })
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Back in the foreground: do not wait for the next scheduled reconnect
        container.haClient.reconnectNow()
    }
}
