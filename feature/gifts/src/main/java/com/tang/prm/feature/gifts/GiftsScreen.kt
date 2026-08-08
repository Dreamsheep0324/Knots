@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.gifts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.components.EmptyState
import com.tang.prm.ui.navigation.AddGiftRoute
import com.tang.prm.ui.navigation.GiftDetailRoute
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ═══════════════════════════════════════════════════════════════
//  RETRO CASSETTE TAPE LIBRARY — 复古录音磁带库
//  浅色模式 · 真实复古录音磁带外观
// ═══════════════════════════════════════════════════════════════

// ── 软件整体配色系统（与HomeScreen/Theme统一）──

// ── 礼物分类 ──

// ═══════════════════════════════════════════════════════════════
//  MAIN SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun GiftsScreen(
    navController: NavController,
    viewModel: GiftsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val typography = LocalTypographyToken.current
    var showFilterDialog by remember { mutableStateOf(false) }

    val sentCount = uiState.data.allGifts.count { it.isSent }
    val receivedCount = uiState.data.allGifts.count { !it.isSent }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SignalElectric)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            AppStrings.Gift.Screen.TITLE,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = typography.weightBold,
                            fontSize = typography.h3.fontSize,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.Gift.Detail.BACK, tint = OnSurface, modifier = Modifier.size(22.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(AddGiftRoute) }) {
                        Icon(Icons.Default.Add, contentDescription = AppStrings.Gift.Screen.ADD_TAPE, tint = OnSurface, modifier = Modifier.size(22.dp))
                    }
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = AppStrings.Gift.Screen.FILTER, tint = OnSurface, modifier = Modifier.size(22.dp))
                    }
                    if (uiState.data.selectedContactId != null) {
                        TextButton(onClick = { viewModel.clearContactFilter() }) {
                            Text(
                                AppStrings.Gift.Screen.CLEAR,
                                color = SignalElectric,
                                fontSize = Dimens.fontSizeSubtitle,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = { },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface)
        ) {
            RetroControlPanel(
                totalCount = uiState.data.allGifts.size,
                sentCount = sentCount,
                receivedCount = receivedCount,
                typeBreakdown = uiState.data.allGifts.groupBy { it.giftType.name }.mapValues { it.value.size }
            )

            TypeFilterStrip(
                gifts = uiState.data.allGifts,
                selectedType = uiState.data.selectedGiftType,
                onTypeSelect = { viewModel.updateGiftTypeFilter(it) }
            )

            if (uiState.data.displayList.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.CardGiftcard,
                    title = AppStrings.Gift.Empty.TITLE,
                    actionLabel = AppStrings.Gift.Empty.ACTION,
                    onAction = { navController.navigate(AddGiftRoute) }
                )
            } else {
                CassetteTapeRack(
                    gifts = uiState.data.displayList,
                    onTapeClick = { gift ->
                        navController.navigate(GiftDetailRoute(gift.id))
                    }
                )
            }
        }
    }

    if (showFilterDialog) {
        GiftFilterDialog(
            contacts = uiState.data.availableContacts,
            selectedContactId = uiState.data.selectedContactId,
            onContactSelect = { viewModel.filterByContact(it) },
            onDismiss = { showFilterDialog = false }
        )
    }
}
