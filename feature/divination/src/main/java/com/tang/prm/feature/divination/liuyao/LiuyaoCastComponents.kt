package com.tang.prm.feature.divination.liuyao

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.feature.divination.components.HexagramDisplay
import com.tang.prm.feature.divination.components.YaoDisplayData
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

internal val YAO_LABELS = listOf("初", "二", "三", "四", "五", "上")

@Composable
internal fun ProgressRow(currentYaoIndex: Int) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0..5) {
            val isDone = i < currentYaoIndex
            val isCurrent = i == currentYaoIndex && currentYaoIndex > 0

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val progressOutlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = when {
                                isDone -> SignalGreen
                                isCurrent -> Color.Transparent
                                else -> progressOutlineColor
                            }
                        )
                    }
                    if (isCurrent) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = SignalGreen.copy(alpha = 0.2f)
                            )
                        }
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = Color.Transparent,
                                radius = size.minDimension / 2
                            )
                            drawCircle(
                                color = SignalGreen,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                    Text(
                        text = YAO_LABELS[i],
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeSubtitle,
                        fontWeight = if (isDone) typography.weightBold else typography.weightRegular,
                        color = when {
                            isDone -> Color.White
                            isCurrent -> SignalGreen
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun LastResultIndicator(yaoResults: List<Int>, lastCoinFlips: List<Int>) {
    if (yaoResults.isEmpty()) return
    val typography = LocalTypographyToken.current

    val lastValue = yaoResults.last()
    val symbol = when (lastValue) {
        6 -> "⚋"
        7 -> "⚊"
        8 -> "⚋"
        9 -> "⚊"
        else -> "⚊"
    }
    val label = when (lastValue) {
        6 -> "老阴 动爻"
        7 -> "少阳"
        8 -> "少阴"
        9 -> "老阳 动爻"
        else -> ""
    }
    val isChanging = lastValue == 6 || lastValue == 9

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (lastCoinFlips.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                lastCoinFlips.forEachIndexed { index, flip ->
                    val isHeads = flip == 3
                    Surface(
                        shape = CircleShape,
                        color = if (isHeads) SignalGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (isHeads) "正" else "反",
                            fontFamily = FontFamily.Monospace,
                            fontSize = Dimens.fontSizeMicro,
                            fontWeight = typography.weightBold,
                            color = if (isHeads) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (index < lastCoinFlips.size - 1) {
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = symbol,
                fontSize = Dimens.fontSizeTitle,
                color = if (isChanging) SignalGreen else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeSubtitle,
                color = if (isChanging) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 铜钱金属渐变调色板（Q-4：消除 6 个硬编码灰色魔法值） */
private object CoinPalette { // Phase3-Custom: 金属质感固定灰阶（光照模拟色，不随主题）
    val castingHighlight = Color(0xFF8A8A8A)
    val castingShadow = Color(0xFF5A5A5A)
    val tailsHighlight = Color(0xFF9A9A9A)
    val tailsShadow = Color(0xFF6A6A6A)
    val idleHighlight = Color(0xFF7A7A7A)
    val idleShadow = Color(0xFF4A4A4A)
}

@Composable
internal fun CoinArea(
    isCasting: Boolean,
    coinScaleY: Float,
    lastCoinFlips: List<Int>,
    glowAlpha: Float
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0..2) {
            val coinResult = lastCoinFlips.getOrNull(i)
            val isHeads = coinResult == 3

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .graphicsLayer {
                        scaleY = if (isCasting) coinScaleY else 1f
                        scaleX = if (isCasting) coinScaleY * 0.3f + 0.7f else 1f
                    }
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = when {
                                isCasting -> listOf(
                                    CoinPalette.castingHighlight.copy(alpha = 0.8f),
                                    CoinPalette.castingShadow.copy(alpha = 0.8f)
                                )
                                coinResult != null && isHeads -> listOf(
                                    SignalGreen.copy(alpha = 0.6f),
                                    SignalGreen.copy(alpha = 0.3f)
                                )
                                coinResult != null -> listOf(
                                    CoinPalette.tailsHighlight.copy(alpha = 0.7f),
                                    CoinPalette.tailsShadow.copy(alpha = 0.5f)
                                )
                                else -> listOf(
                                    CoinPalette.idleHighlight.copy(alpha = glowAlpha),
                                    CoinPalette.idleShadow.copy(alpha = glowAlpha * 0.7f)
                                )
                            },
                            center = Offset(size.width * 0.35f, size.height * 0.35f),
                            radius = size.minDimension
                        )
                    )
                }
                Text(
                    text = when {
                        isCasting -> "币"
                        coinResult != null -> if (isHeads) "正" else "反"
                        else -> "币"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp, // Phase3-Custom: 硬编码字号=typography.h4 档位值
                    fontWeight = typography.weightBold,
                    color = when {
                        isCasting -> Color.White.copy(alpha = 0.5f)
                        coinResult != null && isHeads -> Color.White
                        coinResult != null -> Color.White.copy(alpha = 0.9f)
                        else -> Color.White.copy(alpha = 0.7f)
                    }
                )
            }

            if (i < 2) {
                Spacer(modifier = Modifier.width(20.dp))
            }
        }
    }
}

@Composable
internal fun CastDisplaySection(
    yaoResults: List<Int>,
    lastCoinFlips: List<Int>,
    currentYaoIndex: Int,
    allDone: Boolean,
    coinScaleY: Float,
    glowAlpha: Float,
    isCasting: Boolean
) {
    val typography = LocalTypographyToken.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.height(84.dp),
            contentAlignment = Alignment.Center
        ) {
            if (yaoResults.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "诚心默念所问之事",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp, // Phase3-Custom: 硬编码字号=typography.h4 档位值
                        fontWeight = FontWeight.Light, // Phase3-Custom: Light 字重少数派
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "然后掷币起卦",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp, // Phase3-Custom: 硬编码字号=typography.h4 档位值
                        fontWeight = FontWeight.Light, // Phase3-Custom: Light 字重少数派
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val yaoDataList = yaoResults.mapIndexed { index, value ->
                    val isYang = value == 7 || value == 9
                    val isChanging = value == 6 || value == 9
                    YaoDisplayData(
                        position = index + 1,
                        isYang = isYang,
                        isChanging = isChanging,
                        leftLabel = YAO_LABELS[index],
                        rightInfo = ""
                    )
                }
                HexagramDisplay(yaoData = yaoDataList)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (allDone) "六爻已成" else if (currentYaoIndex > 0) "${YAO_LABELS[currentYaoIndex - 1]}爻" else "准备起卦",
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeTitle,
            fontWeight = typography.weightBold,
            color = if (allDone) SignalGreen else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (yaoResults.isNotEmpty()) {
            LastResultIndicator(
                yaoResults = yaoResults,
                lastCoinFlips = lastCoinFlips
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        CoinArea(
            isCasting = isCasting,
            coinScaleY = coinScaleY,
            lastCoinFlips = lastCoinFlips,
            glowAlpha = glowAlpha
        )
    }
}

@Composable
internal fun CastActionsSection(
    allDone: Boolean,
    isCasting: Boolean,
    yaoResults: List<Int>,
    onCast: () -> Unit,
    onReset: () -> Unit,
    onViewResult: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    if (!allDone) {
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { if (!isCasting) onCast() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = shapes.button,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.onSurface,
                contentColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.onSurface),
            enabled = !isCasting
        ) {
            Text(
                text = when {
                    isCasting -> "掷币中…"
                    yaoResults.isEmpty() -> "掷币起卦"
                    else -> "继续掷币"
                },
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeSubtitle,
                fontWeight = typography.weightMedium
            )
        }
    } else {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = shapes.button,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.onSurface)
            ) {
                Text(
                    text = "重新起卦",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightMedium
                )
            }

            OutlinedButton(
                onClick = onViewResult,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = shapes.button,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.onSurface)
            ) {
                Text(
                    text = "查看卦象 →",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightMedium
                )
            }
        }
    }
}
