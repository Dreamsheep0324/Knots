@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.chat

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.feature.chat.tablet.ChatTabletDimens
import com.tang.prm.feature.chat.tablet.CharacterPane
import com.tang.prm.feature.chat.tablet.ConversationListPane
import com.tang.prm.feature.chat.tablet.ScriptStagePane
import com.tang.prm.ui.components.DeleteConfirmDialog
import com.tang.prm.ui.navigation.AddChatRoute
import com.tang.prm.ui.navigation.EditChatRoute
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import kotlinx.coroutines.flow.collectLatest

// ═══════════════════════════════════════════════════════════════
// 平板对话主界面 — 方案A 剧本剧场 Script Theatre
// ═══════════════════════════════════════════════════════════════
// 设计语言：
// - 三栏布局：左对话列表 + 中央剧本舞台 + 右角色信息
// - 衬线大字标题 + eyebrow 小标签 + 暖色调气泡
// - 子组件拆分至 tablet/ 子目录（ConversationListPane / ScriptStagePane / CharacterPane）
// - 对话气泡与手机端共用 components/DialogueBubble（#8 DRY）
// ═══════════════════════════════════════════════════════════════

@Composable
fun ChatTabletScreen(
    navController: NavController,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val searchQuery = searchState.query
    var selectedId by remember { mutableStateOf<Long?>(null) }

    // 过滤已下沉至 ViewModel（防抖 + combine），UI 仅消费 filteredConversations
    val filteredConversations = uiState.data.filteredConversations

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // ── 左栏：对话列表 ──
        ConversationListPane(
            conversations = filteredConversations,
            totalCount = uiState.data.conversations.size,
            // 与 #14/#30 对齐：按 contactId 标识联系人，避免同名联系人被错误合并少计
            contactCount = uiState.data.conversations.map { it.contactId }.distinct().size,
            searchQuery = searchQuery,
            onQueryChange = viewModel::onSearchQueryChange,
            selectedId = selectedId,
            onConversationClick = { selectedId = it },
            onAddClick = { navController.navigate(AddChatRoute()) },
            modifier = Modifier.width(ChatTabletDimens.LeftPaneWidth).fillMaxHeight()
        )

        // ── 中央 + 右栏 ──
        // 使用 AnimatedContent 复用 NavHost 级别动效（fadeIn + scaleIn(0.96f)），
        // 让对话列表→详情的切换与人物界面跳转保持一致的视觉过渡
        val currentId = selectedId
        AnimatedContent(
            targetState = currentId,
            transitionSpec = {
                // 复用 navTransitions 的详情页动效参数
                // Phase3-Custom: 450ms 非标准时长档位（fast=300, medium=500）
                (fadeIn(tween(450, delayMillis = 50, easing = motion.easingStandard)) + // Phase3-Custom: 45ms 无对应档位，保留
                    scaleIn(
                        animationSpec = tween(450, delayMillis = 50, easing = motion.easingStandard), // Phase3-Custom: 45ms 无对应档位，保留
                        initialScale = 0.96f
                    )) togetherWith
                    // Phase3-Custom: 200ms 非标准时长档位（fast=300, instant=150）
                    (fadeOut(tween(200)) + // Phase3-Custom: 20ms 无对应档位，保留
                        scaleOut(
                            animationSpec = tween(200), // Phase3-Custom: 20ms 无对应档位，保留
                            targetScale = 0.96f
                        ))
            },
            modifier = Modifier.weight(1f).fillMaxHeight(),
            label = "chatDetailSwitch"
        ) { id ->
            if (id != null) {
                // 复用同一 ViewModel 实例：依赖 setEventId 切换内部 _eventIdFlow 触发 flatMapLatest 重新订阅，
                // 避免按 id 创建独立 ViewModel 实例导致内存累积（原 key="chatDetail_$id" 会使实例无限增长）
                val detailViewModel: ChatDetailViewModel = hiltViewModel()
                val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(id) { detailViewModel.setEventId(id) }

                // 订阅一次性 UI 消息（删除/收藏失败等），通过 Snackbar 反馈给用户
                val tabletSnackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(Unit) {
                    detailViewModel.uiMessage.collectLatest { message ->
                        tabletSnackbarHostState.showSnackbar(message)
                    }
                }

                var showDeleteDialog by remember { mutableStateOf(false) }
                if (showDeleteDialog) {
                    DeleteConfirmDialog(
                        title = "删除对话",
                        message = "确定要删除这条对话记录吗？此操作不可撤销。",
                        onConfirm = {
                            detailViewModel.deleteEvent()
                            selectedId = null
                            showDeleteDialog = false
                        },
                        onDismiss = { showDeleteDialog = false }
                    )
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    // 中央：剧本舞台
                    ScriptStagePane(
                        uiState = detailState,
                        onEdit = { navController.navigate(EditChatRoute(id)) },
                        onToggleFavorite = { detailViewModel.toggleFavorite() },
                        onDelete = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )

                    // 右栏：角色信息
                    CharacterPane(
                        uiState = detailState,
                        conversations = uiState.data.conversations,
                        modifier = Modifier.width(ChatTabletDimens.RightPaneWidth).fillMaxHeight()
                    )
                }

                // Snackbar 浮层覆盖在中央+右栏之上
                Box(modifier = Modifier.fillMaxSize()) {
                    SnackbarHost(
                        hostState = tabletSnackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            } else {
                // 空状态
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, shapes.full),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "选择对话查看剧本",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = typography.weightBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "从左侧列表选择一段对话",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
