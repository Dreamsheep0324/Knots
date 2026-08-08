package com.tang.prm.feature.profile.webdav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * WebDavConfigPanel 的不可变状态字段集合。
 *
 * 将原本 19 个参数拆为「数据 + 行为」两组，缓解 LongParameterList：
 * - [WebDavConfigPanelState] 持有所有展示性字段；
 * - [WebDavConfigPanelActions] 持有所有事件回调。
 *
 * 调用方在 ViewModel 中通过 `stateIn` 暴露 state，在 Screen 中组装 actions。
 */
data class WebDavConfigPanelState(
    val expanded: Boolean,
    val serverUrl: String,
    val username: String,
    val password: String,
    val remotePath: String,
    val trustAllCertificates: Boolean,
    val passwordVisible: Boolean,
    val isTesting: Boolean,
    val isConnected: Boolean,
    val hasUnsavedChanges: Boolean = false
)

/**
 * WebDavConfigPanel 的事件回调集合。
 *
 * 使用单独的 data class 而非将 lambda 散落在参数列表中，
 * 便于在 Screen 端聚合传递，并保证参数列表稳定。
 */
data class WebDavConfigPanelActions(
    val onToggle: () -> Unit,
    val onServerUrlChange: (String) -> Unit,
    val onUsernameChange: (String) -> Unit,
    val onPasswordChange: (String) -> Unit,
    val onRemotePathChange: (String) -> Unit,
    val onTrustAllCertificatesChange: (Boolean) -> Unit,
    val onPasswordToggle: () -> Unit,
    val onTestConnection: () -> Unit,
    val onSave: () -> Unit
)

/**
 * 服务器配置面板（可折叠） — 输入 WebDAV 服务器地址、凭据与远程目录，
 * 提供测试连接按钮，并在有未保存改动时显示保存按钮。
 */
@Composable
internal fun WebDavConfigPanel(
    state: WebDavConfigPanelState,
    actions: WebDavConfigPanelActions
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        ConfigPanelHeader(
            expanded = state.expanded,
            onToggle = actions.onToggle,
            serverUrl = state.serverUrl
        )

        if (state.expanded) {
            ConfigPanelBody(
                state = state,
                actions = actions
            )
        }
    }
}

@Composable
private fun ConfigPanelHeader(
    expanded: Boolean,
    onToggle: () -> Unit,
    serverUrl: String
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "服务器配置",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = typography.weightSemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        if (!expanded && serverUrl.isNotBlank()) {
            Text(
                serverUrl.removePrefix("https://").removePrefix("http://").take(20),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        Icon(
            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "收起" else "展开",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConfigPanelBody(
    state: WebDavConfigPanelState,
    actions: WebDavConfigPanelActions
) {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CompactConfigField(state.serverUrl, actions.onServerUrlChange, "服务器地址", "https://dav.jianguoyun.com/dav/", Icons.Default.Link)
        CompactConfigField(state.username, actions.onUsernameChange, "用户名", "", Icons.Default.Person)
        CompactConfigField(
            state.password, actions.onPasswordChange, "密码", "", Icons.Default.Key,
            isPassword = true, passwordVisible = state.passwordVisible, onPasswordToggle = actions.onPasswordToggle
        )
        CompactConfigField(state.remotePath, actions.onRemotePathChange, "远程目录", "/knots_backup/", Icons.Default.Folder)

        TrustAllCertificatesToggle(state.trustAllCertificates, actions.onTrustAllCertificatesChange)

        Spacer(modifier = Modifier.height(2.dp))

        TestConnectionButton(
            onTestConnection = actions.onTestConnection,
            isTesting = state.isTesting,
            isConnected = state.isConnected,
            serverUrl = state.serverUrl
        )

        if (state.hasUnsavedChanges) {
            Spacer(modifier = Modifier.height(8.dp))
            SaveConfigButton(onSave = actions.onSave)
        }
    }
}

@Composable
private fun TrustAllCertificatesToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("信任所有证书", style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightMedium)
            Text(
                "自建服务器证书不受信任时开启",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeCaption
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun TestConnectionButton(
    onTestConnection: () -> Unit,
    isTesting: Boolean,
    isConnected: Boolean,
    serverUrl: String
) {
    val shapes = LocalShapeToken.current
    Button(
        onClick = onTestConnection,
        enabled = !isTesting && serverUrl.isNotBlank(),
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.md,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isConnected) SignalGreen else MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        )
    ) {
        if (isTesting) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("正在连接...")
        } else if (isConnected) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("已连接 · 重新测试")
        } else {
            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("测试连接")
        }
    }
}

@Composable
private fun SaveConfigButton(onSave: () -> Unit) {
    val shapes = LocalShapeToken.current
    Button(
        onClick = onSave,
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.md,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary
        )
    ) {
        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("保存配置")
    }
}

@Composable
private fun CompactConfigField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: (() -> Unit)? = null
) {
    val shapes = LocalShapeToken.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = Dimens.fontSizeSubtitle) },
        placeholder = { Text(placeholder, fontSize = Dimens.fontSizeSubtitle) },
        leadingIcon = {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        trailingIcon = if (isPassword && onPasswordToggle != null) {
            {
                IconButton(onClick = onPasswordToggle, modifier = Modifier.size(32.dp)) {
                    Icon(
                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null, modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = shapes.entryBg,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            focusedContainerColor = Color.Transparent
        )
    )
}
