package com.tang.prm.feature.remember.anniversary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.CardBorder
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.getAnniversaryIcon
import com.tang.prm.ui.theme.getAnniversaryIconBackground
import com.tang.prm.ui.theme.getAnniversaryIconTint
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

@Composable
internal fun AnniversaryHeader(anniversary: Anniversary) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val elevations = LocalElevationToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val daysInfo = remember(anniversary.id, anniversary.date, anniversary.isRepeat, anniversary.type) {
        anniversary.computeDaysInfo()
    }
    val iconName = anniversary.icon ?: "Cake"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.xxl,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(shapes.full)
                    .background(getAnniversaryIconBackground(iconName)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    getAnniversaryIcon(iconName),
                    contentDescription = null,
                    tint = getAnniversaryIconTint(iconName),
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = anniversary.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = shapes.xl,
                color = SignalAmber.copy(alpha = motion.alphaFaint)
            ) {
                Text(
                    text = anniversary.type.displayName,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = SignalAmber,
                    fontWeight = typography.weightBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (daysInfo.isPast) MaterialTheme.colorScheme.outline.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = shapes.lg
                    )
                    .padding(vertical = 24.dp, horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AppStrings.Remember.Detail.DAYS_PASSED,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (daysInfo.isPast) MaterialTheme.colorScheme.outline else TextGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${daysInfo.daysPassed}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = typography.weightBold,
                        color = if (daysInfo.isPast) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = AppStrings.Remember.Detail.DAY_UNIT,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (daysInfo.isPast) MaterialTheme.colorScheme.outline else TextGray
                    )
                }

                // B-3 修复：一次性已过期纪念日同时显示"已过 X 天"和"倒数 X 天"（滚动到次年）
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(80.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AppStrings.Remember.Detail.COUNTDOWN,
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalAmber
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${daysInfo.daysUntil}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = typography.weightBold,
                        color = SignalAmber
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = AppStrings.Remember.Detail.DAY_UNIT,
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalAmber
                    )
                }
            }
        }
    }
}

@Composable
internal fun ContactCard(
    contactName: String,
    contactAvatar: String?,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = shapes.xl
        ) {
            Row(
                modifier = Modifier.padding(Dimens.paddingCard),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactAvatar(avatar = contactAvatar, name = contactName, size = 56.dp)

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.Remember.Detail.CONTACT_LABEL,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextGray
                    )
                    Text(
                        text = contactName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = typography.weightBold
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextGray
                )
            }
        }
    }
}

@Composable
internal fun DateInfoSection(anniversary: Anniversary) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(shapes.full)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = AppStrings.Remember.Detail.DATE_LABEL,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextGray
                    )
                    Text(
                        text = DateUtils.formatYearMonthDayChineseFull(anniversary.date),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = typography.weightBold
                    )
                }
            }

            if (anniversary.isRepeat) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(shapes.full)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Repeat,
                            contentDescription = null,
                            tint = SignalGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = AppStrings.Remember.Detail.REPEAT_LABEL,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextGray
                        )
                        Text(
                            text = AppStrings.Remember.Detail.REPEAT_VALUE,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = typography.weightBold,
                            color = SignalGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun RemarksSection(remarks: String) {
    val shapes = LocalShapeToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(shapes.full)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Notes,
                        contentDescription = null,
                        tint = SignalPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = AppStrings.Remember.Detail.REMARKS_LABEL,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = shapes.md
            ) {
                Text(
                    text = remarks,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(Dimens.paddingCard),
                    lineHeight = 24.sp // Phase3-Custom: 硬编码字号（= typography.h2 档位值，语义未收编）（行高）
                )
            }
        }
    }
}
