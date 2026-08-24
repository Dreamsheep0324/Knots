package com.tang.prm.feature.people.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SectionAccentColors
import com.tang.prm.ui.theme.icon
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

internal val SectionIconSize = 36.dp
internal val SectionIconInnerSize = 18.dp

internal data class SectionStyle(val icon: ImageVector, val color: Color)

/**
 * 表单分区类型枚举。
 *
 * 用枚举替代中文显示文案作为查找键，避免"重命名文案"和"漏改 sectionStyles 键"导致的图标静默丢失。
 * 显示文案通过 [FormSection.title] 传入，查找键与文案解耦。
 */
internal enum class FormSectionType {
    BASIC_INFO,
    RELATIONSHIP,
    PERSON_RELATION,
    IMPORTANT_DATES,
    CONTACT_INFO,
    LOCATION,
    PERSONAL_FEATURES,
    NOTES,
    INTIMACY
}

/** 各分区的图标与色调；查找键统一使用 [FormSectionType]，色值集中来源于 [SectionAccentColors]。 */
internal val sectionStyles: Map<FormSectionType, SectionStyle> = mapOf(
    FormSectionType.BASIC_INFO to SectionStyle(Icons.Default.Person, SectionAccentColors.basicInfo),
    FormSectionType.RELATIONSHIP to SectionStyle(Icons.Default.FavoriteBorder, SectionAccentColors.relationship),
    FormSectionType.PERSON_RELATION to SectionStyle(Icons.Default.People, SectionAccentColors.personRelation),
    FormSectionType.IMPORTANT_DATES to SectionStyle(Icons.Default.CalendarToday, SectionAccentColors.importantDates),
    FormSectionType.CONTACT_INFO to SectionStyle(Icons.Default.Phone, SectionAccentColors.contactInfo),
    FormSectionType.LOCATION to SectionStyle(Icons.Default.LocationOn, SectionAccentColors.location),
    FormSectionType.PERSONAL_FEATURES to SectionStyle(Icons.Default.EmojiEmotions, SectionAccentColors.personalFeatures),
    FormSectionType.NOTES to SectionStyle(Icons.Default.EditNote, SectionAccentColors.notes),
    FormSectionType.INTIMACY to SectionStyle(Icons.Default.Favorite, SectionAccentColors.intimacy)
)

// 命名与 domain 的 IntimacyTier 对齐（tier→range 结构），避免与 domain IntimacyLevel.kt 同名混淆
internal data class IntimacyTierRange(val range: IntRange, val name: String, val color: Color, val icon: ImageVector)

internal val IntimacyTierRanges = com.tang.prm.domain.model.IntimacyTier.entries.map { tier ->
    IntimacyTierRange(tier.minScore..tier.maxScore, tier.label, Color(tier.colorValue), tier.icon)
}

@Composable
internal fun AddContactProfileHeader(avatar: String?, onAvatarClick: () -> Unit) {
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        val headerGradient = Brush.verticalGradient(colors = listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f), MaterialTheme.colorScheme.surface))
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(headerGradient)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape).clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center
            ) {
                if (avatar != null) {
                    AsyncImage(model = avatar, contentDescription = "头像", modifier = Modifier.size(100.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = "添加头像", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("点击上传", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier.width(32.dp).height(3.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        RoundedCornerShape(2.dp) // Phase3-Custom: 2dp 非标准圆角档位
                    ),
            )
        }
    }
}

@Composable
internal fun FormSection(
    type: FormSectionType,
    title: String,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = sectionStyles[type]
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    if (style != null) {
                        Box(modifier = Modifier.size(SectionIconSize).background(style.color.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(style.icon, contentDescription = null, tint = style.color, modifier = Modifier.size(SectionIconInnerSize))
                        }
                    }
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = typography.weightBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                action?.let { it() }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
internal fun FormField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String = "", maxLines: Int = 1, required: Boolean = false, focusRequester: FocusRequester? = null) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val shapes = LocalShapeToken.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = typography.weightMedium
            )
            if (required) {
                Spacer(modifier = Modifier.width(2.dp))
                Text("*", color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.bodyMedium.fontSize)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth().then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
            placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)) },
            singleLine = maxLines == 1, maxLines = maxLines, shape = shapes.md,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaVisible),
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
internal fun NotesField(value: String, onValueChange: (String) -> Unit) {
    val motion = LocalMotionToken.current
    val shapes = LocalShapeToken.current
    OutlinedTextField(
        value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
        placeholder = { Text("写下你对这个人的了解...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)) },
        maxLines = 6, shape = shapes.md,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaVisible),
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    )
}

@Composable
internal fun DatePickerField(label: String, value: Long?, onClick: () -> Unit) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val shapes = LocalShapeToken.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = typography.weightMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value?.let { DateUtils.formatDate(it) } ?: "", onValueChange = { /* readOnly，由 onClick 触发选择 */ },
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
            placeholder = { Text("请选择日期", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)) },
            trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            singleLine = true, readOnly = true, enabled = false, shape = shapes.md,
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf),
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
internal fun IntimacySlider(value: Int, onValueChange: (Int) -> Unit) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    val currentLevel = IntimacyTierRanges.find { value in it.range } ?: IntimacyTierRanges[0]
    var selectedLevelIndex by remember { mutableIntStateOf(IntimacyTierRanges.indexOf(currentLevel)) }

    LaunchedEffect(value) {
        val newIndex = IntimacyTierRanges.indexOfFirst { value in it.range }.coerceIn(0, IntimacyTierRanges.size - 1)
        if (selectedLevelIndex != newIndex) selectedLevelIndex = newIndex
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IntimacyTierRanges.forEachIndexed { index, level ->
                IntimacyLevelCard(level = level, isSelected = selectedLevelIndex == index, onClick = { selectedLevelIndex = index; onValueChange(level.range.first + (level.range.last - level.range.first) / 2) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth().background(currentLevel.color.copy(alpha = 0.06f), shapes.md).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(currentLevel.icon, contentDescription = null, tint = currentLevel.color, modifier = Modifier.size(20.dp))
                    Text(
                        currentLevel.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = typography.weightSemiBold,
                        color = currentLevel.color
                    )
                }
                Text(
                    "${value}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = typography.weightBold,
                    color = currentLevel.color
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { newValue ->
                onValueChange(newValue.toInt())
                selectedLevelIndex = IntimacyTierRanges.indexOfFirst { newValue.toInt() in it.range }
                    .coerceIn(0, IntimacyTierRanges.size - 1)
            },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = currentLevel.color,
                activeTrackColor = currentLevel.color,
                inactiveTrackColor = currentLevel.color.copy(alpha = 0.15f)
            )
        )
    }
}

@Composable
internal fun IntimacyLevelCard(level: IntimacyTierRange, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Column(modifier = modifier.clip(shapes.entryBg).background(if (isSelected) level.color else level.color.copy(alpha = motion.alphaFaint)).clickable(onClick = onClick).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(level.icon, contentDescription = null, tint = if (isSelected) Color.White else level.color, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            level.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) typography.weightBold else typography.weightMedium,
            color = if (isSelected) Color.White else level.color
        )
    }
}
