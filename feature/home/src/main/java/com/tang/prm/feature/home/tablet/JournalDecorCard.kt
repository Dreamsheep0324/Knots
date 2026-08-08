package com.tang.prm.feature.home.tablet

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tang.prm.ui.animation.core.rememberPausableInfiniteFloatLoop
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import kotlin.math.PI
import kotlin.math.sin

/**
 * 装饰卡片：极光波形动画。
 *
 * 三条不同速率的极光色带在画布内流动，营造柔和氛围。
 * 切后台时通过 [rememberPausableInfiniteFloatLoop] 暂停以避免耗电。
 */
@Composable
internal fun JournalDecorCard(
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val phase1 by rememberPausableInfiniteFloatLoop(
        targetValue = 1f,
        durationMillis = 8000, // Phase3-Custom: 极光带周期非标准档位
        easing = LinearEasing,
        repeatMode = RepeatMode.Restart,
        label = "auroraPhase1"
    )
    val phase2 by rememberPausableInfiniteFloatLoop(
        targetValue = 1f,
        durationMillis = 12000, // Phase3-Custom: 极光带周期非标准档位
        easing = LinearEasing,
        repeatMode = RepeatMode.Restart,
        label = "auroraPhase2"
    )
    val phase3 by rememberPausableInfiniteFloatLoop(
        targetValue = 1f,
        durationMillis = 6000, // Phase3-Custom: 极光带周期非标准档位
        easing = LinearEasing,
        repeatMode = RepeatMode.Restart,
        label = "auroraPhase3"
    )

    AppCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(shapes.lg),
            contentAlignment = Alignment.Center
        ) {
            // 底部微渐变
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                SignalSky.copy(alpha = 0.03f)
                            )
                        )
                    )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 三条极光色带
                val bands = listOf(
                    Triple(0.30f, SignalGreen, phase1),
                    Triple(0.45f, SignalSky, phase2),
                    Triple(0.58f, SignalPurple, phase3),
                )

                bands.forEach { (yRatio, color, phase) ->
                    val baseY = h * yRatio
                    val bandWidth = h * 0.22f
                    val path = Path()

                    // #14 修复：极光波形公式提取为局部函数 waveAt(x)，
                    // 消除上边/下边两处重复的 sin(...) 复合表达式
                    fun waveAt(x: Float): Float {
                        val nx = x / w
                        return sin(nx * PI.toFloat() * 1.5f + phase * 2f * PI.toFloat()) * h * 0.06f +
                            sin(nx * PI.toFloat() * 3f + phase * 4f * PI.toFloat()) * h * 0.02f
                    }

                    // 上边
                    path.moveTo(0f, baseY - bandWidth / 2)
                    var x = 0f
                    while (x <= w) {
                        path.lineTo(x, baseY - bandWidth / 2 + waveAt(x))
                        x += 3f
                    }
                    // 下边 (反向)
                    x = w
                    while (x >= 0f) {
                        path.lineTo(x, baseY + bandWidth / 2 + waveAt(x))
                        x -= 3f
                    }
                    path.close()

                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                color.copy(alpha = 0f),
                                color.copy(alpha = 0.05f),
                                color.copy(alpha = 0.05f),
                                color.copy(alpha = 0f)
                            ),
                            startY = baseY - bandWidth,
                            endY = baseY + bandWidth
                        )
                    )
                }
            }
        }
    }
}
