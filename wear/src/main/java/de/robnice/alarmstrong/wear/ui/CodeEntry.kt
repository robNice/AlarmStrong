package de.robnice.alarmstrong.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import de.robnice.alarmstrong.core.alarmo.CodeFormat
import de.robnice.alarmstrong.wear.R

/** Keypad, or a text field if the code is not made of digits. */
@Composable
fun CodeEntry(request: CodeRequest, onSubmit: (String) -> Unit) {
    // Not saveable on purpose: the code is never stored
    var code by remember(request) { mutableStateOf("") }
    val title = stringResource(request.command.mode?.let(::modeLabel) ?: R.string.action_disarm)
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // While armed the format can be missing although switching the mode needs a code: digits are the usual case
        if (request.panel.codeFormat == CodeFormat.TEXT) {
            TextCode(title, code, { code = it }) { if (code.isNotEmpty()) onSubmit(code) }
        } else {
            // 1 2 3 from left to right in right-to-left languages too
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Keypad(title, code, { code = it }) { if (code.isNotEmpty()) onSubmit(code) }
            }
        }
    }
}

/** Fills the round screen: the rows are narrower at the top and at the bottom. */
@Composable
private fun Keypad(title: String, code: String, onChange: (String) -> Unit, onSubmit: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val unit = maxHeight / 100
        val key = unit * 19f
        val wide = unit * 25f
        val small = unit * 17f
        Column(
            Modifier.fillMaxSize().padding(top = unit * 5),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.height(unit * 12).fillMaxWidth(0.52f), contentAlignment = Alignment.Center) {
                Text(
                    if (code.isEmpty()) title else "\u2022".repeat(code.length),
                    maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                    style = if (code.isEmpty()) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleLarge
                )
            }
            listOf("123", "456", "789").forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(unit)) {
                    row.forEach { digit -> DigitKey(digit, wide, key) { onChange(code + digit) } }
                }
                Spacer(Modifier.height(unit))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(unit)) {
                Key(small, small, stringResource(R.string.key_delete), Color.Transparent, { onChange(code.dropLast(1)) }) {
                    Icon(
                        Icons.AutoMirrored.Filled.Backspace, stringResource(R.string.key_delete),
                        Modifier.size(small * 0.5f)
                    )
                }
                DigitKey('0', small, small) { onChange(code + '0') }
                Key(small, small, stringResource(R.string.key_ok), StateColors.Disarmed, onSubmit) {
                    Icon(Icons.Filled.Check, stringResource(R.string.key_ok), Modifier.size(small * 0.55f), tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DigitKey(digit: Char, width: Dp, height: Dp, onClick: () -> Unit) {
    Key(width, height, null, MaterialTheme.colorScheme.surfaceContainer, onClick) {
        // Fixed to the key, not to the font size: the keys cannot grow on the small screen
        Text(digit.toString(), fontSize = (height.value * 0.52f).sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Key(width: Dp, height: Dp, label: String?, color: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    val haptics = LocalHapticFeedback.current
    Box(
        Modifier
            .size(width, height)
            .clip(RoundedCornerShape(50))
            .background(color)
            .clickable(role = Role.Button, onClickLabel = label) {
                haptics.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun TextCode(title: String, code: String, onChange: (String) -> Unit, onSubmit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value = code,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(Color.White),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp))
                .padding(12.dp)
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onSubmit, enabled = code.isNotEmpty()) { Text(stringResource(R.string.key_ok)) }
    }
}
