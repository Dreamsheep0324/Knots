package com.tang.prm.feature.subscription.subscription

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Subscription
import com.tang.prm.domain.model.SubscriptionStatus
import com.tang.prm.domain.model.computedStatus
import com.tang.prm.domain.model.monthlyEquivalent
import com.tang.prm.domain.util.daysBetween
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SemanticAmberBg
import com.tang.prm.ui.theme.SemanticCoralBg
import com.tang.prm.ui.theme.SemanticGreenBg
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SubscriptionChartPalette
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun StatsSummaryCard(
    monthlyTotal: Double,
    yearlyTotal: Double,
    expiringSoonCount: Int,
    activeCount: Int,
    onViewStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    AppStrings.Subscription.Summary.TITLE,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    AppStrings.Subscription.Summary.VIEW_STATS,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = typography.weightSemiBold,
                    modifier = Modifier.clickable(onClick = onViewStats)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                StatItem(
                    label = AppStrings.Subscription.Summary.MONTHLY_EXPENSE,
                    value = "¥${"%.0f".format(monthlyTotal)}",
                    modifier = Modifier.weight(1f)
                )
                StatItem(
                    label = AppStrings.Subscription.Summary.YEARLY_EXPENSE,
                    value = "¥${"%.0f".format(yearlyTotal)}",
                    modifier = Modifier.weight(1f)
                )
                StatItem(
                    label = AppStrings.Subscription.Summary.EXPIRING_SOON,
                    value = "$expiringSoonCount",
                    valueColor = if (expiringSoonCount > 0) SignalAmber else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                StatItem(
                    label = AppStrings.Subscription.Summary.ACTIVE,
                    value = "$activeCount",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = typography.weightBold,
            color = valueColor,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

@Composable
fun FilterTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val tabs = listOf(
        AppStrings.Subscription.Tabs.ALL,
        AppStrings.Subscription.Tabs.ACTIVE,
        AppStrings.Subscription.Tabs.CANCELLED,
        AppStrings.Subscription.Tabs.EXPIRED
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Surface(
                onClick = { onTabSelected(index) },
                shape = shapes.xl,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = title,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryGroupCard(
    category: String,
    subscriptions: List<Subscription>,
    onItemClick: (Subscription) -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val categoryMonthlyTotal = subscriptions.sumOf { it.monthlyEquivalent() }
    val dotColor = getCategoryColor(category)

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(shapes.full)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = typography.weightBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "¥${"%.0f".format(categoryMonthlyTotal)}/月",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            subscriptions.forEachIndexed { index, subscription ->
                SubscriptionRowItem(
                    subscription = subscription,
                    onClick = { onItemClick(subscription) }
                )
                if (index < subscriptions.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
fun SubscriptionRowItem(
    subscription: Subscription,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(shapes.full)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = subscription.name.take(1),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subscription.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatPrice(subscription),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        CountdownBadge(subscription = subscription)
    }
}

@Composable
fun CountdownBadge(
    subscription: Subscription,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val status = subscription.computedStatus()
    if (status == SubscriptionStatus.EXPIRED) {
        Surface(
            modifier = modifier,
            shape = shapes.entryBg,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = AppStrings.Subscription.Badge.EXPIRED,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = typography.weightSemiBold
            )
        }
    } else if (status == SubscriptionStatus.CANCELLED) {
        Surface(
            modifier = modifier,
            shape = shapes.entryBg,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = AppStrings.Subscription.Badge.CANCELLED,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = typography.weightSemiBold
            )
        }
    } else {
        val daysRemaining = daysBetween(System.currentTimeMillis(), subscription.nextBillingDate)
        val (bgColor, textColor) = when {
            daysRemaining <= 3 -> SemanticCoralBg to SignalCoral
            daysRemaining <= 7 -> SemanticAmberBg to SignalAmber
            else -> SemanticGreenBg to SignalGreen
        }
        Surface(
            modifier = modifier,
            shape = shapes.entryBg,
            color = bgColor
        ) {
            Text(
                text = AppStrings.Subscription.Badge.DAYS_TEMPLATE.format(daysRemaining),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = typography.weightSemiBold
            )
        }
    }
}

private fun formatPrice(subscription: Subscription): String =
    "${formatPriceWithSymbol(subscription.price, subscription.currency)}/${subscription.cycle.displayName}"

private val categoryColors: List<Color>
    @Composable get() = SubscriptionChartPalette

@Composable
private fun getCategoryColor(category: String?): Color {
    if (category == null) return MaterialTheme.colorScheme.onSurfaceVariant
    val index = category.hashCode().let { if (it < 0) -it else it } % categoryColors.size
    return categoryColors[index]
}
