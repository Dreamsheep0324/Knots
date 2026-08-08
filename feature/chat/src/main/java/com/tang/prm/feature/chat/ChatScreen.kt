@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.chat

import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.components.SearchBar
import com.tang.prm.ui.components.SegmentedOption
import com.tang.prm.ui.components.SegmentedToggleButton
import com.tang.prm.ui.navigation.AddChatRoute
import com.tang.prm.ui.navigation.ChatDetailRoute
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.domain.usecase.ConversationItem
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun ChatScreen(
    navController: NavController,
    isTabletLayout: Boolean = false,
    viewModel: ChatViewModel = hiltViewModel()
) {
    if (isTabletLayout) {
        ChatTabletScreen(navController = navController, viewModel = viewModel)
        return
    }

    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val searchQuery = searchState.query
    var isGrouped by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TopAppBar(
            title = { Text("对话", fontWeight = typography.weightBold, style = MaterialTheme.typography.headlineSmall) },
            actions = {
                // 列表/分组视图切换 — 使用共享 SegmentedToggleButton 统一视觉与可访问性（#13）
                SegmentedToggleButton(
                    options = listOf(
                        SegmentedOption(key = false, icon = Icons.AutoMirrored.Filled.ViewList, label = "列表"),
                        SegmentedOption(key = true, icon = Icons.AutoMirrored.Filled.Sort, label = "分组")
                    ),
                    selectedKey = isGrouped,
                    onSelectionChange = { isGrouped = it }
                )
                IconButton(onClick = { navController.navigate(AddChatRoute()) }) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shapes.full),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "新建对话",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        SearchBar(
            query = searchQuery,
            onQueryChange = viewModel::onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = "搜索对话..."
        )

        Spacer(modifier = Modifier.height(6.dp))

        // 过滤已下沉至 ViewModel（防抖 + combine），UI 仅消费 filteredConversations
        val filteredConversations = uiState.data.filteredConversations

        if (filteredConversations.isEmpty() && !uiState.data.isLoading) {
            ChatEmptyState()
        } else if (isGrouped) {
            // 按 contactId 分组以避免同名联系人被错误合并；contactId 为 null 时单独成组
            ChatGroupedList(
                grouped = filteredConversations.groupBy { it.contactId },
                onConversationClick = { navController.navigate(ChatDetailRoute(it)) }
            )
        } else {
            ChatFlatList(
                conversations = filteredConversations,
                onConversationClick = { navController.navigate(ChatDetailRoute(it)) }
            )
        }
    }
}

@Composable
private fun ChatEmptyState() {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shapes.full),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(60.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "暂无对话记录",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = typography.weightBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "开始和联系人聊天吧",
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray
            )
        }
    }
}

@Composable
private fun ChatGroupedList(
    grouped: Map<Long?, List<ConversationItem>>,
    onConversationClick: (Long) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        grouped.forEach { (_, conversations) ->
            val groupLabel = conversations.firstOrNull()?.contactName ?: "独立对话"
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 6.dp)
                ) {
                    ContactAvatar(
                        avatar = conversations.firstOrNull()?.avatar,
                        name = groupLabel,
                        size = 28.dp
                    )
                    Text(
                        text = groupLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = typography.weightBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = shapes.xs,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint)
                    ) {
                        Text(
                            text = "${conversations.size}条",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = typography.weightSemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            fontSize = Dimens.fontSizeMicro
                        )
                    }
                }
            }
            items(conversations, key = { it.eventId }) { conversation ->
                ConversationListItem(
                    conversation = conversation,
                    showAvatar = false,
                    onClick = { onConversationClick(conversation.eventId) }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(ChatListDimens.BottomSpacing).navigationBarsPadding()) }
    }
}

@Composable
private fun ChatFlatList(
    conversations: List<ConversationItem>,
    onConversationClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(conversations, key = { it.eventId }) { conversation ->
            ConversationListItem(
                conversation = conversation,
                showAvatar = true,
                onClick = { onConversationClick(conversation.eventId) }
            )
        }
        item { Spacer(modifier = Modifier.height(ChatListDimens.BottomSpacing).navigationBarsPadding()) }
    }
}
