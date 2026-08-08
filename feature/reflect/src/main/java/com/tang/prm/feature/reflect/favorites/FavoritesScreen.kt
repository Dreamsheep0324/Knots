@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.reflect.favorites

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Favorite
import com.tang.prm.ui.theme.*
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.animation.primitives.rememberBlinkingAlpha
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/** 终端光标闪烁周期（ms） */
private const val CURSOR_BLINK_MS = 530

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    isTabletLayout: Boolean = false,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favorites = uiState.data.favorites

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedFavoriteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selectedFavorite = favorites.find { it.id == selectedFavoriteId }
    val tabs = listOf("列表", "详情", "树状", "日志")
    val pagerState = rememberPagerState(pageCount = { tabs.size })

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (selectedTab != page) selectedTab = page
        }
    }
    LaunchedEffect(selectedTab) {
        if (pagerState.currentPage != selectedTab) {
            pagerState.animateScrollToPage(selectedTab)
        }
    }

    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }
    LaunchedEffect(favoriteIds) {
        val currentId = selectedFavoriteId
        if (currentId == null || currentId !in favoriteIds) {
            selectedFavoriteId = favorites.firstOrNull()?.id
        }
    }

    val cursorAlpha by rememberBlinkingAlpha(onDuration = CURSOR_BLINK_MS, offDuration = CURSOR_BLINK_MS)

    val dateFormat: (Long) -> String = { DateUtils.formatMonthDayDot(it) }

    CompositionLocalProvider(LocalTermColors provides rememberTermColors()) {
        Scaffold(
            topBar = {
                FavoritesTopBar(
                    selectedTab = selectedTab,
                    tabs = tabs,
                    onTabSelect = { selectedTab = it },
                    onBack = { navController.popBackStack() }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .then(if (isTabletLayout) Modifier.padding(horizontal = Dimens.tabletContentHorizontalPadding) else Modifier)
            ) {
                FavoritesPagerContent(
                    pagerState = pagerState,
                    viewModel = viewModel,
                    uiState = uiState,
                    selectedFavorite = selectedFavorite,
                    dateFormat = dateFormat,
                    onFavoriteSelect = { selectedFavoriteId = it.id },
                    onFavoriteNavigate = { fav ->
                        val route = getRouteForType(fav.sourceType, fav.sourceId)
                        if (route != null) navController.navigate(route)
                    }
                )

                FavoritesBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    cursorAlpha = cursorAlpha,
                    totalItems = favorites.size,
                    isLive = selectedTab == 3
                )
            }
        }
    }
}

// 顶部栏：标题、返回与 TabRow
@Composable
private fun FavoritesTopBar(
    selectedTab: Int,
    tabs: List<String>,
    onTabSelect: (Int) -> Unit,
    onBack: () -> Unit
) {
    val typography = LocalTypographyToken.current
    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(FavoriteGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        AppStrings.Reflect.Favorites.TITLE,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = typography.weightBold,
                        fontSize = 20.sp, // Phase3-Custom: 20sp 标题字号
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = TermText
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = TermText,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = TermActiveTab,
                    height = 2.dp
                )
            },
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { onTabSelect(index) },
                    text = {
                        val tabColor by animateColorAsState(
                            targetValue = if (selectedTab == index) TermActiveTab else TermInactiveTab,
                            animationSpec = tween(250), // Phase3-Custom: 250ms 无对应档位，保留
                            label = "tabColor$index"
                        )
                        Text(
                            title,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                            color = tabColor
                        )
                    }
                )
            }
        }
    }
}

// HorizontalPager 内容：列表/详情/树状/日志
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritesPagerContent(
    pagerState: PagerState,
    viewModel: FavoritesViewModel,
    uiState: FavoritesUiState,
    selectedFavorite: Favorite?,
    dateFormat: (Long) -> String,
    onFavoriteSelect: (Favorite) -> Unit,
    onFavoriteNavigate: (Favorite) -> Unit
) {
    val favorites = uiState.data.favorites
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    tabListItems(
                        favorites = favorites,
                        dateFormat = dateFormat,
                        selectedFavorite = selectedFavorite,
                        onFavoriteClick = onFavoriteSelect,
                        onFavoriteNavigate = onFavoriteNavigate
                    )
                }
                1 -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp)
                ) {
                    tabDetailItems(
                        favorites = favorites,
                        viewModel = viewModel,
                        uiState = uiState,
                        onFavoriteClick = onFavoriteNavigate
                    )
                }
                2 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    TabTreeContent(favorites = favorites)
                }
                3 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    TabLogContent(favorites = favorites)
                }
            }
        }
    }
}

// 底部光标输入行与状态栏
@Composable
private fun FavoritesBottomBar(
    modifier: Modifier = Modifier,
    cursorAlpha: Float,
    totalItems: Int,
    isLive: Boolean
) {
    val typography = LocalTypographyToken.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TermSeparator()

        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$ ",
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = TermText
            )
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(14.dp)
                    .background(TermTagBg.copy(alpha = cursorAlpha))
            )
        }

        TermStatusBar(
            totalItems = totalItems,
            isLive = isLive
        )
    }
}
