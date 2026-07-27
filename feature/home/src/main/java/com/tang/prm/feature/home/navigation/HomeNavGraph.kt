package com.tang.prm.feature.home.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.tang.prm.feature.home.HomeScreen
import com.tang.prm.ui.navigation.HomeRoute

/**
 * 首页导航图。
 *
 * @param forceGraphPreview 力导向图预览 Composable，由 `:app` 注入以避免 `:feature:home` 直接依赖
 *   `:feature:graph`（架构 #1 修复）。null 时回退到 OrbitalCalendar。
 */
fun NavGraphBuilder.homeGraph(
    navController: NavHostController,
    isTabletLayout: Boolean = false,
    forceGraphPreview: (@Composable (onContactClick: (Long) -> Unit) -> Unit)? = null
) {
    composable<HomeRoute> {
        HomeScreen(
            navController = navController,
            isTabletLayout = isTabletLayout,
            forceGraphPreview = forceGraphPreview
        )
    }
}
