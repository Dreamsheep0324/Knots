@file:Suppress("MatchingDeclarationName")

package com.tang.prm.feature.divination.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

data class YaoDisplayData(
    val position: Int,
    val isYang: Boolean,
    val isChanging: Boolean,
    val leftLabel: String,
    val rightInfo: String
)

/**
 * 绘制单根爻线（阳爻为整线，阴爻为两段，动爻用虚线）。
 * 由 [HexagramDisplay] 与 [ResultHexagramDisplay] 共用，避免绘制算法漂移。
 */
private fun DrawScope.drawYaoLine(
    y: Float,
    startX: Float,
    endX: Float,
    strokePx: Float,
    isYang: Boolean,
    isChanging: Boolean,
    onSurfaceColor: Color,
    onSurfaceVariantColor: Color,
    dashEffect: PathEffect
) {
    val lineColor = if (isChanging) onSurfaceVariantColor else onSurfaceColor
    val pathEffect = if (isChanging) dashEffect else null
    val lineWidth = endX - startX

    if (isYang) {
        drawLine(
            color = lineColor,
            start = Offset(startX, y),
            end = Offset(endX, y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
            pathEffect = pathEffect
        )
    } else {
        val segmentWidth = lineWidth * 0.4f
        val gapWidth = lineWidth * 0.2f
        val leftEnd = startX + segmentWidth
        val rightStart = leftEnd + gapWidth

        drawLine(
            color = lineColor,
            start = Offset(startX, y),
            end = Offset(leftEnd, y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
            pathEffect = pathEffect
        )
        drawLine(
            color = lineColor,
            start = Offset(rightStart, y),
            end = Offset(endX, y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
            pathEffect = pathEffect
        )
    }
}

@Composable
fun HexagramDisplay(
    yaoData: List<YaoDisplayData>,
    modifier: Modifier = Modifier
) {
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    val strokeWidth = 4.dp
    val lineCanvasWidth = 140.dp
    val leftLabelWidth = 16.dp
    val lineSpacing = 12.dp
    val verticalPadding = 4.dp
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f), 0f)
    val labelStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
        color = onSurfaceVariantColor
    )
    val rightInfoStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
        color = onSurfaceVariantColor
    )

    val reversed = yaoData.sortedByDescending { it.position }

    Canvas(
        modifier = modifier
            .width(leftLabelWidth + lineCanvasWidth)
            .height(verticalPadding * 2 + strokeWidth * 6 + lineSpacing * 5)
    ) {
        val strokePx = strokeWidth.toPx()
        val spacingPx = lineSpacing.toPx()
        val leftLabelPx = leftLabelWidth.toPx()
        val canvasLineW = lineCanvasWidth.toPx()
        val verticalPaddingPx = verticalPadding.toPx()

        reversed.forEachIndexed { index, yao ->
            val y = verticalPaddingPx + index * (strokePx + spacingPx) + strokePx / 2
            val startX = leftLabelPx
            val endX = leftLabelPx + canvasLineW

            drawYaoLine(
                y = y,
                startX = startX,
                endX = endX,
                strokePx = strokePx,
                isYang = yao.isYang,
                isChanging = yao.isChanging,
                onSurfaceColor = onSurfaceColor,
                onSurfaceVariantColor = onSurfaceVariantColor,
                dashEffect = dashEffect
            )

            drawText(
                textMeasurer = textMeasurer,
                text = yao.leftLabel,
                topLeft = Offset(0f, y - strokePx / 2),
                style = labelStyle
            )

            if (yao.rightInfo.isNotEmpty()) {
                val rightX = endX + 4.dp.toPx()
                val availableWidth = (size.width - rightX).toInt().coerceAtLeast(0)
                drawText(
                    textMeasurer = textMeasurer,
                    text = yao.rightInfo,
                    topLeft = Offset(rightX, y - strokePx / 2),
                    style = rightInfoStyle,
                    size = androidx.compose.ui.geometry.Size(availableWidth.toFloat(), strokePx * 2)
                )
            }
        }
    }
}

@Composable
fun ResultHexagramDisplay(
    yaoData: List<YaoDisplayData>,
    changingNote: String,
    modifier: Modifier = Modifier
) {
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    val strokeWidth = 5.dp
    val lineCanvasWidth = 160.dp
    val lineSpacing = 12.dp
    val verticalPadding = 10.dp
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f), 0f)
    val labelStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
        color = onSurfaceVariantColor
    )
    val rightInfoStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
        color = onSurfaceVariantColor
    )

    val reversed = yaoData.sortedByDescending { it.position }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(verticalPadding * 2 + strokeWidth * 6 + lineSpacing * 5)
        ) {
            val strokePx = strokeWidth.toPx()
            val spacingPx = lineSpacing.toPx()
            val canvasLineW = lineCanvasWidth.toPx()
            val verticalPaddingPx = verticalPadding.toPx()

            val lineStartX = (size.width - canvasLineW) / 2
            val lineEndX = lineStartX + canvasLineW

            reversed.forEachIndexed { index, yao ->
                val y = verticalPaddingPx + index * (strokePx + spacingPx) + strokePx / 2

                drawYaoLine(
                    y = y,
                    startX = lineStartX,
                    endX = lineEndX,
                    strokePx = strokePx,
                    isYang = yao.isYang,
                    isChanging = yao.isChanging,
                    onSurfaceColor = onSurfaceColor,
                    onSurfaceVariantColor = onSurfaceVariantColor,
                    dashEffect = dashEffect
                )

                val labelLayout = textMeasurer.measure(yao.leftLabel, labelStyle)
                drawText(
                    textLayoutResult = labelLayout,
                    topLeft = Offset(
                        lineStartX - labelLayout.size.width - 4.dp.toPx(),
                        y - labelLayout.size.height / 2
                    )
                )

                if (yao.rightInfo.isNotEmpty()) {
                    val rightX = lineEndX + 4.dp.toPx()
                    val availableWidth = (size.width - rightX).coerceAtLeast(0f)
                    val rightLayout = textMeasurer.measure(
                        yao.rightInfo, rightInfoStyle,
                        constraints = Constraints(maxWidth = availableWidth.toInt())
                    )
                    drawText(
                        textLayoutResult = rightLayout,
                        topLeft = Offset(rightX, y - rightLayout.size.height / 2)
                    )
                }
            }
        }

        if (changingNote.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = changingNote,
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption,
                color = onSurfaceVariantColor
            )
        }
    }
}

@Composable
fun ShallowDeepTabSwitcher(
    showDeep: Boolean,
    onTabChange: (Boolean) -> Unit,
    accentColor: Color
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.sm,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = BorderStroke(borders.hairline, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp)) // Phase3-Custom: 6dp 非标准圆角档位
                    .clickable { onTabChange(false) },
                color = if (!showDeep) accentColor.copy(alpha = 0.15f) else Color.Transparent
            ) {
                Text(
                    text = "浅解",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightBold,
                    color = if (!showDeep) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp)) // Phase3-Custom: 6dp 非标准圆角档位
                    .clickable { onTabChange(true) },
                color = if (showDeep) accentColor.copy(alpha = 0.15f) else Color.Transparent
            ) {
                Text(
                    text = "AI深解",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightBold,
                    color = if (showDeep) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}
