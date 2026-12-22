package de.robnice.alarmstrong.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.data.ConfigTransfer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Export and import of the configuration (as in HomeShopList): exporting asks for a password and then
 * for the target, importing asks for the file and then for its password. [onImported] runs once the
 * form holds the imported values.
 */
@Composable
internal fun TransferCard(viewModel: SettingsViewModel, transfer: Transfer, canExport: Boolean, onImported: () -> Unit) {
    val context = LocalContext.current
    val working = transfer == Transfer.Working
    var askExportPassword by remember { mutableStateOf(false) }
    // The password waits here while the user picks the target file
    var exportPassword by remember { mutableStateOf<CharArray?>(null) }
    var importUri by remember { mutableStateOf<Uri?>(null) }

    val createDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(ConfigTransfer.MIME_TYPE)
    ) { uri ->
        val password = exportPassword
        exportPassword = null
        if (uri != null && password != null) viewModel.exportConfig(context.contentResolver, uri, password)
        else password?.fill('\u0000')
    }
    val openDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { importUri = it }

    SettingsCard(stringResource(R.string.share_title), Icons.Filled.Share) {
        SettingsCardText(stringResource(R.string.share_export_text))
        Spacer(Modifier.height(8.dp))
        SettingsCardText(stringResource(R.string.share_import_text))
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Narrower than the default, so that both labels fit next to each other
            val padding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            Button(
                onClick = {
                    viewModel.clearTransfer()
                    askExportPassword = true
                },
                enabled = canExport && !working,
                contentPadding = padding,
                modifier = Modifier.weight(1f)
            ) { ButtonIconLabel(Icons.Filled.Upload, stringResource(R.string.share_export_button)) }
            OutlinedButton(
                onClick = {
                    viewModel.clearTransfer()
                    openDocument.launch(arrayOf(ConfigTransfer.MIME_TYPE, "application/*", "*/*"))
                },
                enabled = !working,
                contentPadding = padding,
                modifier = Modifier.weight(1f)
            ) { ButtonIconLabel(Icons.Filled.Download, stringResource(R.string.share_import_confirm)) }
        }
        val status = when {
            transfer == Transfer.Exported -> R.string.share_exported
            transfer == Transfer.Imported -> R.string.share_imported
            !canExport -> R.string.share_export_needs_connection
            else -> null
        }
        if (status != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(status),
                style = MaterialTheme.typography.bodyMedium,
                color = if (canExport) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (askExportPassword) {
        PasswordDialog(
            title = stringResource(R.string.share_export_password_title),
            confirmLabel = stringResource(R.string.share_next),
            newPassword = true,
            onConfirm = { password ->
                askExportPassword = false
                exportPassword = password
                val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.ROOT).format(Date())
                createDocument.launch("Alarmstrong_$stamp.json")
            },
            onDismiss = { askExportPassword = false }
        )
    }
    importUri?.let { uri ->
        PasswordDialog(
            title = stringResource(R.string.share_import_password_title),
            confirmLabel = stringResource(R.string.share_import_confirm),
            newPassword = false,
            onConfirm = { password ->
                importUri = null
                viewModel.importConfig(context.contentResolver, uri, password, onImported)
            },
            onDismiss = { importUri = null }
        )
    }
    if (working) {
        // Cannot be dismissed on purpose: leaving the settings would cancel the export or import
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Card(shape = MaterialTheme.shapes.large) {
                Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(stringResource(R.string.share_working), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
    val error = when (transfer) {
        Transfer.WrongPassword -> stringResource(R.string.share_wrong_password)
        Transfer.InvalidFile -> stringResource(R.string.share_invalid_file)
        is Transfer.Failed -> stringResource(R.string.share_failed, transfer.reason)
        else -> null
    }
    if (error != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearTransfer,
            title = { Text(stringResource(R.string.share_title)) },
            text = { Text(error) },
            confirmButton = { TextButton(onClick = viewModel::clearTransfer) { Text(stringResource(R.string.action_close)) } }
        )
    }
}

/** Asks for a password; a [newPassword] needs a minimum length and has to be repeated. */
@Composable
private fun PasswordDialog(
    title: String,
    confirmLabel: String,
    newPassword: Boolean,
    onConfirm: (CharArray) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    val mismatch = repeat.isNotEmpty() && repeat != password
    val valid = if (newPassword) password.length >= ConfigTransfer.MIN_PASSWORD_LENGTH && repeat == password
    else password.isNotEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = stringResource(R.string.share_password),
                    supporting = if (newPassword) {
                        stringResource(R.string.share_password_hint, ConfigTransfer.MIN_PASSWORD_LENGTH)
                    } else null
                )
                if (newPassword) {
                    PasswordField(
                        value = repeat,
                        onValueChange = { repeat = it },
                        label = stringResource(R.string.share_password_repeat),
                        supporting = if (mismatch) stringResource(R.string.share_password_mismatch) else null,
                        isError = mismatch
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password.toCharArray()) }, enabled = valid) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    supporting: String? = null,
    isError: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        supportingText = supporting?.let { { Text(it) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(if (visible) R.string.password_hide else R.string.password_show)
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
