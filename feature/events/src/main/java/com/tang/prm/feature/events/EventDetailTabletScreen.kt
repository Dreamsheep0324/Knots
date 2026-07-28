@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.feature.events.tablet.TabletHeroLeft
import com.tang.prm.feature.events.tablet.TabletInfoRight
import com.tang.prm.ui.components.DeleteConfirmDialog
import com.tang.prm.ui.navigation.ContactDetailRoute
import com.tang.prm.ui.navigation.EditEventRoute

// ═══════════════════════════════════════════════════════════════
// 平板事件详情 — 方案A 杂志式
// Hero 区与信息侧栏组件拆分至 tablet/ 子目录（PR3 #4）
// ═══════════════════════════════════════════════════════════════

@Composable
fun EventDetailTabletScreen(
    eventId: Long,
    navController: NavController,
    viewModel: EventDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedPhotoIndex by remember { mutableStateOf<Int?>(null) }
    var showRemarkDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // 删除事件结果订阅：成功时 popBackStack，失败时显示 Snackbar（P0 #2 修复：删除竞态）
    LaunchedEffect(Unit) {
        viewModel.deleteResult.collect { result ->
            showDeleteDialog = false
            when (result) {
                DeleteEventResult.Success -> navController.popBackStack()
                is DeleteEventResult.Failure -> snackbarHostState.showSnackbar("删除失败，请稍后重试")
            }
        }
    }

    LaunchedEffect(uiState.dialog.isRemarkSaved) {
        if (uiState.dialog.isRemarkSaved) {
            showRemarkDialog = false
            viewModel.consumeRemarkSaved()
        }
    }

    if (showRemarkDialog) {
        RemarkInputDialog(
            existingRemark = uiState.data.event?.remarks ?: "",
            onDismiss = { showRemarkDialog = false },
            onConfirm = { viewModel.updateRemarks(it) }
        )
    }

    if (showDeleteDialog) {
        DeleteConfirmDialog(
            title = "删除事件",
            message = "确定要删除这个事件吗？此操作不可撤销。",
            onConfirm = { viewModel.deleteEvent() },
            onDismiss = { showDeleteDialog = false }
        )
    }

    val event = uiState.data.event
    if (event == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.data.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 3.dp)
            } else {
                EventNotFoundState(onBack = { navController.popBackStack() })
            }
        }
        return
    }

    selectedPhotoIndex?.let { index ->
        PhotoPreviewDialog(
            photos = event.photos,
            initialIndex = index,
            onDismiss = { selectedPhotoIndex = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.fillMaxSize()) {
            // ── 左侧 Hero 区 (56%) ──
            TabletHeroLeft(
                event = event,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(EditEventRoute(eventId)) },
                onDelete = { showDeleteDialog = true },
                onPhotoClick = { selectedPhotoIndex = it },
                modifier = Modifier.weight(0.56f).fillMaxHeight()
            )

            // ── 右侧信息侧栏 (44%) ──
            TabletInfoRight(
                event = event,
                isFavorite = uiState.data.isFavorite,
                onRemarkEdit = { showRemarkDialog = true },
                onShareClick = { shareEvent(context, event) },
                onFavoriteClick = { viewModel.toggleFavorite() },
                onParticipantClick = { contact -> navController.navigate(ContactDetailRoute(contact.id)) },
                modifier = Modifier.weight(0.44f).fillMaxHeight()
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
