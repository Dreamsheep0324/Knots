package com.tang.prm.feature.circle

import com.tang.prm.domain.constant.CircleConstants
import com.tang.prm.domain.model.AppStrings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/** 2π，统一替代硬编码 3.14159f，跨文件复用 */
internal const val TAU = 2f * PI.toFloat()

/** 波形计算函数类型 */
private typealias WaveformFunction = (t: Float, phase: Float) -> Float

/** 波形策略表，替代 13 分支 when */
private val WAVEFORMS: Map<String, WaveformFunction> = mapOf(
    "sine" to { _, p -> sin(p) },
    "cosine" to { _, p -> cos(p) },
    "square" to { _, p -> if (sin(p) >= 0f) 0.9f else -0.9f },
    "sawtooth" to { t, p ->
        val x = ((t + p / TAU) % 1f + 1f) % 1f
        2f * x - 1f
    },
    "triangle" to { t, p ->
        val x = ((t + p / TAU) % 1f + 1f) % 1f
        4f * abs(x - 0.5f) - 1f
    },
    "pulse" to { t, p ->
        val x = ((t * 3f + p / TAU) % 1f + 1f) % 1f
        if (x < 0.08f) 1f else 0f
    },
    "noise" to { _, p -> sin(p * 7.3f) * 0.4f + sin(p * 13.7f) * 0.35f + sin(p * 23.1f) * 0.25f },
    "heartbeat" to { t, p ->
        val x = ((t * 1.5f + p / TAU) % 1f + 1f) % 1f
        when {
            x < 0.06f -> sin(x / 0.06f * PI.toFloat()) * 0.25f
            x < 0.12f -> -sin((x - 0.06f) / 0.06f * PI.toFloat()) * 0.15f
            x < 0.28f -> sin((x - 0.12f) / 0.16f * PI.toFloat()) * 1f
            x < 0.38f -> -sin((x - 0.28f) / 0.1f * PI.toFloat()) * 0.6f
            x < 0.48f -> sin((x - 0.38f) / 0.1f * PI.toFloat()) * 0.3f
            else -> 0f
        }
    },
    "exponential" to { t, p ->
        val x = ((t * 2f + p / TAU) % 1f + 1f) % 1f
        2f * exp(-x * 4f) - 1f
    },
    "damped" to { t, p ->
        sin(p * 2f) * exp(-((t * 2f + p / TAU) % 1f + 1f) % 1f * 3.5f)
    },
    "step" to { t, p ->
        val x = ((t * 3f + p / TAU) % 1f + 1f) % 1f
        when {
            x < 0.25f -> -0.75f
            x < 0.5f -> 0f
            x < 0.75f -> 0.5f
            else -> 1f
        }
    },
    "compound" to { _, p -> sin(p) * 0.4f + sin(p * 2.5f) * 0.3f + cos(p * 0.5f) * 0.3f }
)

/** 次要波形映射表，替代 13 分支 when */
private val SECONDARY_WAVEFORMS: Map<String, String> = mapOf(
    "sine" to "cosine",
    "cosine" to "sine",
    "square" to "triangle",
    "sawtooth" to "triangle",
    "triangle" to "sawtooth",
    "pulse" to "step",
    "noise" to "damped",
    "heartbeat" to "pulse",
    "exponential" to "damped",
    "damped" to "exponential",
    "step" to "square",
    "compound" to "noise"
)

@Composable
internal fun TerminalWaveformMonitor(
    color: Color,
    wavePhase: State<Float>,
    waveformType: String = "sine"
) {
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val waveformLabel = CircleConstants.WaveformTypes.find { it.first == waveformType }?.second
        ?: AppStrings.Circle.Waveform.DEFAULT_LABEL

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
            .border(borders.thin, color.copy(alpha = 0.3f), RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2

            for (i in 0..4) {
                val y = (height / 4) * i
                drawLine(
                    color = color.copy(alpha = 0.06f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 0.5f
                )
            }
            for (i in 0..10) {
                val x = (width / 10) * i
                drawLine(
                    color = color.copy(alpha = 0.06f),
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 0.5f
                )
            }

            drawLine(
                color = color.copy(alpha = 0.2f),
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 0.8f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f), 0f)
            )

            val path1 = Path()
            for (x in 0..width.toInt()) {
                val t = x / width
                val y = centerY + computeWaveform(waveformType, t * 3f, wavePhase.value) * (height * 0.32f)
                if (x == 0) path1.moveTo(x.toFloat(), y)
                else path1.lineTo(x.toFloat(), y)
            }
            drawPath(
                path = path1,
                color = color.copy(alpha = motion.alphaSubtle),
                style = Stroke(width = 8f)
            )
            drawPath(
                path = path1,
                color = color.copy(alpha = 0.85f),
                style = Stroke(width = 2f)
            )

            val secondaryType = SECONDARY_WAVEFORMS[waveformType] ?: "cosine"
            val path2 = Path()
            for (x in 0..width.toInt()) {
                val t = x / width
                val y = centerY + computeWaveform(secondaryType, t * 5f, wavePhase.value * 1.5f) * (height * 0.14f)
                if (x == 0) path2.moveTo(x.toFloat(), y)
                else path2.lineTo(x.toFloat(), y)
            }
            drawPath(
                path = path2,
                color = color.copy(alpha = 0.3f),
                style = Stroke(width = 1f)
            )

            val path3 = Path()
            for (x in 0..width.toInt()) {
                val t = x / width
                val y = centerY + computeWaveform("noise", t * 12f, wavePhase.value * 2f) * (height * 0.04f)
                if (x == 0) path3.moveTo(x.toFloat(), y)
                else path3.lineTo(x.toFloat(), y)
            }
            drawPath(
                path = path3,
                color = color.copy(alpha = 0.18f),
                style = Stroke(width = 0.8f)
            )

            val scanX = ((wavePhase.value / TAU) % 1f) * width
            drawLine(
                color = color.copy(alpha = 0.25f),
                start = Offset(scanX, 0f),
                end = Offset(scanX, height),
                strokeWidth = 1f
            )

            val peakX = width * 0.25f
            val peakY = centerY + computeWaveform(waveformType, 0.25f * 3f, wavePhase.value) * (height * 0.32f)
            drawCircle(
                color = color.copy(alpha = 0.15f),
                radius = 6f,
                center = Offset(peakX, peakY)
            )
            drawCircle(
                color = color.copy(alpha = 0.7f),
                radius = 2.5f,
                center = Offset(peakX, peakY)
            )
        }

        Text(
            waveformLabel,
            fontFamily = FontFamily.Monospace,
            fontSize = 7.sp, // Phase3-Custom: 7sp 非标准字号档位
            color = color.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
internal fun TerminalSystemParam(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
            .border(borders.thin, color.copy(alpha = 0.2f), RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
            color = TerminalTextMuted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeSubtitle,
            color = color,
            fontWeight = typography.weightBold
        )
    }
}

internal fun computeWaveform(type: String, t: Float, phase: Float): Float {
    val p = t * TAU + phase
    return WAVEFORMS[type]?.invoke(t, p) ?: sin(p)
}
