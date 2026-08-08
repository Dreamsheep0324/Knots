@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.ui.theme.Success
import com.tang.prm.ui.components.AppConfirmDialog
import com.tang.prm.ui.components.ErrorTip
import com.tang.prm.ui.components.SimpleSectionLabel
import com.tang.prm.ui.components.SuccessTip
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun BackupScreen(
    navController: NavController,
    viewModel: BackupViewModel = hiltViewModel()
) {
    val typography = LocalTypographyToken.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backupOp = uiState.dialog.backupOp
    val restoreOp = uiState.dialog.restoreOp
    val clearOp = uiState.dialog.clearOp
    val deleteOp = uiState.dialog.deleteOp
    val backupFiles = uiState.data.backupFiles
    val autoBackupEnabled = uiState.data.autoBackupEnabled
    val hasBackupDir = uiState.data.hasBackupDir
    val backupDirName = uiState.data.backupDirName

    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showRestoreLocalConfirm by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<String?>(null) }

    val dirLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let { viewModel.setBackupDir(it.toString()) }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.restoreFromUri(it.toString()) }
    }

    BackupConfirmDialogs(
        showRestoreConfirm = showRestoreConfirm,
        showRestoreLocalConfirm = showRestoreLocalConfirm,
        showClearConfirm = showClearConfirm,
        showDeleteConfirm = showDeleteConfirm,
        onDismissRestoreConfirm = { showRestoreConfirm = false },
        onConfirmRestore = {
            showRestoreConfirm = false
            restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
        },
        onDismissRestoreLocalConfirm = { showRestoreLocalConfirm = null },
        onConfirmRestoreLocal = { fileName ->
            showRestoreLocalConfirm = null
            viewModel.restoreFromLocal(fileName)
        },
        onDismissClearConfirm = { showClearConfirm = false },
        onConfirmClear = {
            showClearConfirm = false
            viewModel.clearAllData()
        },
        onDismissDeleteConfirm = { showDeleteConfirm = null },
        onConfirmDelete = { fileName ->
            showDeleteConfirm = null
            viewModel.deleteBackupFile(fileName)
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数据备份与恢复", fontWeight = typography.weightBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { SimpleSectionLabel("备份目录") }
            item {
                BackupDirSelector(
                    hasBackupDir = hasBackupDir,
                    backupDirName = backupDirName,
                    onClick = { dirLauncher.launch(null) }
                )
            }

            item { SimpleSectionLabel("备份") }
            item {
                AutoBackupToggle(
                    autoBackupEnabled = autoBackupEnabled,
                    onCheckedChange = { viewModel.setAutoBackupEnabled(it) }
                )
            }
            item {
                BackupButton(
                    backupOp = backupOp,
                    hasBackupDir = hasBackupDir,
                    onClick = { viewModel.createBackup() }
                )
            }
            if (!hasBackupDir) {
                item { BackupHintText("请先选择备份文件夹") }
            }
            backupErrorFeedback(backupOp)

            item { SimpleSectionLabel("恢复") }
            item {
                RestoreButton(
                    restoreOp = restoreOp,
                    onClick = { showRestoreConfirm = true }
                )
            }
            restoreStateFeedback(restoreOp)

            item { SimpleSectionLabel("危险操作") }
            item {
                ClearButton(
                    clearOp = clearOp,
                    onClick = { showClearConfirm = true }
                )
            }
            clearStateFeedback(clearOp)

            item { SimpleSectionLabel("备份列表") }
            if (backupFiles.isEmpty()) {
                item {
                    BackupHintText(
                        if (hasBackupDir) "备份文件夹中暂无备份" else "请先选择备份文件夹"
                    )
                }
            } else {
                items(backupFiles, key = { it.fileName }) { fileInfo ->
                    val isDeleting = deleteOp is DeleteOpState.Deleting &&
                        deleteOp.fileName == fileInfo.fileName
                    BackupFileItem(
                        fileInfo = fileInfo,
                        isDeleting = isDeleting,
                        onRestore = { showRestoreLocalConfirm = fileInfo.fileName },
                        onDelete = { showDeleteConfirm = fileInfo.fileName }
                    )
                }
                deleteErrorFeedback(deleteOp)
            }
        }
    }
}

@Composable
private fun BackupConfirmDialogs(
    showRestoreConfirm: Boolean,
    showRestoreLocalConfirm: String?,
    showClearConfirm: Boolean,
    showDeleteConfirm: String?,
    onDismissRestoreConfirm: () -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissRestoreLocalConfirm: () -> Unit,
    onConfirmRestoreLocal: (String) -> Unit,
    onDismissClearConfirm: () -> Unit,
    onConfirmClear: () -> Unit,
    onDismissDeleteConfirm: () -> Unit,
    onConfirmDelete: (String) -> Unit
) {
    if (showRestoreConfirm) {
        AppConfirmDialog(
            title = "确认恢复",
            text = "恢复数据将覆盖当前所有数据，此操作不可撤销。建议先备份当前数据再恢复。\n\n恢复后应用将自动重启。",
            confirmLabel = "确认恢复", isDestructive = true,
            onConfirm = onConfirmRestore,
            onDismiss = onDismissRestoreConfirm
        )
    }
    showRestoreLocalConfirm?.let { fileName ->
        AppConfirmDialog(
            title = "确认恢复",
            text = "将从备份「$fileName」恢复数据，当前所有数据将被覆盖，此操作不可撤销。\n\n恢复后应用将自动重启。",
            confirmLabel = "确认恢复", isDestructive = true,
            onConfirm = { onConfirmRestoreLocal(fileName) },
            onDismiss = onDismissRestoreLocalConfirm
        )
    }
    if (showClearConfirm) {
        AppConfirmDialog(
            title = "确认清空",
            text = "清空数据将删除所有联系人、事件、纪念日、礼物、想法等全部数据，此操作不可撤销。\n\n强烈建议先备份当前数据再清空。清空后应用将自动重启。",
            confirmLabel = "确认清空", isDestructive = true,
            onConfirm = onConfirmClear,
            onDismiss = onDismissClearConfirm
        )
    }
    showDeleteConfirm?.let { fileName ->
        AppConfirmDialog(
            title = "删除备份",
            text = "确定要删除备份「$fileName」吗？此操作不可撤销。",
            confirmLabel = "确认删除", isDestructive = true,
            onConfirm = { onConfirmDelete(fileName) },
            onDismiss = onDismissDeleteConfirm
        )
    }
}

@Composable
private fun BackupDirSelector(
    hasBackupDir: Boolean,
    backupDirName: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (hasBackupDir) backupDirName else "选择备份文件夹")
    }
}

@Composable
private fun AutoBackupToggle(
    autoBackupEnabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.md)
            .border(borders.thin, MaterialTheme.colorScheme.outlineVariant, shapes.md)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("自动备份", style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightMedium)
            Text("数据变更时自动备份", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = autoBackupEnabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                uncheckedThumbColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
private fun BackupButton(
    backupOp: BackupOpState,
    hasBackupDir: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        enabled = hasBackupDir && backupOp !is BackupOpState.BackingUp
    ) {
        when (backupOp) {
            is BackupOpState.BackingUp -> {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("正在备份...")
            }
            is BackupOpState.BackupSuccess -> {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("备份成功")
            }
            else -> {
                Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("备份数据")
            }
        }
    }
}

@Composable
private fun RestoreButton(
    restoreOp: RestoreOpState,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Success),
        enabled = restoreOp !is RestoreOpState.Restoring
    ) {
        when (restoreOp) {
            is RestoreOpState.Restoring -> {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Success)
                Spacer(Modifier.width(8.dp))
                Text("正在恢复...")
            }
            is RestoreOpState.RestoreSuccess -> {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("恢复成功")
            }
            else -> {
                Icon(Icons.Default.CloudDownload, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("从文件恢复")
            }
        }
    }
}

@Composable
private fun ClearButton(
    clearOp: ClearOpState,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        enabled = clearOp !is ClearOpState.Clearing
    ) {
        when (clearOp) {
            is ClearOpState.Clearing -> {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text("正在清空...")
            }
            is ClearOpState.ClearSuccess -> {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("已清空")
            }
            else -> {
                Icon(Icons.Default.DeleteForever, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("清空所有数据")
            }
        }
    }
}

@Composable
private fun BackupHintText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

/**
 * 备份操作反馈区 — 集中处理备份终态提示（DRY：与 #31 提取共享反馈组件方案对齐）。
 * 在 LazyColumn 作用域内调用，仅在终态时追加 item。
 */
private fun LazyListScope.backupErrorFeedback(backupOp: BackupOpState) {
    if (backupOp is BackupOpState.BackupError) {
        item { ErrorTip(backupOp.message) }
    }
}

private fun LazyListScope.restoreStateFeedback(restoreOp: RestoreOpState) {
    when (restoreOp) {
        is RestoreOpState.RestoreSuccess -> item { SuccessTip("恢复成功，应用将自动重启") }
        is RestoreOpState.RestoreError -> item { ErrorTip(restoreOp.message) }
        else -> Unit
    }
}

private fun LazyListScope.clearStateFeedback(clearOp: ClearOpState) {
    when (clearOp) {
        is ClearOpState.ClearSuccess -> item { SuccessTip("数据已清空，应用将自动重启") }
        is ClearOpState.ClearError -> item { ErrorTip(clearOp.message) }
        else -> Unit
    }
}

private fun LazyListScope.deleteErrorFeedback(deleteOp: DeleteOpState) {
    if (deleteOp is DeleteOpState.DeleteError) {
        item { ErrorTip(deleteOp.message) }
    }
}
