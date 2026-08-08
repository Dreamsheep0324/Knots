package com.tang.prm.feature.subscription.subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.components.SearchBar
import com.tang.prm.ui.navigation.AddSubscriptionRoute
import com.tang.prm.ui.navigation.SubscriptionDetailRoute
import com.tang.prm.ui.navigation.SubscriptionStatsRoute
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionsScreen(
    navController: NavHostController,
    viewModel: SubscriptionsViewModel = hiltViewModel()
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(shapes.full)
                                .background(SignalSky)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            AppStrings.Subscription.Screen.TITLE,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = typography.weightBold,
                            fontSize = typography.h3.fontSize,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.Subscription.Screen.BACK, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(AddSubscriptionRoute) }) {
                        Icon(Icons.Default.Add, contentDescription = AppStrings.Subscription.Screen.ADD, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            SearchBar(
                query = searchState.query,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.paddingPage),
                placeholder = AppStrings.Subscription.Screen.SEARCH_PLACEHOLDER
            )

            Spacer(modifier = Modifier.height(6.dp))

            val stats = dataState.stats
            if (stats != null) {
                StatsSummaryCard(
                    monthlyTotal = stats.monthlyTotal,
                    yearlyTotal = stats.yearlyTotal,
                    expiringSoonCount = stats.expiringSoon.size,
                    activeCount = stats.activeCount,
                    onViewStats = { navController.navigate(SubscriptionStatsRoute) },
                    modifier = Modifier.padding(horizontal = Dimens.paddingPage)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            FilterTabs(
                selectedTab = dataState.selectedTab,
                onTabSelected = viewModel::onTabSelected,
                modifier = Modifier.padding(horizontal = Dimens.paddingPage)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (dataState.groupedByCategory.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shapes.full),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            AppStrings.Subscription.Screen.EMPTY_TITLE,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = typography.weightBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            AppStrings.Subscription.Screen.EMPTY_HINT,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    dataState.groupedByCategory.forEach { (category, subscriptions) ->
                        item(key = "group_$category") {
                            CategoryGroupCard(
                                category = category,
                                subscriptions = subscriptions,
                                onItemClick = { sub ->
                                    navController.navigate(SubscriptionDetailRoute(sub.id))
                                }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(100.dp).navigationBarsPadding()) }
                }
            }
        }
    }
}
