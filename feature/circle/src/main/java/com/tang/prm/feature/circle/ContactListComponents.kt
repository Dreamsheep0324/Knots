package com.tang.prm.feature.circle

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.animation.core.rememberPausableInfiniteValue
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

internal val TerminalTextDim: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
internal val TerminalTextMuted: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val TerminalGrid: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline

@Composable
internal fun TerminalGridBackground() {
    val gridColor = TerminalGrid.copy(alpha = 0.3f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val gridSize = 40.dp.toPx()
        val width = size.width
        val height = size.height

        for (x in 0..(width / gridSize).toInt()) {
            drawLine(
                color = gridColor,
                start = Offset(x * gridSize, 0f),
                end = Offset(x * gridSize, height),
                strokeWidth = 0.5f
            )
        }
        for (y in 0..(height / gridSize).toInt()) {
            drawLine(
                color = gridColor,
                start = Offset(0f, y * gridSize),
                end = Offset(width, y * gridSize),
                strokeWidth = 0.5f
            )
        }
    }
}

@Composable
internal fun TerminalSearchBar(query: String, onQueryChange: (String) -> Unit) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            ">",
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeBody,
            color = SignalPurple,
            fontWeight = typography.weightBold
        )
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    AppStrings.Circle.Search.PLACEHOLDER,
                    fontFamily = FontFamily.Monospace,
                    color = TerminalTextMuted,
                    fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurface
            ),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedBorderColor = SignalPurple
            )
        )
    }
}

@Composable
internal fun TerminalDivider(color: Color = Color.Unspecified) {
    val dividerColor = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(dividerColor.copy(alpha = 0.3f))
    )
}

@Composable
internal fun TerminalLoading() {
    val motion = LocalMotionToken.current
    val dotCount by rememberPausableInfiniteValue(
        initialValue = 1, targetValue = 4,
        typeConverter = androidx.compose.animation.core.TwoWayConverter({ androidx.compose.animation.core.AnimationVector1D(it.toFloat()) }, { it.value.toInt() }),
        animationSpec = infiniteRepeatable(tween(motion.cycleFast), RepeatMode.Restart),
        label = "dots"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "> ${AppStrings.Circle.Common.LOADING}${".".repeat(dotCount)}",
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeBody,
            color = TerminalTextDim
        )
    }
}
