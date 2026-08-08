@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.DialogDefaults

/**
 * AppDatePicker 的按钮颜色配置。
 *
 * @param confirmColor 确认按钮文字颜色
 * @param dismissColor 取消按钮文字颜色
 */
data class DatePickerColors(
    val confirmColor: Color,
    val dismissColor: Color
)

/**
 * AppDatePicker 的按钮文案配置。
 *
 * @param confirmText 确认按钮文案
 * @param dismissText 取消按钮文案
 */
data class DatePickerLabels(
    val confirmText: String,
    val dismissText: String
)

/**
 * 表单区块卡片：白底 + 16dp 圆角 + outline 边框 + 阴影，内含图标+标题+内容。
 * 适用于事件、菜谱等新增/编辑表单。
 */
@Composable
fun SectionCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shapes.lg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = elevations.card
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = typography.weightBold
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

/**
 * 带图标的渐变分割线区块标题：圆形图标背景 + 标题 + 渐变线 + 可选操作按钮。
 * 适用于列表/详情页的区块分隔。
 */
@Composable
fun IconGradientSectionHeader(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    action: String?,
    onActionClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(12.dp))
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            title,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            fontWeight = typography.weightSemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(iconColor.copy(alpha = 0.2f), Color.Transparent)
                    )
                )
        )
        if (action != null && onActionClick != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onActionClick() },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = shapes.sm,
                    color = iconColor.copy(alpha = motion.alphaFaint)
                ) {
                    Text(
                        action,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                        color = iconColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AppDatePicker(
    show: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit,
    initialDate: Long? = null,
    colors: DatePickerColors = DatePickerColors(
        confirmColor = MaterialTheme.colorScheme.primary,
        dismissColor = MaterialTheme.colorScheme.onSurfaceVariant
    ),
    labels: DatePickerLabels = DatePickerLabels(confirmText = "确定", dismissText = "取消")
) {
    if (show) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDate
        )
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                    onDismiss()
                }) { Text(labels.confirmText, color = colors.confirmColor) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(labels.dismissText, color = colors.dismissColor) }
            },
            colors = DatePickerDefaults.colors(
                containerColor = DialogDefaults.containerColor
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = DialogDefaults.containerColor,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    headlineContentColor = MaterialTheme.colorScheme.onSurface,
                    weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    yearContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    currentYearContentColor = MaterialTheme.colorScheme.primary,
                    selectedYearContentColor = Color.White,
                    selectedYearContainerColor = MaterialTheme.colorScheme.primary,
                    dayContentColor = MaterialTheme.colorScheme.onSurface,
                    selectedDayContentColor = Color.White,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    todayContentColor = MaterialTheme.colorScheme.primary,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
fun FormScreenScaffold(
    title: String,
    onSaveClick: () -> Unit,
    saveEnabled: Boolean = true,
    onBackClick: () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (PaddingValues) -> Unit
) {
    val typography = LocalTypographyToken.current
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.onSurface) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    TextButton(onClick = onSaveClick, enabled = saveEnabled) {
                        Text("保存", color = MaterialTheme.colorScheme.primary, fontWeight = typography.weightBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = containerColor,
        content = content
    )
}

@Composable
fun DetailSection(
    title: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.width(3.dp).height(18.dp)
                        .background(accentColor, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 色条小圆角
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = borders.hairline,
                color = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 1
) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size(40.dp).background(iconColor.copy(alpha = motion.alphaFaint), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp) // Phase3-Custom: 11sp 非标准字号档位
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                color = valueColor
            )
        }
    }
}
