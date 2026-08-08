package com.tang.prm.feature.gifts

import com.tang.prm.ui.animation.primitives.rememberContinuousRotation
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.GiftType
import com.tang.prm.domain.usecase.GiftRecord
import com.tang.prm.ui.components.TapeReel
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

import com.tang.prm.ui.theme.toStyle
import java.util.Locale

// ═══════════════════════════════════════════════════════════════
//  CASSETTE TAPE CARD — 磁带卡片（参考播放器卷轴设计）
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun CassetteTapeCard(
    gift: GiftRecord,
    index: Int,
    onClick: () -> Unit
) {
    val giftTypeData = gift.giftType
    val dateFormat: (Long) -> String = { DateUtils.formatYearMonthDayDot(it) }
    val tapeId = String.format(Locale.US, "NO.%03d", index)
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current

    val reelRotation by rememberContinuousRotation(cycleDuration = 10000)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.card,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(borders.thin, CardBorder),
            shadowElevation = elevations.card
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                TapeLabelInfo(
                    gift = gift,
                    giftTypeData = giftTypeData,
                    tapeId = tapeId,
                    dateFormat = dateFormat
                )

                TapeWindowWithPlayerReel(
                    gift = gift,
                    giftTypeData = giftTypeData,
                    reelRotation = reelRotation
                )
            }
        }
    }
}

// ── 磁带标签信息区 ──
@Composable
private fun TapeLabelInfo(
    gift: GiftRecord,
    giftTypeData: GiftType,
    tapeId: String,
    dateFormat: (Long) -> String
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(shapes.xs)
                        .background(if (gift.isSent) SignalAmber.copy(alpha = motion.alphaSubtle) else SignalGreen.copy(alpha = motion.alphaSubtle))
                        .border(borders.hairline, if (gift.isSent) SignalAmber.copy(alpha = 0.4f) else SignalGreen.copy(alpha = 0.4f), shapes.xs)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (gift.isSent) AppStrings.Gift.Common.SIDE_A_SENT else AppStrings.Gift.Common.SIDE_B_RECEIVED,
                        fontSize = Dimens.fontSizeMicro,
                        fontWeight = typography.weightBold,
                        color = if (gift.isSent) SignalAmber else SignalGreen
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    giftTypeData.displayName,
                    fontSize = Dimens.fontSizeCaption,
                    color = giftTypeData.toStyle().color,
                    fontWeight = typography.weightMedium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = gift.giftName,
                fontSize = 17.sp, // Phase3-Custom: 17sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = gift.contactName,
                    fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                    color = OnSurface
                )
                Text(
                    text = " · ",
                    fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                    color = TextGray
                )
                Text(
                    text = dateFormat(gift.date),
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeCaption,
                    color = TextGray
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                tapeId,
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeMicro,
                color = TextGray.copy(alpha = motion.alphaHalf)
            )
            Spacer(modifier = Modifier.height(4.dp))
            gift.occasion?.let { occ ->
                Box(
                    modifier = Modifier
                        .clip(shapes.xs)
                        .background(SignalAmber.copy(alpha = motion.alphaFaint))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        occ,
                        fontSize = Dimens.fontSizeMicro,
                        color = SignalAmber
                    )
                }
            }
        }
    }
}

// ── 磁带窗口（播放器风格卷轴）──
@Composable
private fun TapeWindowWithPlayerReel(
    gift: GiftRecord,
    giftTypeData: GiftType,
    reelRotation: Float
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(shapes.sm)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.medium, TapeWindow, shapes.sm)
            .padding(vertical = 14.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TapeReel(
                color = giftTypeData.toStyle().color,
                rotation = reelRotation,
                size = 44.dp
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(50.dp).height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    giftTypeData.toStyle().color.copy(alpha = 0.3f),
                                    giftTypeData.toStyle().color.copy(alpha = motion.alphaVisible),
                                    giftTypeData.toStyle().color.copy(alpha = 0.3f)
                                )
                            )
                        )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(20.dp)
                        .clip(shapes.xs)
                        .background(TapeWindow)
                        .border(borders.thin, TapeGearColor, shapes.xs),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (gift.isSent) "REC" else "PLAY",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp, fontWeight = typography.weightBold, // Phase3-Custom: 8sp 非标准字号档位
                        color = if (gift.isSent) SignalCoral else SignalGreen
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(50.dp).height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    giftTypeData.toStyle().color.copy(alpha = 0.3f),
                                    giftTypeData.toStyle().color.copy(alpha = motion.alphaVisible),
                                    giftTypeData.toStyle().color.copy(alpha = 0.3f)
                                )
                            )
                        )
                )
            }

            TapeReel(
                color = giftTypeData.toStyle().color,
                rotation = reelRotation + 180f,
                size = 44.dp
            )
        }
    }
}

// ── 播放器风格卷轴：已迁移至 core/ui/components/TapeReel.kt（Q-4 修复）──
