package com.tang.prm.feature.people.contacts.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.Contact
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 联系人选择器组件集合。
 *
 * 包含：
 * - [ContactPickerField]：在主 Dialog 内显示当前选中联系人或"点击选择"占位
 * - [ContactPickerDialog]：二级 AlertDialog，LazyColumn 展示可选联系人
 */

@Composable
internal fun ContactPickerField(
    contact: Contact?,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.md)
            .clickable { onClick() },
        shape = shapes.md,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            borders.thin,
            MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf)
        )
    ) {
        if (contact == null) {
            Box(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    "点击选择联系人",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactAvatar(avatar = contact.avatar, name = contact.name, size = 36.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        contact.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = typography.weightSemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    contact.nickname?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun ContactPickerDialog(
    availableContacts: List<Contact>,
    onContactSelected: (Contact) -> Unit,
    onDismiss: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DialogDefaults.containerColor,
        shape = shapes.xl,
        title = { Text("选择联系人", fontWeight = typography.weightBold) },
        text = {
            if (availableContacts.isEmpty()) {
                ContactPickerEmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableContacts, key = { it.id }) { contact ->
                        ContactPickerItem(
                            contact = contact,
                            onClick = {
                                onContactSelected(contact)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
private fun ContactPickerEmptyState() {
    val motion = LocalMotionToken.current
    Box(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(56.dp).background(
                    MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.People,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "暂无联系人",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ContactPickerItem(
    contact: Contact,
    onClick: () -> Unit
) {
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 14dp 非标准圆角档位
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp), // Phase3-Custom: 14dp 非标准圆角档位
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(avatar = contact.avatar, name = contact.name, size = 42.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    contact.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = typography.weightMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                contact.nickname?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
