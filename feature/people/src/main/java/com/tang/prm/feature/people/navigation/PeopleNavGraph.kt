package com.tang.prm.feature.people.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.tang.prm.feature.people.contacts.AddContactScreen
import com.tang.prm.feature.people.contacts.AddContactViewModel
import com.tang.prm.feature.people.contacts.ContactDetailScreen
import com.tang.prm.feature.people.contacts.ContactDetailTabletScreen
import com.tang.prm.feature.people.contacts.ContactsScreen
import com.tang.prm.ui.components.photo.AvatarCropDialog
import com.tang.prm.ui.components.photo.PhotoPickerConfig
import com.tang.prm.ui.components.photo.rememberPhotoPickerLauncher
import com.tang.prm.ui.navigation.AddContactRoute
import com.tang.prm.ui.navigation.ContactDetailRoute
import com.tang.prm.ui.navigation.ContactsRoute
import com.tang.prm.ui.navigation.EditContactRoute

fun NavGraphBuilder.peopleGraph(
    navController: NavHostController,
    onOverlayVisibleChange: (Boolean) -> Unit,
    isTabletLayout: Boolean = false
) {
    composable<ContactsRoute> {
        ContactsScreen(
            navController = navController,
            onOverlayVisibleChange = onOverlayVisibleChange,
            isTabletLayout = isTabletLayout
        )
    }
    composable<AddContactRoute> {
        val viewModel: AddContactViewModel = hiltViewModel()
        val onPickAvatar = rememberAvatarPickerFlow(viewModel::updateAvatar)
        AddContactScreen(navController = navController, onPickAvatar = onPickAvatar, viewModel = viewModel)
    }
    composable<ContactDetailRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<ContactDetailRoute>()
        if (isTabletLayout) {
            ContactDetailTabletScreen(contactId = route.contactId, navController = navController)
        } else {
            ContactDetailScreen(contactId = route.contactId, navController = navController)
        }
    }
    composable<EditContactRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<EditContactRoute>()
        val viewModel: AddContactViewModel = hiltViewModel()
        val onPickAvatar = rememberAvatarPickerFlow(viewModel::updateAvatar)
        AddContactScreen(navController = navController, onPickAvatar = onPickAvatar, viewModel = viewModel)
    }
}

/**
 * 头像选择 + 裁剪流程的统一封装。
 *
 * 内部管理 pendingCropPath 状态与 [AvatarCropDialog] 渲染，
 * 调用方只需提供裁剪完成回调 [onCropped]，返回触发选择的 lambda。
 *
 * 抽取目的：消除 AddContactRoute 与 EditContactRoute 中近乎逐字相同的样板代码，
 * 避免两个 route 的头像行为漂移（修改裁剪参数或 prefix 时只改一处）。
 */
@Composable
private fun rememberAvatarPickerFlow(onCropped: (String) -> Unit): () -> Unit {
    var pendingCropPath by remember { mutableStateOf<String?>(null) }
    val avatarPicker = rememberPhotoPickerLauncher(
        config = PhotoPickerConfig(maxCount = 1, prefix = "avatar")
    ) { result ->
        result.localPaths.firstOrNull()?.let { pendingCropPath = it }
    }
    pendingCropPath?.let { path ->
        AvatarCropDialog(
            imagePath = path,
            onCropComplete = { croppedPath ->
                onCropped(croppedPath)
                pendingCropPath = null
            },
            onDismiss = { pendingCropPath = null }
        )
    }
    return avatarPicker::launch
}
