package com.tang.prm.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.navigation.NavBackStackEntry
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut

/**
 * 构建导航转场配置。
 *
 * Q-1 优化：原 4 个 lambda 中 enter==popEnter、exit==popExit 完全相同，
 * 合并为 2 个（enter/exit），popEnter/popExit 在 NavHost 处直接复用 enter/exit。
 */
internal fun navTransitions(bottomRoutes: Set<String>): NavTransitions {
    fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch() =
        targetState.destination.route in bottomRoutes && initialState.destination.route in bottomRoutes

    return NavTransitions(
        enterTransition = {
            if (isTabSwitch()) {
                // Tab 间切换：纯 fade 过渡（无 scale，更轻盈），避免界面跳变
                fadeIn(tween(300, easing = FastOutSlowInEasing))
            } else {
                // 详情页跳转：fade + scale(0.96f)
                fadeIn(tween(450, delayMillis = 50, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        animationSpec = tween(450, delayMillis = 50, easing = FastOutSlowInEasing),
                        initialScale = 0.96f
                    )
            }
        },
        exitTransition = {
            if (isTabSwitch()) {
                fadeOut(tween(200, easing = FastOutSlowInEasing))
            } else {
                fadeOut(tween(200)) +
                    scaleOut(
                        animationSpec = tween(200),
                        targetScale = 0.96f
                    )
            }
        }
    )
}

internal data class NavTransitions(
    val enterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition,
    val exitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition,
)
