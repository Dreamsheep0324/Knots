package com.tang.prm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 带标签的输入区卡片 — 标题 + OutlinedTextField + 可选保存按钮。
 *
 * 替代 `:feature:profile/AiConfigComponents` 中 `ApiKeySection`/`BaseUrlSection` 重复的
 * "标题 + 输入框 + 保存" 卡片结构。
 *
 * @param title 卡片标题（如 "API密钥"、"API地址"）
 * @param value 当前输入值
 * @param onValueChange 输入回调
 * @param placeholder 占位文本
 * @param hasChanges 是否有未保存改动（控制保存按钮显示）
 * @param onSave 保存回调；为 null 时不显示保存按钮
 * @param leadingIcon 输入框左侧图标
 * @param isPassword 是否为密码字段（隐藏显示）
 * @param passwordVisible 密码是否明文显示（仅 [isPassword] = true 时生效）
 * @param onPasswordToggle 密码显示切换回调
 * @param label OutlinedTextField 的 label 文案，默认与 [title] 相同
 */
@Composable
fun LabeledTextFieldSection(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    hasChanges: Boolean = false,
    onSave: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: (() -> Unit)? = null,
    label: String = title
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.lg)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.lg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = typography.weightMedium
            )

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                placeholder = { Text(placeholder, fontSize = 12.sp) }, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                leadingIcon = if (leadingIcon != null) {
                    {
                        Icon(
                            leadingIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(0.dp)
                        )
                    }
                } else null,
                trailingIcon = if (isPassword && onPasswordToggle != null) {
                    {
                        IconButton(onClick = onPasswordToggle) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "隐藏" else "显示",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                            )
                        }
                    }
                } else null,
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (hasChanges && onSave != null) {
                SaveButton(
                    enabled = hasChanges,
                    onClick = onSave
                )
            }
        }
    }
}
