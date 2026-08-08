@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.CookingStep
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ─────────────────────────────────────────────────────────────────
// 2. 步骤编辑器
// ─────────────────────────────────────────────────────────────────

/**
 * 步骤编辑器：圆角容器，左侧拖动柄 + 步骤编号标签，右侧描述输入框、定时器开关、删除按钮。
 */
@Composable
fun StepEditor(
    index: Int,
    step: CookingStep,
    onUpdate: (String) -> Unit,
    onUpdateTimer: (Int?) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RecipeDimens.cornerGroup),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.DragHandle,
                contentDescription = "拖动排序",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                    fontWeight = FontWeight.ExtraBold, // Phase3-Custom: ExtraBold 字重少数派
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = step.description,
                    onValueChange = onUpdate,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("描述这一步的做法...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) }, // Phase3-Custom: 13sp 非标准字号档位                    minLines = 2,
                    shape = RoundedCornerShape(RecipeDimens.cornerField),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    ),
                    colors = RecipeFieldColors()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TimerToggleButton(
                        timerSeconds = step.timerSeconds,
                        onToggle = {
                            onUpdateTimer(if (step.timerSeconds == null) RecipeDefaults.DEFAULT_STEP_TIMER_SECONDS else null)
                        }
                    )
                    step.timerSeconds?.let { seconds ->
                        Spacer(modifier = Modifier.width(8.dp))
                        TimerValueChip(seconds = seconds) { onUpdateTimer(it) }
                    }
                }
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "删除步骤",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TimerToggleButton(
    timerSeconds: Int?,
    onToggle: () -> Unit
) {
    val active = timerSeconds != null
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(50)) // Phase3-Custom: 50 圆形按钮圆角
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(50), // Phase3-Custom: 50 圆形按钮圆角
        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
        border = BorderStroke(
            borders.thin,
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (active) Icons.Filled.Timer else Icons.Outlined.Timer,
                contentDescription = "定时器",
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "定时",
                style = MaterialTheme.typography.labelMedium,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = typography.weightMedium
            )
        }
    }
}

@Composable
private fun TimerValueChip(
    seconds: Int,
    onChange: (Int?) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var text by remember(seconds) { mutableStateOf((seconds / 60).coerceAtLeast(1).toString()) }
    val focusRequester = remember { FocusRequester() }

    if (editing) {
        val borders = LocalBorderToken.current
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 圆形按钮圆角
                .background(MaterialTheme.colorScheme.surface)
                .border(borders.thin, MaterialTheme.colorScheme.primary, RoundedCornerShape(50)) // Phase3-Custom: 50 圆形按钮圆角
                .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter { c -> c.isDigit() }.take(3) },
                modifier = Modifier
                    .width(44.dp)
                    .focusRequester(focusRequester),
                singleLine = true,
                textStyle = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
            Text("分", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            IconButton(
                onClick = {
                    val minutes = text.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    onChange(minutes * 60)
                    editing = false
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "确认",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    } else {
        val typography = LocalTypographyToken.current
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 圆形按钮圆角
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                .clickable { editing = true }
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatDuration(seconds),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = typography.weightMedium
            )
        }
    }
}

// formatMinutes 已合并到 RecipeUiUtils.formatDuration（#33 修复：统一「X分Y秒」格式）。
