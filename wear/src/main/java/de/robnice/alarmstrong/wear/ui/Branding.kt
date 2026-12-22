package de.robnice.alarmstrong.wear.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import de.robnice.alarmstrong.wear.R

/** Turquoise of the logo. */
private val Turquoise = Color(0xFF00E8D6)

// Colors from the logo: turquoise accents on its dark blue gray
private val Colors = ColorScheme(
    primary = Turquoise,
    primaryDim = Color(0xFF00C4B5),
    primaryContainer = Color(0xFF004F4E),
    onPrimary = Color(0xFF003735),
    onPrimaryContainer = Color(0xFFB2EBE8),
    secondary = Color(0xFFB0CCCB),
    secondaryDim = Color(0xFF95B0AF),
    secondaryContainer = Color(0xFF324B4B),
    onSecondary = Color(0xFF1B3534),
    onSecondaryContainer = Color(0xFFCCE8E7),
    surfaceContainerLow = Color(0xFF0F1E29),
    surfaceContainer = Color(0xFF172B39),
    surfaceContainerHigh = Color(0xFF213A4B),
    onSurface = Color(0xFFEAF2F5),
    onSurfaceVariant = Color(0xFFB4C6CF)
)

@Composable
fun AlarmstrongWearTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = Colors, content = content)

/** Icon and wordmark, as in the title of the phone app. */
@Composable
fun AppTitle(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        AppIcon(Modifier.size(22.dp))
        Spacer(Modifier.width(5.dp))
        Wordmark(Modifier.height(15.dp))
    }
}

/** The wordmark of the logo, as in the title of the phone app. */
@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    Box(modifier) {
        Image(
            painterResource(R.drawable.wordmark_alarm),
            contentDescription = stringResource(R.string.app_name),
            colorFilter = ColorFilter.tint(Color.White)
        )
        Image(
            painterResource(R.drawable.wordmark_strong),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Turquoise)
        )
    }
}

/** The launcher icon (background and foreground of the adaptive icon) as a circle. */
@Composable
fun AppIcon(modifier: Modifier = Modifier) {
    Box(modifier.clip(CircleShape)) {
        Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, modifier = Modifier.fillMaxSize())
        // The foreground is drawn on 108 dp of which 72 dp are visible: scale up and let the circle cut
        Image(
            painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().scale(108f / 72f)
        )
    }
}
