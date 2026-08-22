@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.gifts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.domain.model.DomainFallbacks
import com.tang.prm.ui.strings.AppStrings
import com.tang.prm.domain.model.GiftType
import com.tang.prm.domain.usecase.GiftRecord
import com.tang.prm.ui.components.DeleteConfirmDialog
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ═══════════════════════════════════════════════════════════════
//  CASSETTE TAPE DETAIL — 简洁现代化详情页
//  与列表页风格统一：浅色卡片 + 卷轴 + 清晰信息层级
// ═══════════════════════════════════════════════════════════════

@Composable
fun GiftDetailScreen(
    navController: NavController,
    giftId: Long,
    viewModel: GiftsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val typography = LocalTypographyToken.current
    val gift by viewModel.getGiftFlow(giftId).collectAsStateWithLifecycle(initialValue = null)
    val giftRecord = remember(gift, uiState.data.availableContacts) {
        gift?.let { g ->
            val contact = uiState.data.availableContacts.find { it.id == g.contactId }
            GiftRecord(gift = g, contactName = contact?.name ?: DomainFallbacks.UNKNOWN_CONTACT, contactAvatar = contact?.avatar)
        }
    }
    var selectedPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val giftTypeData: GiftType = remember(giftRecord) {
        giftRecord?.giftType ?: GiftType.OTHER
    }

    if (showDeleteDialog) {
        DeleteConfirmDialog(
            title = AppStrings.Gift.Dialog.DELETE_TITLE,
            message = AppStrings.Gift.Dialog.DELETE_MESSAGE,
            onConfirm = { giftRecord?.let { viewModel.deleteGift(it.id); navController.popBackStack() } },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        AppStrings.Gift.Detail.TITLE,
                        fontWeight = typography.weightMedium,
                        fontSize = 17.sp, color = OnSurface, // Phase3-Custom: 17sp 非标准字号档位
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.Gift.Detail.BACK, tint = OnSurface)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(com.tang.prm.ui.navigation.EditGiftRoute(giftId))
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = AppStrings.Gift.Detail.EDIT, tint = OnSurface, modifier = Modifier.size(22.dp))
                    }
                    val isFavorite = uiState.data.favoriteGiftIds.contains(giftId)
                    IconButton(onClick = { giftRecord?.let { viewModel.toggleFavorite(it.id, it.giftName, it.contactName) } }) {
                        Icon(
                            if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = AppStrings.Gift.Detail.FAVORITE,
                            tint = if (isFavorite) FavoriteGold else TextGray,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = AppStrings.Gift.Detail.DELETE, tint = SignalCoral, modifier = Modifier.size(22.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        if (giftRecord == null || giftTypeData == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TextGray)
            }
        } else {
            ModernDetailContent(
                gift = giftRecord,
                giftTypeData = giftTypeData,
                modifier = Modifier.padding(padding),
                onPhotoClick = { selectedPhotoUri = it }
            )
        }
    }

    selectedPhotoUri?.let { uri ->
        PhotoViewerDialog(photoUri = uri, onDismiss = { selectedPhotoUri = null })
    }
}
