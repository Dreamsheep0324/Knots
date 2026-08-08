package com.tang.prm.feature.circle.card

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.animation.core.rememberPausableInfiniteFloatLoop
import com.tang.prm.ui.animation.primitives.rememberScanLineOffset
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.components.ContactRelationshipBadge
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.LocalIntimacyColors
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.feature.circle.TerminalCardHeader
import com.tang.prm.feature.circle.TerminalCornerBrackets
import com.tang.prm.feature.circle.TerminalScanLineOverlay
import com.tang.prm.feature.circle.TerminalSystemParam
import com.tang.prm.feature.circle.TerminalTextDim
import com.tang.prm.feature.circle.TerminalTextMuted
import com.tang.prm.feature.circle.TAU
import com.tang.prm.feature.circle.TerminalWaveformMonitor
import java.util.concurrent.TimeUnit

@Composable
internal fun TerminalCardFrontV2(
    contact: Contact,
    rarity: IntimacyTier,
    waveformType: String = "sine",
    onFlip: () -> Unit,
    shadowElevation: Float = 12f
) {
    val motion = LocalMotionToken.current
    val borders = LocalBorderToken.current
    val rarityColor = LocalIntimacyColors.current.forTier(rarity)
    val cardWidth = 340.dp
    val cardHeight = 476.dp

    val floatOffset by rememberPausableInfiniteFloatLoop(
        initialValue = -2f,
        targetValue = 2f,
        durationMillis = motion.cycleSlow,
        easing = motion.easingEmphasis,
        repeatMode = RepeatMode.Reverse,
        label = "floatOffset"
    )

    val scanLineOffset by rememberScanLineOffset(
        cycleDuration = motion.cycleSlow
    )

    val wavePhaseState = rememberInfiniteTransition(label = "wave").animateFloat(
        initialValue = 0f,
        targetValue = TAU,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)), // Phase3-Custom: 3000ms 无对应档位
        label = "phase"
    )

    Box(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .graphicsLayer { translationY = floatOffset },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(cardWidth)
                .height(cardHeight)
                .clickable { onFlip() },
            shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(borders.thick, rarityColor.copy(alpha = 0.5f)),
            shadowElevation = shadowElevation.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.paddingCard)
                ) {
                    TerminalCardHeader(contact, rarity, rarityColor)

                    Spacer(Modifier.height(12.dp))

                    TerminalCardAvatarSection(contact, rarity, rarityColor)

                    Spacer(Modifier.height(12.dp))

                    TerminalWaveformMonitor(rarityColor, wavePhaseState, waveformType)

                    Spacer(Modifier.height(8.dp))
                    Text(
                        AppStrings.Circle.Card.WAVEFORM_MONITOR_LABEL,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                        color = TerminalTextMuted,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    TerminalCardSystemParams(contact, rarityColor)

                    Spacer(Modifier.height(12.dp))

                    TerminalCardFooter(contact)
                }

                TerminalScanLineOverlay(scanLineOffset)
                TerminalCornerBrackets(rarityColor)
            }
        }
    }
}

@Composable
private fun TerminalCardAvatarSection(
    contact: Contact,
    rarity: IntimacyTier,
    rarityColor: androidx.compose.ui.graphics.Color
) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
                .border(borders.medium, rarityColor.copy(alpha = 0.4f), RoundedCornerShape(2.dp)), // Phase3-Custom: 2dp 非标准圆角档位
            contentAlignment = Alignment.Center
        ) {
            ContactAvatar(contact.avatar, contact.name, 52.dp)
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                contact.name,
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp, // Phase3-Custom: 硬编码字号（= typography.h4 档位值，语义未收编）
                fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ContactRelationshipBadge(
                    relationship = contact.relationship,
                    bracketed = true,
                    color = TerminalTextDim
                )
                val starCount = rarity.stars
                repeat(5) { index ->
                    Text(
                        if (index < starCount) "★" else "☆",
                        fontSize = Dimens.fontSizeMicro,
                        color = if (index < starCount) rarityColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    AppStrings.Circle.Card.INTIMACY,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                    color = TerminalTextMuted
                )
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(8.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 非标准圆角档位
                        .border(borders.hairline, MaterialTheme.colorScheme.outline, RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 非标准圆角档位
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((contact.intimacyScore.toFloat() / 100f).coerceIn(0f, 1f))
                            .background(rarityColor.copy(alpha = 0.8f), RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 非标准圆角档位
                    )
                }
                Text(
                    "${contact.intimacyScore}%",
                    fontFamily = FontFamily.Monospace, fontSize = Dimens.fontSizeMicro,
                    color = rarityColor, fontWeight = typography.weightBold
                )
            }
        }
    }
}

@Composable
private fun TerminalCardSystemParams(
    contact: Contact,
    rarityColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TerminalSystemParam(
            AppStrings.Circle.Card.INTIMACY,
            "${contact.intimacyScore}%",
            rarityColor,
            modifier = Modifier.weight(1f)
        )
        TerminalSystemParam(
            AppStrings.Circle.Card.RELATION,
            (contact.relationship ?: AppStrings.Circle.Card.UNKNOWN).take(6),
            rarityColor,
            modifier = Modifier.weight(1f)
        )
        TerminalSystemParam(
            AppStrings.Circle.Card.NOTES,
            "${(contact.notes?.length ?: 0)}${AppStrings.Circle.Card.CHARACTERS_UNIT}",
            rarityColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TerminalCardFooter(
    contact: Contact
) {
    val recentText = contact.lastInteractionTime?.let { time ->
        val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - time)
        when {
            days <= 0L -> AppStrings.Circle.Card.TODAY
            days == 1L -> AppStrings.Circle.Card.YESTERDAY
            days < 30 -> "$days${AppStrings.Circle.Card.DAYS_AGO}"
            days < 365 -> "${days / 30}${AppStrings.Circle.Card.MONTHS_AGO}"
            else -> "${days / 365}${AppStrings.Circle.Card.YEARS_AGO}"
        }
    } ?: AppStrings.Circle.Card.NO_RECORD

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "${AppStrings.Circle.Card.RELATION_LABEL}: ${contact.relationship ?: AppStrings.Circle.Card.UNKNOWN}",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TerminalTextDim
        )
        Text(
            "${AppStrings.Circle.Card.RECENT_LABEL}: $recentText",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TerminalTextDim
        )
    }
}
