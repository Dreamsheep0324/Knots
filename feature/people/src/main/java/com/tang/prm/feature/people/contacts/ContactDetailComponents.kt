package com.tang.prm.feature.people.contacts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tang.prm.domain.model.Thought
import com.tang.prm.ui.animation.core.AnimationTokens
import com.tang.prm.domain.model.ThoughtType
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.SectionAccentColors
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

/**
 * 联系人详情页 Tab 定义。
 *
 * 用枚举替代位置式索引，确保 Tab 顺序、图标、颜色、标题的修改有编译期保障。
 * 新增 Tab 只需在此添加一个枚举值，[ContactDetailScreen] 的 when 分支会编译报错提示补全。
 * 色值统一来源于 [SectionAccentColors]，与表单层 [FormSectionType] 复用语义化色板。
 */
enum class ContactDetailTab(
    val icon: ImageVector,
    val color: Color,
    val title: String
) {
    PROFILE(Icons.Default.Person, SectionAccentColors.basicInfo, "档案"),
    EVENTS(Icons.Default.Event, SectionAccentColors.importantDates, "事件"),
    ANNIVERSARY(Icons.Default.Cake, SectionAccentColors.personalFeatures, "纪念日"),
    GIFTS(Icons.Default.CardGiftcard, SectionAccentColors.intimacy, "礼物"),
    THOUGHTS(Icons.Default.Lightbulb, SectionAccentColors.thoughts, "心绪"),
    CHATS(Icons.AutoMirrored.Filled.Chat, SectionAccentColors.location, "对话")
}

/**
 * ThoughtType 的视觉风格集合。
 *
 * 将颜色、背景色、图标、文案四张并行映射表合并为单一数据类，
 * 新增 ThoughtType 只需在此添加一个条目，消除漏改风险。
 */
internal data class ThoughtTypeStyle(
    val color: Color,
    val bg: Color,
    val icon: ImageVector,
    val label: String
)

private val thoughtTypeStyles = mapOf(
    ThoughtType.FRIEND to ThoughtTypeStyle(
        color = SignalAmber,
        bg = SignalAmber.copy(alpha = AnimationTokens.Alpha.faint), // Phase3-Skip: 非 Composable 上下文（顶层 map）
        icon = Icons.Default.Group,
        label = "伙伴"
    ),
    ThoughtType.PLAN to ThoughtTypeStyle(
        color = SignalSky,
        bg = SignalSky.copy(alpha = AnimationTokens.Alpha.faint), // Phase3-Skip: 非 Composable 上下文（顶层 map）
        icon = Icons.Default.TaskAlt,
        label = "计划"
    ),
    ThoughtType.MURMUR to ThoughtTypeStyle(
        color = SignalPurple,
        bg = SignalPurple.copy(alpha = AnimationTokens.Alpha.faint), // Phase3-Skip: 非 Composable 上下文（顶层 map）
        icon = Icons.Default.Lightbulb,
        label = "碎碎念"
    )
)

/** 获取 ThoughtType 的视觉风格，无匹配时返回默认风格。 */
internal fun thoughtTypeStyleOf(type: ThoughtType): ThoughtTypeStyle =
    thoughtTypeStyles[type] ?: ThoughtTypeStyle(
        color = SignalAmber,
        bg = SignalAmber.copy(alpha = AnimationTokens.Alpha.faint), // Phase3-Skip: 非 Composable 上下文
        icon = Icons.Default.Lightbulb,
        label = "想法"
    )

/**
 * 联系人加载失败或已被删除时的兜底界面。
 * 提供文案 + 返回按钮，避免空白页（手机/平板详情页共用）。
 */
@Composable
internal fun ContactNotFoundState(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = "未找到该人物",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "可能已被删除或加载失败",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onBack) {
                Text("返回")
            }
        }
    }
}

@Composable
internal fun ContactThoughtDetailDialog(
    thought: Thought,
    contactName: String?,
    contactAvatar: String?,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleTodo: () -> Unit,
    onDelete: () -> Unit
) {
    val style = thoughtTypeStyleOf(thought.type)
    val shapes = LocalShapeToken.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = shapes.xl,
            color = DialogDefaults.containerColor,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ThoughtDialogHeader(
                    thought = thought,
                    style = style,
                    onDismiss = onDismiss
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                ThoughtDialogContent(thought = thought)

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                ThoughtDialogActions(
                    thought = thought,
                    contactName = contactName,
                    contactAvatar = contactAvatar,
                    isFavorite = isFavorite,
                    onToggleFavorite = onToggleFavorite,
                    onToggleTodo = onToggleTodo,
                    onDelete = onDelete
                )
            }
        }
    }
}

/** 对话框头部：类型图标 + 类型/时间 + 私密标记 + 关闭按钮 */
@Composable
private fun ThoughtDialogHeader(
    thought: Thought,
    style: ThoughtTypeStyle,
    onDismiss: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = style.bg,
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    style.icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = style.color
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                style.label,
                fontSize = Dimens.fontSizeBody,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 1.dp)
            ) {
                Text(
                    DateUtils.formatRelativeTime(thought.createdAt),
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeMicro,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (thought.isPrivate) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "私密",
                        modifier = Modifier.size(10.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                    )
                }
            }
        }

        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "关闭",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 对话框内容区：正文 + 待办状态 */
@Composable
private fun ThoughtDialogContent(thought: Thought) {
    val motion = LocalMotionToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Text(
            thought.content,
            style = MaterialTheme.typography.bodyMedium,
            color = if (thought.isTodo && thought.isDone) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            lineHeight = 22.sp
        )

        if (thought.isTodo) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (thought.isDone) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (thought.isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (thought.isDone) "已完成" else "待办中",
                    fontSize = Dimens.fontSizeSubtitle,
                    color = if (thought.isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                thought.dueDate?.let { dueDate ->
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "· 截止 ${DateUtils.formatMonthDayChinese(dueDate)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeMicro,
                        color = SignalGreen
                    )
                }
            }
        }
    }
}

/** 对话框底部操作栏：收藏 + 待办切换 + 联系人 + 删除 */
@Composable
private fun ThoughtDialogActions(
    thought: Thought,
    contactName: String?,
    contactAvatar: String?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleTodo: () -> Unit,
    onDelete: () -> Unit
) {
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
            Icon(
                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavorite) "取消收藏" else "收藏",
                tint = if (isFavorite) SignalCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        if (thought.isTodo) {
            IconButton(onClick = onToggleTodo, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (thought.isDone) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = if (thought.isDone) "已完成" else "待办",
                    tint = if (thought.isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (contactName != null) {
            Surface(
                shape = RoundedCornerShape(100.dp), // Phase3-Custom: 100dp 胶囊圆角档位
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.tang.prm.ui.components.ContactAvatar(avatar = contactAvatar, name = contactName, size = 20.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        contactName,
                        fontSize = Dimens.fontSizeSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = SignalCoral)
            Spacer(modifier = Modifier.width(3.dp))
            Text("删除", color = SignalCoral, fontSize = Dimens.fontSizeSubtitle)
        }
    }
}

@Composable
internal fun TabSection(
    selectedTab: ContactDetailTab,
    onTabSelected: (ContactDetailTab) -> Unit,
    tabs: List<ContactDetailTab> = ContactDetailTab.entries
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    val selectedIndex = tabs.indexOf(selectedTab)
    val scrollState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        scrollState.animateScrollToItem((selectedIndex - 1).coerceAtLeast(0))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.paddingPage)
    ) {
        LazyRow(
            state = scrollState,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(tabs, key = { _, tab -> tab.name }) { _, tab ->
                val isSelected = tab == selectedTab
                val selectedColor = tab.color

                Surface(
                    onClick = { onTabSelected(tab) },
                    shape = shapes.button,
                    color = if (isSelected) selectedColor.copy(alpha = 0.1f) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = null,
                            tint = if (isSelected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) typography.weightBold else typography.weightRegular,
                            fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}
