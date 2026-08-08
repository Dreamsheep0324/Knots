package com.tang.prm.ui.navigation

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tang.prm.feature.profile.UpdateCheckState
import com.tang.prm.feature.profile.UpdateViewModel
import com.tang.prm.feature.chat.navigation.chatGraph
import com.tang.prm.feature.circle.navigation.circleGraph
import com.tang.prm.feature.divination.navigation.divinationGraph
import com.tang.prm.feature.events.navigation.eventsGraph
import com.tang.prm.feature.gifts.navigation.giftsGraph
import com.tang.prm.feature.graph.GraphPreviewCard
import com.tang.prm.feature.graph.navigation.graphGraph
import com.tang.prm.feature.home.navigation.homeGraph
import com.tang.prm.feature.people.navigation.peopleGraph
import com.tang.prm.feature.profile.navigation.profileGraph
import com.tang.prm.feature.recipes.navigation.recipesGraph
import com.tang.prm.feature.reflect.navigation.reflectGraph
import com.tang.prm.feature.remember.navigation.rememberGraph
import com.tang.prm.feature.subscription.navigation.subscriptionGraph
import com.tang.prm.ui.components.GlassBottomBar
import com.tang.prm.ui.components.GlassSideBar
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.model.AppStrings

@Composable
fun TangNavHost(
    tabletModeEnabled: Boolean = false,
    navController: NavHostController = rememberNavController(),
    updateViewModel: UpdateViewModel = hiltViewModel()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    val bottomRoutes = bottomNavItems.map { it.route }.toSet()

    var overlayVisible by remember { mutableStateOf(false) }

    val motion = LocalMotionToken.current
    val transitions = remember(bottomRoutes, motion) { navTransitions(bottomRoutes, motion) }

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isTabletLayout = tabletModeEnabled && configuration.screenWidthDp >= 600

    UpdateCheckHost(context = context, updateViewModel = updateViewModel)

    val navigateTo: (Any) -> Unit = { routeObject ->
        navController.navigate(routeObject) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (isTabletLayout) {
        Row(modifier = Modifier.fillMaxSize()) {
            // 侧边栏使用水平展开/收起动画，避免详情页时瞬间消失的割裂感
            AnimatedVisibility(
                visible = showBottomBar && !overlayVisible,
                enter = expandHorizontally(
                    animationSpec = tween(280, easing = motion.easingStandard) // Phase3-Custom: 280ms 无对应档位，保留
                ) + fadeIn(tween(220, easing = motion.easingStandard)), // Phase3-Custom: 220ms 无对应档位，保留
                exit = shrinkHorizontally(
                    animationSpec = tween(280, easing = motion.easingStandard) // Phase3-Custom: 280ms 无对应档位，保留
                ) + fadeOut(tween(180, easing = motion.easingStandard)) // Phase3-Custom: 180ms 无对应档位，保留
            ) {
                GlassSideBar(
                    items = bottomNavItems,
                    currentDestination = currentDestination,
                    onNavigate = navigateTo,
                    onSettingsClick = { navController.navigate(SettingsRoute) }
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                TangNavHostContent(
                    navController = navController,
                    transitions = transitions,
                    isTabletLayout = isTabletLayout,
                    onOverlayVisibleChange = { overlayVisible = it }
                )
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            TangNavHostContent(
                navController = navController,
                transitions = transitions,
                isTabletLayout = isTabletLayout,
                onOverlayVisibleChange = { overlayVisible = it }
            )

            if (showBottomBar && !overlayVisible) {
                GlassBottomBar(
                    items = bottomNavItems,
                    currentDestination = currentDestination,
                    onNavigate = navigateTo,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

/**
 * 更新检查宿主：启动时检查更新 + 弹出更新对话框。
 *
 * A-1 拆分：从 TangNavHost God Composable 中提取，职责单一化。
 */
@Composable
private fun UpdateCheckHost(
    context: android.content.Context,
    updateViewModel: UpdateViewModel
) {
    val uriHandler = LocalUriHandler.current
    val updateState by updateViewModel.updateState.collectAsStateWithLifecycle()
    val typography = LocalTypographyToken.current

    LaunchedEffect(Unit) {
        val currentVersion = runCatching {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")

        updateViewModel.checkForUpdate(currentVersion)
    }

    val hasUpdate = updateState as? UpdateCheckState.HasUpdate ?: return

    AlertDialog(
        onDismissRequest = { updateViewModel.resetState() },
        containerColor = DialogDefaults.containerColor,
        icon = {
            Icon(
                Icons.Outlined.SystemUpdateAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                AppStrings.App.UpdateDialog.TITLE,
                fontWeight = typography.weightBold,
                fontSize = 18.sp // Phase3-Custom: 18sp 标题字号
            )
        },
        text = {
            Text(
                AppStrings.App.UpdateDialog.MESSAGE_TEMPLATE.format(hasUpdate.update.latestVersion),
                fontSize = 14.sp, // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val url = hasUpdate.update.releaseUrl
                updateViewModel.resetState()
                try {
                    uriHandler.openUri(url)
                } catch (e: Exception) {
                    Log.w("TangNavHost", "打开更新链接失败: $url", e)
                }
            }) {
                Text(AppStrings.App.UpdateDialog.CONFIRM, fontWeight = typography.weightSemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = { updateViewModel.resetState() }) {
                Text(AppStrings.App.UpdateDialog.DISMISS)
            }
        }
    )
}

/**
 * NavHost 内容容器：统一 NavHost 配置 + 图谱注册。
 *
 * A-1 拆分 + Q-2 消除重复：平板/手机共用的 NavHost 配置和 13 个图谱注册
 * 统一在此处，消除原 TangNavHost 中 ~30 行重复代码。
 */
@Composable
private fun TangNavHostContent(
    navController: NavHostController,
    transitions: NavTransitions,
    isTabletLayout: Boolean,
    onOverlayVisibleChange: (Boolean) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = Modifier.fillMaxSize(),
        enterTransition = transitions.enterTransition,
        exitTransition = transitions.exitTransition,
        popEnterTransition = transitions.enterTransition,
        popExitTransition = transitions.exitTransition
    ) {
        tangGraphs(navController, isTabletLayout, onOverlayVisibleChange)
    }
}

/**
 * 统一注册所有 feature 图谱。
 *
 * Q-2 消除重复：原平板/手机各注册 13 个图谱（~30 行重复），
 * 现统一在此处注册，isTabletLayout 参数决定平板/手机差异。
 */
private fun NavGraphBuilder.tangGraphs(
    navController: NavHostController,
    isTabletLayout: Boolean,
    onOverlayVisibleChange: (Boolean) -> Unit
) {
    homeGraph(
        navController = navController,
        isTabletLayout = isTabletLayout,
        // #1 修复：通过 Composable lambda 注入 GraphPreviewCard，
        // 解除 :feature:home 对 :feature:graph 的直接依赖
        forceGraphPreview = { onContactClick ->
            GraphPreviewCard(onContactClick = onContactClick)
        }
    )
    giftsGraph(navController)
    reflectGraph(navController, isTabletLayout)
    circleGraph(navController)
    divinationGraph(navController)
    subscriptionGraph(navController)
    peopleGraph(navController, onOverlayVisibleChange, isTabletLayout)
    rememberGraph(navController, isTabletLayout)
    profileGraph(navController)
    eventsGraph(navController, isTabletLayout)
    chatGraph(navController, isTabletLayout)
    recipesGraph(navController)
    graphGraph(navController)
}
