package com.tang.prm.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import com.tang.prm.ui.theme.TapeGearColor
import com.tang.prm.ui.theme.TapeGearDarkColor
import com.tang.prm.ui.theme.TapeWindow
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import kotlin.math.cos
import kotlin.math.sin

/**
 * 磁带卷轴公共组件（Q-4 修复：合并列表页 `PlayerStyleReel` 与详情页 `DetailReel`）。
 *
 * 绘制层次：外圈 → 6 齿（旋转）→ 内圈磁带（旋转）→ 中心轴 → 中心点。
 *
 * @param color 卷轴主色（齿与内圈）
 * @param rotation 当前旋转角度（度）
 * @param size 卷轴直径
 */
@Composable
fun TapeReel(
    color: Color,
    rotation: Float,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val tapeGearColor = TapeGearColor
    val tapeGearDarkColor = TapeGearDarkColor
    val tapeWindow = TapeWindow
    // DrawScope 内无法读取 CompositionLocal，这里在 Composable 侧读取后捕获进 lambda
    val alphaHalf = LocalMotionToken.current.alphaHalf
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val s = this.size
                val cx = s.width / 2
                val cy = s.height / 2
                val r = s.width / 2 - 1

                // 外圈
                drawCircle(
                    color = tapeGearColor.copy(alpha = 0.4f),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5f)
                )

                // 磁带卷（旋转）
                rotate(rotation, pivot = Offset(cx, cy)) {
                    for (i in 0 until 6) {
                        val angle = (i * 60f) * (Math.PI / 180f)
                        val innerR = r * 0.3f
                        val outerR = r * 0.85f
                        val sx = cx + cos(angle).toFloat() * innerR
                        val sy = cy + sin(angle).toFloat() * innerR
                        val ex = cx + cos(angle).toFloat() * outerR
                        val ey = cy + sin(angle).toFloat() * outerR
                        drawLine(
                            color = color.copy(alpha = alphaHalf),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = 2.5f
                        )
                    }

                    // 内圈磁带
                    drawCircle(
                        color = color.copy(alpha = 0.2f),
                        radius = r * 0.55f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 5f)
                    )
                }

                // 中心轴
                drawCircle(
                    color = tapeGearDarkColor,
                    radius = r * 0.18f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = tapeWindow,
                    radius = r * 0.08f,
                    center = Offset(cx, cy)
                )
            }
    )
}
