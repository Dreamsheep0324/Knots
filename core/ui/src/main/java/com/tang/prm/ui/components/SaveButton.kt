package com.tang.prm.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 紧凑型保存按钮 — 右对齐的文本按钮，与 [LabeledTextFieldSection] 配合使用。
 *
 * 替代 `:feature:profile/AiConfigComponents` 中 `ApiKeySection`/`BaseUrlSection` 重复的
 * "保存" 文本按钮实现。
 *
 * @param enabled 是否可点击（通常绑定 `hasChanges`，无改动时禁用）
 * @param onClick 点击回调
 * @param label 按钮文案，默认为 "保存"
 */
@Composable
fun SaveButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "保存"
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
    ) {
        Text(
            label,
            color = if (enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            fontWeight = typography.weightBold,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            modifier = Modifier
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
