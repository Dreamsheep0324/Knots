@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.reflect.album

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.domain.model.AlbumPhoto
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.components.EmptyState
import com.tang.prm.ui.theme.*

@Composable
fun PhotoAlbumScreen(
    navController: NavController,
    viewModel: PhotoAlbumViewModel = hiltViewModel(),
    initialPhotoId: Long? = null,
    isTabletLayout: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val typography = LocalTypographyToken.current
    var viewMode by rememberSaveable { mutableStateOf("daily") }
    var selectedPhotoIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var allPhotos by remember { mutableStateOf<List<AlbumPhoto>>(emptyList()) }
    var showFilterDialog by rememberSaveable { mutableStateOf(false) }
    var initialPhotoHandled by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isWaitingForPhoto = initialPhotoId != null && !initialPhotoHandled
    val hasActiveFilter = uiState.filter.selectedContactId != null || uiState.filter.filterSourceType != null

    CollectPhotoAlbumEvents(viewModel, snackbarHostState)

    Scaffold(
        topBar = {
            PhotoAlbumTopBar(
                isWaitingForPhoto = isWaitingForPhoto,
                hasActiveFilter = hasActiveFilter,
                onBack = { navController.popBackStack() },
                onShowFilter = { showFilterDialog = true },
                onClearFilters = { viewModel.clearFilters() }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        when {
            isWaitingForPhoto && uiState.data.photos.isEmpty() -> PhotoAlbumLoadingBox(padding)
            uiState.data.isLoading -> PhotoAlbumLoadingBox(padding)
            uiState.data.totalPhotoCount == 0 -> EmptyState(
                icon = Icons.Default.PhotoLibrary,
                title = AppStrings.Reflect.Album.EMPTY_TITLE,
                description = AppStrings.Reflect.Album.EMPTY_DESC,
                modifier = Modifier.padding(padding)
            )
            else -> PhotoAlbumContent(
                uiState = uiState,
                viewMode = viewMode,
                isTabletLayout = isTabletLayout,
                padding = padding,
                onViewModeChange = { viewMode = it },
                onPhotoClick = { photos, index ->
                    allPhotos = photos
                    selectedPhotoIndex = index
                }
            )
        }
    }

    LaunchedEffect(uiState.data.photos.isNotEmpty(), initialPhotoId) {
        if (initialPhotoId != null && !initialPhotoHandled && uiState.data.photos.isNotEmpty()) {
            val index = uiState.data.photos.indexOfFirst { it.stableId == initialPhotoId }
            if (index >= 0) {
                allPhotos = uiState.data.photos
                selectedPhotoIndex = index
            }
            initialPhotoHandled = true
        }
    }

    if (showFilterDialog) {
        PhotoFilterDialog(
            contacts = uiState.data.allContacts,
            selectedContactId = uiState.filter.selectedContactId,
            filterSourceType = uiState.filter.filterSourceType,
            onContactSelect = { viewModel.filterByContact(it) },
            onSourceTypeSelect = { viewModel.filterBySourceType(it) },
            onDismiss = { showFilterDialog = false }
        )
    }

    selectedPhotoIndex?.let { index ->
        SwipeablePhotoViewerDialog(
            photos = allPhotos,
            initialIndex = index,
            onDismiss = { selectedPhotoIndex = null },
            onToggleFavorite = { photo -> viewModel.toggleFavorite(photo) },
            favoritePhotoIds = uiState.data.favoritePhotoIds
        )
    }
}

// 顶部栏：标题、返回、筛选与清除
@Composable
private fun PhotoAlbumTopBar(
    isWaitingForPhoto: Boolean,
    hasActiveFilter: Boolean,
    onBack: () -> Unit,
    onShowFilter: () -> Unit,
    onClearFilters: () -> Unit
) {
    val typography = LocalTypographyToken.current
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SignalSky)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    AppStrings.Reflect.Album.TITLE,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = typography.weightBold,
                    fontSize = 20.sp, // Phase3-Custom: 20sp 标题字号
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
        },
        actions = {
            if (!isWaitingForPhoto) {
                IconButton(onClick = onShowFilter) {
                    Icon(Icons.Default.FilterList, contentDescription = "筛选")
                }
                if (hasActiveFilter) {
                    TextButton(onClick = onClearFilters) {
                        Text(AppStrings.Reflect.Common.CLEAR)
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

// 加载态圆形指示器
@Composable
private fun PhotoAlbumLoadingBox(padding: PaddingValues) {
    Box(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = SignalPurple)
    }
}

// 主内容区：统计、过滤标签与照片视图
@Composable
private fun PhotoAlbumContent(
    uiState: PhotoAlbumUiState,
    viewMode: String,
    isTabletLayout: Boolean,
    padding: PaddingValues,
    onViewModeChange: (String) -> Unit,
    onPhotoClick: (List<AlbumPhoto>, Int) -> Unit
) {
    val groupedPhotos = remember(uiState.data.photos, viewMode) {
        when (viewMode) {
            "daily" -> groupPhotosByDate(uiState.data.photos)
            "event" -> groupPhotosBySource(uiState.data.photos)
            "grid" -> emptyList()
            else -> groupPhotosByDate(uiState.data.photos)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(MaterialTheme.colorScheme.surface)
            .then(if (isTabletLayout) Modifier.padding(horizontal = Dimens.tabletContentHorizontalPadding) else Modifier)
    ) {
        PhotoStatsSection(
            photoCount = uiState.data.totalPhotoCount,
            contactCount = uiState.data.totalContactCount,
            locationCount = uiState.data.totalLocationCount,
            isTabletLayout = isTabletLayout
        )

        FilterTabsSection(
            viewMode = viewMode,
            onViewModeChange = onViewModeChange
        )

        if (uiState.data.photos.isEmpty()) {
            EmptyState(
                icon = Icons.Default.PhotoLibrary,
                title = AppStrings.Reflect.Album.EMPTY_FILTERED
            )
        } else if (viewMode == "grid") {
            PhotoGridView(
                photos = uiState.data.photos,
                onPhotoClick = { index -> onPhotoClick(uiState.data.photos, index) },
                isTabletLayout = isTabletLayout
            )
        } else {
            when (viewMode) {
                "daily" -> DailyPhotoView(
                    groups = groupedPhotos,
                    onPhotoClick = onPhotoClick,
                    isTabletLayout = isTabletLayout
                )
                "event" -> EventPhotoView(
                    groups = groupedPhotos,
                    onPhotoClick = onPhotoClick,
                    isTabletLayout = isTabletLayout
                )
            }
        }
    }
}

/** 订阅 [PhotoAlbumViewModel.events] 并在失败事件时显示 Snackbar。 */
@Composable
private fun CollectPhotoAlbumEvents(
    viewModel: PhotoAlbumViewModel,
    snackbarHostState: SnackbarHostState
) {
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                PhotoAlbumEvent.FavoriteToggleFailed ->
                    snackbarHostState.showSnackbar(AppStrings.Reflect.Album.FAVORITE_TOGGLE_FAILED)
            }
        }
    }
}
