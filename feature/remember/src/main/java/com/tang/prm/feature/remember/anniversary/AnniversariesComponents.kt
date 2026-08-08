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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.theme.AnniversaryBirthday
import com.tang.prm.ui.theme.AnniversaryDate
import com.tang.prm.ui.theme.AnniversaryHoliday
import com.tang.prm.ui.theme.CardBorder
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.getAnniversaryIcon
import com.tang.prm.ui.theme.getAnniversaryIconBackground
import com.tang.prm.ui.theme.getAnniversaryIconTint
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

internal fun getTypeColor(type: AnniversaryType): Color {
    return when (type) {
        AnniversaryType.BIRTHDAY -> AnniversaryBirthday
        AnniversaryType.ANNIVERSARY -> AnniversaryDate
        AnniversaryType.HOLIDAY -> AnniversaryHoliday
    }
}

@Composable
internal fun AnniversaryCard(
    anniversary: Anniversary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val elevations = LocalElevationToken.current
    val borders = LocalBorderToken.current
    val daysInfo = remember(anniversary.id, anniversary.date, anniversary.isRepeat, anniversary.type) {
        anniversary.computeDaysInfo()
    }
    val isToday = daysInfo.daysUntil == 0
    val iconName = anniversary.icon ?: "Cake"
    val typeColor = getTypeColor(anniversary.type)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = shapes.lg,
        color = if (isToday) AnniversaryDate.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(shapes.full)
                    .background(getAnniversaryIconBackground(iconName)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    getAnniversaryIcon(iconName),
                    contentDescription = null,
                    tint = getAnniversaryIconTint(iconName),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = anniversary.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = typography.weightBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp), // Phase3-Custom: 6dp 非标准圆角档位
                        color = typeColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = anniversary.type.displayName,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = typeColor,
                            fontWeight = typography.weightSemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                anniversary.contactName?.let { name ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = DateUtils.formatDate(anniversary.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isToday) {
                    Surface(
                        shape = shapes.entryBg,
                        color = AnniversaryDate,
                        modifier = Modifier.width(80.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.Remember.Card.TODAY_BADGE,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = typography.weightBold
                            )
                        }
                    }
                } else {
                    // B-3 修复：一次性已过期纪念日也显示"倒数"标签（滚动到次年）
                    Surface(
                        shape = shapes.entryBg,
                        color = when {
                            daysInfo.daysUntil <= 7 -> AnniversaryBirthday
                            daysInfo.daysUntil <= 30 -> AnniversaryHoliday
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.width(80.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = AppStrings.Remember.Card.COUNTDOWN,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = Dimens.fontSizeCaption
                                )
                                Text(
                                    text = "${daysInfo.daysUntil}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = typography.weightBold,
                                    color = Color.White,
                                    fontSize = Dimens.fontSizeTitle
                                )
                                Text(
                                    text = AppStrings.Remember.Card.DAY_UNIT,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = Dimens.fontSizeCaption
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = shapes.entryBg,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.width(80.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = AppStrings.Remember.Card.DAYS_PASSED,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = Dimens.fontSizeCaption
                            )
                            Text(
                                text = "${daysInfo.daysPassed}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = typography.weightSemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = Dimens.fontSizeTitle
                            )
                            Text(
                                text = AppStrings.Remember.Card.DAY_UNIT,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = Dimens.fontSizeCaption
                            )
                        }
                    }
                }
            }
        }
    }
}
