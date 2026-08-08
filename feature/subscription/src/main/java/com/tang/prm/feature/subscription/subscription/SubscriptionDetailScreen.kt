package com.tang.prm.feature.subscription.subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Subscription
import com.tang.prm.domain.model.SubscriptionCycle
import com.tang.prm.domain.model.SubscriptionStatus
import com.tang.prm.domain.model.computedStatus
import com.tang.prm.domain.model.monthlyEquivalent
import com.tang.prm.domain.model.yearlyEquivalent
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.domain.util.daysBetween
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.DeleteConfirmDialog
import com.tang.prm.ui.navigation.EditSubscriptionRoute
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionDetailScreen(
    navController: NavController,
    viewModel: SubscriptionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.dialog.showDeleteConfirm) {
        DeleteConfirmDialog(
            title = AppStrings.Subscription.Detail.DELETE_TITLE,
            message = AppStrings.Subscription.Detail.DELETE_MESSAGE,
            onConfirm = {
                viewModel.hideDeleteConfirm()
                viewModel.deleteSubscription()
                navController.popBackStack()
            },
            onDismiss = { viewModel.hideDeleteConfirm() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.Subscription.Detail.BACK, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        uiState.data.subscription?.let {
                            navController.navigate(EditSubscriptionRoute(it.id))
                        }
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = AppStrings.Subscription.Detail.EDIT, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                    }
                    IconButton(onClick = { viewModel.showDeleteConfirm() }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = AppStrings.Subscription.Detail.DELETE,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val sub = uiState.data.subscription
        if (sub != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SubscriptionHeroCard(sub) }
                item { CostConversionRow(sub) }
                item { SubscriptionTimelineCard(sub) }
                item { BillingProgressCard(sub) }
                item { DateInfoCard(sub) }
                item { SubscriptionCycleInfoCard(sub) }
                sub.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                    item { NotesCard(notes) }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        } else if (uiState.data.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

// ── Hero卡片 ──
@Composable
private fun SubscriptionHeroCard(sub: Subscription) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val status = sub.computedStatus()
    val (statusLabel, statusColor) = when (status) {
        SubscriptionStatus.ACTIVE -> AppStrings.Subscription.Detail.STATUS_ACTIVE to SignalGreen
        SubscriptionStatus.CANCELLED -> AppStrings.Subscription.Detail.STATUS_CANCELLED to MaterialTheme.colorScheme.onSurfaceVariant
        SubscriptionStatus.EXPIRED -> AppStrings.Subscription.Detail.STATUS_EXPIRED to SignalAmber
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(shapes.full)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(sub.name.take(1), style = MaterialTheme.typography.titleLarge, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(sub.name, style = MaterialTheme.typography.titleLarge, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.onSurface)
                        sub.category?.let { category ->
                            Text(category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Surface(shape = shapes.md, color = statusColor.copy(alpha = motion.alphaFaint)) {
                    Text(statusLabel, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, color = statusColor, fontWeight = typography.weightBold)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(formatCurrencySymbol(sub.currency), style = MaterialTheme.typography.titleMedium, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 6.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(formatPriceValue(sub.price), style = MaterialTheme.typography.displaySmall, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.width(6.dp))
                Text("/ ${sub.cycle.displayName}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

// ── 扣费进度条卡片 ──
@Composable
private fun BillingProgressCard(sub: Subscription) {
    val typography = LocalTypographyToken.current
    val now = System.currentTimeMillis()
    val cycleDuration = sub.nextBillingDate - sub.startDate
    val elapsed = (now - sub.startDate).coerceAtLeast(0)
    val progress = if (cycleDuration > 0) (elapsed.toFloat() / cycleDuration).coerceIn(0f, 1f) else 0f
    val daysUntilBilling = daysBetween(now, sub.nextBillingDate)
    val daysSinceStart = daysBetween(sub.startDate, now)

    val progressColor = when {
        daysUntilBilling <= 3 -> SignalAmber
        daysUntilBilling <= 7 -> SignalAmber.copy(alpha = 0.8f)
        else -> SignalGreen
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(AppStrings.Subscription.Detail.BILLING_CYCLE, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (daysUntilBilling > 0) "${daysUntilBilling}" else "0", style = MaterialTheme.typography.titleLarge, fontWeight = typography.weightBold, color = if (daysUntilBilling <= 7) SignalAmber else SignalGreen, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (daysUntilBilling > 0) AppStrings.Subscription.Detail.DAYS_UNTIL_BILLING else AppStrings.Subscription.Detail.EXPIRED, style = MaterialTheme.typography.labelMedium, color = if (daysUntilBilling <= 7) SignalAmber else SignalGreen, fontWeight = typography.weightSemiBold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)), // Phase3-Custom: 3dp 非标准档位（进度条半径=高度一半）
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(DateUtils.formatMonthDay(sub.startDate), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(DateUtils.formatMonthDay(sub.nextBillingDate), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ProgressStatItem(AppStrings.Subscription.Detail.SUBSCRIBED, "${daysSinceStart}天", SignalSky)
                Box(modifier = Modifier.width(1.dp).height(32.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)).align(Alignment.CenterVertically))
                ProgressStatItem(AppStrings.Subscription.Detail.PROGRESS, "${(progress * 100).toInt()}%", MaterialTheme.colorScheme.primary)
                Box(modifier = Modifier.width(1.dp).height(32.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)).align(Alignment.CenterVertically))
                ProgressStatItem(AppStrings.Subscription.Detail.REMAINING, "${daysUntilBilling}天", if (daysUntilBilling <= 7) SignalAmber else SignalGreen)
            }
        }
    }
}

@Composable
private fun ProgressStatItem(label: String, value: String, color: Color) {
    val typography = LocalTypographyToken.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightBold, fontFamily = FontFamily.Monospace, color = color)
    }
}

// ── 费用换算三栏 ──
@Composable
private fun CostConversionRow(sub: Subscription) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ConversionCard(AppStrings.Subscription.Detail.DAILY, formatPriceWithSymbol(sub.yearlyEquivalent() / 365.0, sub.currency), SignalSky, Modifier.weight(1f))
        ConversionCard(AppStrings.Subscription.Detail.MONTHLY, formatPriceWithSymbol(sub.monthlyEquivalent(), sub.currency), SignalPurple, Modifier.weight(1f))
        ConversionCard(AppStrings.Subscription.Detail.YEARLY, formatPriceWithSymbol(sub.yearlyEquivalent(), sub.currency), SignalAmber, Modifier.weight(1f))
    }
}

@Composable
private fun ConversionCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = shapes.sm, color = color.copy(alpha = motion.alphaFaint)) {
                Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = color, fontWeight = typography.weightBold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = typography.weightBold, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

// ── 订阅时间线卡片 ──
@Composable
private fun SubscriptionTimelineCard(sub: Subscription) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val now = System.currentTimeMillis()
    val totalDays = daysBetween(sub.startDate, now)
    val totalMonths = totalDays / 30
    val totalYears = totalDays / 365

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(32.dp).clip(shapes.full).background(SignalPurple.copy(alpha = motion.alphaFaint)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = SignalPurple, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(AppStrings.Subscription.Detail.DURATION, style = MaterialTheme.typography.titleSmall, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TimelineItem(AppStrings.Subscription.Detail.YEAR_UNIT, totalYears.toString(), SignalAmber)
                TimelineItem(AppStrings.Subscription.Detail.MONTH_UNIT, totalMonths.toString(), SignalPurple)
                TimelineItem(AppStrings.Subscription.Detail.DAY_UNIT, totalDays.toString(), SignalSky)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun TimelineItem(unit: String, value: String, color: Color) {
    val typography = LocalTypographyToken.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = typography.weightBold, color = color, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(2.dp))
        Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── 日期信息卡片 ──
@Composable
private fun DateInfoCard(sub: Subscription) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            DateInfoRow(icon = Icons.Default.Payments, label = AppStrings.Subscription.Detail.START_DATE, value = DateUtils.formatYearMonthDayChineseFull(sub.startDate), iconColor = SignalSky)
            Spacer(modifier = Modifier.height(14.dp))
            DateInfoRow(icon = Icons.Default.CalendarMonth, label = AppStrings.Subscription.Detail.NEXT_BILLING, value = DateUtils.formatYearMonthDayChineseFull(sub.nextBillingDate), iconColor = SignalAmber)
        }
    }
}

@Composable
private fun DateInfoRow(icon: ImageVector, label: String, value: String, iconColor: Color) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(36.dp).clip(shapes.full).background(iconColor.copy(alpha = motion.alphaFaint)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightSemiBold)
        }
    }
}

// ── 周期信息卡片 ──
@Composable
private fun SubscriptionCycleInfoCard(sub: Subscription) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(32.dp).clip(shapes.full).background(MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(AppStrings.Subscription.Detail.CYCLE_INFO, style = MaterialTheme.typography.titleSmall, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(14.dp))

            CycleInfoRow(AppStrings.Subscription.Detail.BILLING_CYCLE, sub.cycle.displayName)
            Spacer(modifier = Modifier.height(8.dp))
            CycleInfoRow(AppStrings.Subscription.Detail.CURRENCY, formatCurrencyName(sub.currency))
            if (sub.cycle != SubscriptionCycle.ONE_TIME) {
                Spacer(modifier = Modifier.height(8.dp))
                val cycleDays = when (sub.cycle) {
                    SubscriptionCycle.WEEKLY -> 7
                    SubscriptionCycle.MONTHLY -> 30
                    SubscriptionCycle.QUARTERLY -> 90
                    SubscriptionCycle.YEARLY -> 365
                    SubscriptionCycle.ONE_TIME -> 0
                }
                CycleInfoRow(AppStrings.Subscription.Detail.CYCLE_DAYS, AppStrings.Subscription.Detail.CYCLE_DAYS_TEMPLATE.format(cycleDays))
                Spacer(modifier = Modifier.height(8.dp))
                CycleInfoRow(AppStrings.Subscription.Detail.DAILY_COST, formatPriceWithSymbol(sub.yearlyEquivalent() / 365.0, sub.currency))
            }
        }
    }
}

@Composable
private fun CycleInfoRow(label: String, value: String) {
    val typography = LocalTypographyToken.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightSemiBold)
    }
}

// ── 备注卡片 ──
@Composable
private fun NotesCard(notes: String) {
    val shapes = LocalShapeToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text(AppStrings.Subscription.Detail.NOTES, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = shapes.entryBg, color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(14.dp), lineHeight = 22.sp) // Phase3-Custom: 22sp 非标准行高（备注阅读节奏）
            }
        }
    }
}
