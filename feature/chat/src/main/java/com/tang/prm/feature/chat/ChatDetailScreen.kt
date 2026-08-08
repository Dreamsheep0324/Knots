@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.ui.components.DeleteConfirmDialog
import com.tang.prm.ui.navigation.EditChatRoute
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.ui.theme.FavoriteGold
import com.tang.prm.ui.theme.intimacyColorFor
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun ChatDetailScreen(
    eventId: Long,
    navController: NavController,
    viewModel: ChatDetailViewModel = hiltViewModel()
) {
    val typography = LocalTypographyToken.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // 订阅一次性 UI 消息（删除/收藏失败等），通过 Snackbar 反馈给用户
    LaunchedEffect(Unit) {
        viewModel.uiMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val contact = uiState.data.event?.participants?.firstOrNull()
    val intimacyColor = contact?.let { intimacyColorFor(it.intimacyScore) } ?: MaterialTheme.colorScheme.primary

    if (uiState.dialog.showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "删除对话",
            message = "确定要删除这条对话记录吗？此操作不可撤销。",
            onConfirm = { viewModel.deleteEvent(); viewModel.hideDeleteConfirm(); navController.popBackStack() },
            onDismiss = { viewModel.hideDeleteConfirm() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        contact?.name ?: "对话详情",
                        fontWeight = typography.weightSemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(EditChatRoute(eventId)) }) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            if (uiState.data.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "收藏",
                            tint = if (uiState.data.isFavorite) FavoriteGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { viewModel.showDeleteConfirm() }) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        uiState.data.event?.let { event ->
            // 直接从 UiState 读取 ViewModel 解析后的对话行，UI 不再处理业务逻辑
            val dialogueInputs = uiState.data.dialogueLines
            val dialogues = dialogueInputs.map { input ->
                DialogueLine(
                    speaker = if (input.isMe) "我" else (contact?.name ?: "对方"),
                    content = input.content,
                    isMe = input.isMe,
                    imageUri = input.imageUri
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScriptHeader(event = event, contact = contact, intimacyColor = intimacyColor)

                if (dialogues.isNotEmpty()) {
                    DialogueScriptCard(
                        dialogues = dialogues,
                        contactAvatar = contact?.avatar,
                        accentColor = intimacyColor,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    EmptyDialogueState(
                        modifier = Modifier.weight(1f),
                        accentColor = intimacyColor
                    )
                }

                event.remarks?.let { remarks ->
                    RemarksCard(remarks = remarks, accentColor = intimacyColor)
                }
            }
        } ?: run {
            if (uiState.data.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 3.dp)
                }
            }
        }
    }
}

@Composable
private fun EmptyDialogueState(
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.AutoMirrored.Filled.Chat,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.4f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "暂无对话内容",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
