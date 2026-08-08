package com.tang.prm.feature.people.contacts

import androidx.compose.ui.graphics.SolidColor
import com.tang.prm.ui.animation.primitives.rememberBreathingPulse
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.ui.components.CardCornerBrackets
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.components.ContactRelationshipBadge
import com.tang.prm.ui.components.BadgeTextStyle
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.LocalIntimacyColors
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun ContactsCardView(
    contacts: List<Contact>,
    onCardSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(contacts, key = { it.id }) { contact ->
            ContactMiniCard(
                contact = contact,
                onClick = { onCardSelect(contact.id) }
            )
        }
    }
}

@Composable
private fun ContactMiniCard(
    contact: Contact,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    val rarity = IntimacyTier.of(contact.intimacyScore)
    val rarityColor = LocalIntimacyColors.current.forTier(rarity)

    val statusAlpha by rememberBreathingPulse(
        minAlpha = 0.4f, maxAlpha = 1f,
        cycleDuration = 1200
    )

    Surface(
        onClick = onClick,
        shape = shapes.xs,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.medium, rarityColor.copy(alpha = motion.alphaHalf)),
        shadowElevation = 4.dp, // Phase3-Custom: 4dp 非标准阴影档位（card=3, raised=6）
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "[${contact.formattedId}]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = typography.weightBold
                        )
                        Text(
                            contact.name,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                            fontWeight = typography.weightBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        "${contact.intimacyScore}%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeCaption,
                        color = rarityColor,
                        fontWeight = typography.weightBold
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
                            .border(borders.thin, rarityColor.copy(alpha = 0.4f), RoundedCornerShape(2.dp)), // Phase3-Custom: 2dp 非标准圆角档位
                        contentAlignment = Alignment.Center
                    ) {
                        ContactAvatar(contact.avatar, contact.name, 36.dp)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IntimacyProgressBar(
                            score = contact.intimacyScore,
                            fillBrush = SolidColor(rarityColor.copy(alpha = motion.alphaStrong)),
                            modifier = Modifier.fillMaxWidth(),
                            height = 6.dp,
                            cornerRadius = 1.dp,
                            border = BorderStroke(borders.hairline, MaterialTheme.colorScheme.outline)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ContactRelationshipBadge(
                                    relationship = contact.relationship,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = BadgeTextStyle(maxLines = 1, overflow = TextOverflow.Ellipsis)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(SignalGreen.copy(alpha = statusAlpha))
                                )
                                Text(
                                    "在线",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                                    color = SignalGreen
                                )
                            }

                            Text(
                                "[${rarity.cardRarity}]",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                                color = rarityColor,
                                fontWeight = typography.weightBold
                            )
                        }
                    }
                }
            }

            CardCornerBrackets(rarityColor.copy(alpha = 0.4f))
        }
    }
}
