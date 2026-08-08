@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.reflect.footprints

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ViewTimeline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.ui.components.EmptyState
import com.tang.prm.ui.navigation.EventDetailRoute
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalElectric
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun FootprintsScreen(
    navController: NavController,
    isTabletLayout: Boolean = false,
    viewModel: FootprintsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val typography = LocalTypographyToken.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SignalGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "足迹",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = typography.weightBold,
                            fontSize = 20.sp, // Phase3-Custom: 20sp 标题字号
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = TextGray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleView() }) {
                        Icon(
                            imageVector = if (uiState.filter.isTimelineView) Icons.Default.ViewTimeline else Icons.AutoMirrored.Filled.List,
                            contentDescription = if (uiState.filter.isTimelineView) "切换列表视图" else "切换时间轴视图",
                            tint = SignalElectric
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SignalGreen)
            }
        } else if (uiState.data.totalFootprintCount == 0) {
            EmptyState(
                icon = Icons.Default.Place,
                title = "还没有足迹",
                description = "记录事件后会自动生成足迹",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.surface)
                    .then(if (isTabletLayout) Modifier.padding(horizontal = Dimens.tabletContentHorizontalPadding) else Modifier),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                item(key = "stats") {
                    StatsRow(
                        footprintCount = uiState.data.totalFootprintCount,
                        cityCount = uiState.data.totalCityCount,
                        contactCount = uiState.data.totalContactCount
                    )
                }

                item(key = "yearTabs") {
                    YearTabs(
                        availableYears = uiState.data.availableYears,
                        selectedYear = uiState.filter.selectedYear,
                        totalCount = uiState.data.totalFootprintCount,
                        totalFootprintsByYear = uiState.data.totalFootprintsByYear,
                        onYearSelect = { viewModel.selectYear(it) }
                    )
                }

                // hero 卡片与列表项同分支，避免筛选导致 footprints 为空时 hero 静默消失
                if (uiState.data.footprints.isNotEmpty()) {
                    item(key = "hero") {
                        val latest = uiState.data.footprints.first()
                        val heroLabel = uiState.filter.selectedYear?.let { "${it}年足迹" } ?: "最新足迹"
                        HeroCard(
                            footprint = latest,
                            eventTypes = uiState.data.eventTypes,
                            label = heroLabel,
                            onClick = { navController.navigate(EventDetailRoute(latest.id)) }
                        )
                    }

                    if (uiState.filter.isTimelineView) {
                        timelineItems(uiState.data.footprints, uiState.data.eventTypes) { navController.navigate(EventDetailRoute(it.id)) }
                    } else {
                        listItems(uiState.data.footprints, uiState.data.eventTypes) { navController.navigate(EventDetailRoute(it.id)) }
                    }
                } else {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.Default.Place,
                            title = "没有符合条件的足迹"
                        )
                    }
                }
            }
        }
    }
}
