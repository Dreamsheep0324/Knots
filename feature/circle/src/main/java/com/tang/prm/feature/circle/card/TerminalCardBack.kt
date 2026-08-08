package com.tang.prm.feature.circle.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.domain.model.Contact
import com.tang.prm.ui.animation.primitives.rememberScanLineOffset
import com.tang.prm.ui.components.HoloCornerMarks
import com.tang.prm.ui.components.HoloDataCell
import com.tang.prm.ui.components.HoloScanLine
import com.tang.prm.ui.components.HoloScanLineTexture
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.LocalIntimacyColors
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.feature.circle.TerminalTextMuted
import java.util.Locale

@Composable
internal fun TerminalCardBackV2(
    contact: Contact,
    rarity: IntimacyTier,
    onContactClick: () -> Unit,
    onRemove: () -> Unit,
    shadowElevation: Float = 12f
) {
    val borders = LocalBorderToken.current
    val rarityColor = LocalIntimacyColors.current.forTier(rarity)
    val cardWidth = 340.dp
    val cardHeight = 476.dp

    val scanLineOffset by rememberScanLineOffset(
        cycleDuration = 4000 // Phase3-Custom: 4000ms 无对应档位
    )

    Surface(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight),
        shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.medium, rarityColor.copy(alpha = 0.25f)),
        shadowElevation = shadowElevation.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HoloScanLineTexture(rarityColor)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens.paddingPage)
            ) {
                Spacer(Modifier.height(14.dp))

                TerminalCardBackHeader(contact, rarityColor)

                Spacer(Modifier.height(6.dp))

                TerminalCardBackNameRow(contact, rarity, rarityColor)

                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(rarityColor.copy(alpha = 0.1f))
                )
                Spacer(Modifier.height(12.dp))

                TerminalCardBackInfoCells(contact, rarity, rarityColor)

                Spacer(Modifier.height(12.dp))

                TerminalCardBackIntimacyBar(contact, rarityColor)

                Spacer(Modifier.height(12.dp))

                TerminalCardBackProfile(contact, rarityColor)

                Spacer(Modifier.weight(1f))

                TerminalCardBackActions(rarityColor, onContactClick, onRemove)
            }

            HoloScanLine(scanLineOffset, rarityColor)
            HoloCornerMarks(rarityColor)
        }
    }
}

@Composable
private fun TerminalCardBackHeader(
    contact: Contact,
    rarityColor: Color
) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "PERSONNEL FILE",
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeMicro,
            color = rarityColor.copy(alpha = 0.7f),
            fontWeight = typography.weightBold,
            letterSpacing = 3.sp
        )
        Box(
            modifier = Modifier
                .background(rarityColor.copy(alpha = 0.05f), RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
                .border(borders.thin, rarityColor.copy(alpha = 0.1f), RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                "ID:${String.format(Locale.US, "%04d", contact.id)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                color = TerminalTextMuted
            )
        }
    }
}

@Composable
private fun TerminalCardBackNameRow(
    contact: Contact,
    rarity: IntimacyTier,
    rarityColor: Color
) {
    val typography = LocalTypographyToken.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            contact.name,
            fontSize = 20.sp, // Phase3-Custom: 硬编码字号（= typography.h3 档位值，语义未收编）
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface,
            letterSpacing = 2.sp
        )
        Text(
            rarity.label,
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeCaption,
            fontWeight = typography.weightBold,
            color = rarityColor
        )
    }
}

@Composable
private fun TerminalCardBackInfoCells(
    contact: Contact,
    rarity: IntimacyTier,
    rarityColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HoloDataCell(
            label = "RELATION",
            value = contact.relationship ?: AppStrings.Circle.Card.UNKNOWN,
            valueColor = rarityColor,
            tintColor = rarityColor,
            labelColor = TerminalTextMuted,
            modifier = Modifier.weight(1f)
        )
        HoloDataCell(
            label = "PHONE",
            value = contact.phone ?: "—",
            valueColor = rarityColor,
            tintColor = rarityColor,
            labelColor = TerminalTextMuted,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HoloDataCell(
            label = "RARITY",
            value = "${rarity.label} ${"★".repeat(rarity.stars)}",
            valueColor = rarityColor,
            tintColor = rarityColor,
            labelColor = TerminalTextMuted,
            modifier = Modifier.weight(1f)
        )
        HoloDataCell(
            label = "STATUS",
            value = "● ONLINE",
            valueColor = SignalGreen,
            tintColor = rarityColor,
            labelColor = TerminalTextMuted,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TerminalCardBackIntimacyBar(
    contact: Contact,
    rarityColor: Color
) {
    val borders = LocalBorderToken.current
    Text(
        "INTIMACY LEVEL",
        fontFamily = FontFamily.Monospace,
        fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
        color = TerminalTextMuted,
        letterSpacing = 2.sp
    )
    Spacer(Modifier.height(6.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 非标准圆角档位
            .border(borders.thin, rarityColor.copy(alpha = 0.06f), RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 非标准圆角档位
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth((contact.intimacyScore.toFloat() / 100f).coerceIn(0f, 1f))
                .background(
                    Brush.horizontalGradient(listOf(rarityColor, rarityColor.copy(alpha = 0.4f))),
                    RoundedCornerShape(1.dp) // Phase3-Custom: 1dp 非标准圆角档位
                )
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        "${contact.intimacyScore}%",
        fontFamily = FontFamily.Monospace,
        fontSize = Dimens.fontSizeCaption,
        color = rarityColor,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun TerminalCardBackProfile(
    contact: Contact,
    rarityColor: Color
) {
    val borders = LocalBorderToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(rarityColor.copy(alpha = 0.02f), RoundedCornerShape(3.dp)) // Phase3-Custom: 3dp 非标准圆角档位
            .border(borders.thin, rarityColor.copy(alpha = 0.06f), RoundedCornerShape(3.dp)) // Phase3-Custom: 3dp 非标准圆角档位
            .padding(10.dp)
    ) {
        Column {
            Text(
                "PROFILE",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                color = TerminalTextMuted,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                contact.notes ?: AppStrings.Circle.Card.NO_NOTES,
                fontSize = Dimens.fontSizeCaption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TerminalCardBackActions(
    rarityColor: Color,
    onContactClick: () -> Unit,
    onRemove: () -> Unit
) {
    val motion = LocalMotionToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onContactClick,
            shape = RoundedCornerShape(3.dp), // Phase3-Custom: 3dp 非标准圆角档位
            color = rarityColor.copy(alpha = motion.alphaFaint),
            border = BorderStroke(borders.thin, rarityColor.copy(alpha = 0.25f))
        ) {
            Text(
                AppStrings.Circle.Card.VIEW_PROFILE,
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption,
                fontWeight = typography.weightBold,
                color = rarityColor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                letterSpacing = 1.sp
            )
        }
        Surface(
            onClick = onRemove,
            shape = RoundedCornerShape(3.dp), // Phase3-Custom: 3dp 非标准圆角档位
            color = Color.Transparent,
            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                AppStrings.Circle.Card.REMOVE,
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption,
                fontWeight = typography.weightBold,
                color = TerminalTextMuted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                letterSpacing = 1.sp
            )
        }
    }
}
