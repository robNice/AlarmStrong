package de.robnice.alarmstrong.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.robnice.alarmstrong.BuildConfig
import de.robnice.alarmstrong.R

private const val KOFI_URL = "https://ko-fi.com/robnice"

/** Privacy policy, support link and version, below the buttons of the settings. */
@Composable
internal fun SettingsFooter() {
    val context = LocalContext.current
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    var showSupport by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = { showPrivacy = true }) {
            Text(stringResource(R.string.privacy_policy), style = MaterialTheme.typography.labelMedium)
        }
        Image(
            painterResource(R.drawable.ic_kofi),
            contentDescription = stringResource(R.string.support_dialog_title),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(role = Role.Button) { showSupport = true }
                .padding(horizontal = 8.dp, vertical = 14.dp)
                .height(20.dp)
        )
        Text(
            "v" + BuildConfig.VERSION_NAME.removeSuffix("-mobile"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp)
        )
    }

    if (showPrivacy) PrivacyDialog(onDismiss = { showPrivacy = false })
    if (showSupport) {
        SupportDialog(
            onOpenKofi = {
                showSupport = false
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(KOFI_URL))) }
            },
            onDismiss = { showSupport = false }
        )
    }
}

/** The privacy policy from res/raw (one file per language). */
@Composable
private fun PrivacyDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lines = remember(context) {
        context.resources.openRawResource(R.raw.privacy_policy).bufferedReader().use { it.readLines() }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(12.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    lines.filter { it.isNotBlank() }.forEach { MarkdownLine(it) }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}

/** Headings, list items and paragraphs, one per line: all the policy needs. */
@Composable
private fun MarkdownLine(line: String) {
    val body = MaterialTheme.typography.bodyMedium
    when {
        line.startsWith("# ") -> Text(line.removePrefix("# "), style = MaterialTheme.typography.headlineSmall)
        line.startsWith("## ") ->
            Text(line.removePrefix("## "), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        line.startsWith("- ") -> Row {
            Text("\u2022", style = body)
            Spacer(Modifier.width(8.dp))
            Text(line.removePrefix("- "), style = body)
        }
        else -> Text(line, style = body)
    }
}
