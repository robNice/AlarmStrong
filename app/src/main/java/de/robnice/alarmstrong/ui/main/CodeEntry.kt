package de.robnice.alarmstrong.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.CodeFormat

/**
 * Asks for the Alarmo code: a keypad for numeric codes, a password field for text codes.
 * The code only lives in this sheet and in the command that is sent; it is never stored.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeEntrySheet(request: CodeRequest, onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var code by remember(request) { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(actionTitle(request.action), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.code_prompt, request.panelName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (request.format == CodeFormat.TEXT) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text(stringResource(R.string.code_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (code.isNotEmpty()) onSubmit(code) }),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                CodeDots(code.length)
                // 1 2 3 from left to right in right-to-left languages too
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Keypad(
                        onDigit = { if (code.length < MAX_CODE_LENGTH) code += it },
                        onBackspace = { code = code.dropLast(1) },
                        onClear = { code = "" }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(onClick = { onSubmit(code) }, enabled = code.isNotEmpty()) {
                    Text(stringResource(R.string.code_confirm))
                }
            }
        }
    }
}

@Composable
private fun CodeDots(length: Int) {
    val description = stringResource(R.string.code_digits_entered, length)
    Row(
        modifier = Modifier
            .height(24.dp)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (length == 0) {
            Text(stringResource(R.string.code_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        repeat(length) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp)) {}
        }
    }
}

@Composable
private fun Keypad(onDigit: (String) -> Unit, onBackspace: () -> Unit, onClear: () -> Unit) {
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
    Column(
        modifier = Modifier.widthIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { digit -> KeypadKey(Modifier.weight(1f), onClick = { onDigit(digit) }) { Digit(digit) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KeypadKey(Modifier.weight(1f), onClick = onClear, tonal = false) {
                Text(stringResource(R.string.code_clear), style = MaterialTheme.typography.titleMedium)
            }
            KeypadKey(Modifier.weight(1f), onClick = { onDigit("0") }) { Digit("0") }
            KeypadKey(Modifier.weight(1f), onClick = onBackspace, tonal = false) {
                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = stringResource(R.string.code_backspace))
            }
        }
    }
}

@Composable
private fun Digit(digit: String) = Text(digit, fontSize = 28.sp)

@Composable
private fun KeypadKey(
    modifier: Modifier,
    onClick: () -> Unit,
    tonal: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(modifier.aspectRatio(1.6f)) {
        if (tonal) {
            FilledTonalButton(onClick = onClick, modifier = Modifier.fillMaxWidth().aspectRatio(1.6f)) { content() }
        } else {
            TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().aspectRatio(1.6f)) { content() }
        }
    }
}

@Composable
fun actionTitle(action: PanelAction): String = when (action) {
    is PanelAction.Disarm -> stringResource(R.string.action_disarm)
    is PanelAction.Arm -> stringResource(R.string.action_arm_mode, stringResource(modeLabel(action.mode)))
}

private const val MAX_CODE_LENGTH = 12
