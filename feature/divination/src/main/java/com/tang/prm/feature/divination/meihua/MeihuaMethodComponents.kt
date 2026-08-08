package com.tang.prm.feature.divination.meihua

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun NumberInputDialog(
    currentValueA: String,
    currentValueB: String,
    onValueChangeA: (String) -> Unit,
    onValueChangeB: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "输入数字",
                fontFamily = FontFamily.Monospace,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = currentValueA,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.all { it.isDigit() }) {
                            onValueChangeA(input)
                        }
                    },
                    placeholder = {
                        Text(
                            text = "A数（上卦），需大于0",
                            fontFamily = FontFamily.Monospace,
                            fontSize = Dimens.fontSizeBody
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = shapes.sm,
                    singleLine = true,
                    isError = currentValueA.isNotEmpty() && currentValueA.toIntOrNull()?.let { it <= 0 } != false,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeTitle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentValueB,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.all { it.isDigit() }) {
                            onValueChangeB(input)
                        }
                    },
                    placeholder = {
                        Text(
                            text = "B数（下卦），需大于0",
                            fontFamily = FontFamily.Monospace,
                            fontSize = Dimens.fontSizeBody
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = shapes.sm,
                    singleLine = true,
                    isError = currentValueB.isNotEmpty() && currentValueB.toIntOrNull()?.let { it <= 0 } != false,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeTitle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = currentValueA.isNotEmpty() && currentValueB.isNotEmpty()
                        && currentValueA.toIntOrNull()?.let { it > 0 } == true
                        && currentValueB.toIntOrNull()?.let { it > 0 } == true
            ) {
                Text(
                    text = "确定",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = typography.weightMedium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "取消",
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    )
}
