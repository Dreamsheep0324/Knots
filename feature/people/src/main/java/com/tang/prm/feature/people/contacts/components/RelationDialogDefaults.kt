package com.tang.prm.feature.people.contacts.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import com.tang.prm.ui.animation.core.AnimationTokens

/**
 * 人物关系 Dialog 通用样式与常量。
 *
 * 集中放置 [outlinedTextFieldColors] 等共用样式，供 [PersonRelationDialog] 及其子组件复用。
 */
@Composable
internal fun outlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = AnimationTokens.Alpha.visible),
    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = AnimationTokens.Alpha.half),
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
)
