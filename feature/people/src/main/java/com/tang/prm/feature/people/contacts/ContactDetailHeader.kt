package com.tang.prm.feature.people.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomType
import com.tang.prm.ui.components.contactInitial
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.icon
import com.tang.prm.ui.theme.toComposeColor
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.Zodiac
import com.tang.prm.domain.util.ZodiacUtils
import androidx.compose.ui.res.painterResource
import java.util.Calendar
import kotlinx.coroutines.delay

@Composable
internal fun ProfileHeader(
    contact: Contact,
    relationshipTypes: List<CustomType> = emptyList(),
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isTablet: Boolean = false
) {
    val intimacyColor = getIntimacyColor(contact.intimacyScore)
    val intimacyLevel = getIntimacyLevel(contact.intimacyScore)
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    val elevations = LocalElevationToken.current
    val borders = LocalBorderToken.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        intimacyColor.copy(alpha = motion.alphaSubtle),
                        intimacyColor.copy(alpha = motion.alphaSubtle),
                        intimacyColor.copy(alpha = 0.04f),
                        Color.Transparent
                    )
                )
            )
            .then(if (isTablet) Modifier.statusBarsPadding() else Modifier.windowInsetsPadding(WindowInsets.statusBars))
            .padding(horizontal = if (isTablet) 12.dp else 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(if (isTablet) 48.dp else 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isTablet) 20.dp else 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .shadow(elevations.nav, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(borders.heavy, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val avatar = contact.avatar
                if (avatar != null) {
                    AsyncImage(
                        model = avatar,
                        contentDescription = contact.name,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // 无头像：primary 色块 + 首字母兜底，避免空白圆圈
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contactInitial(contact.name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = typography.weightBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = contact.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            contact.nickname?.takeIf { it.isNotBlank() }?.let { nickname ->
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "@$nickname",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = typography.weightMedium
                )
            }

            contact.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IntimacyBadge(score = contact.intimacyScore, color = intimacyColor, level = intimacyLevel)
                    contact.knowingDate?.let { DaysKnownBadge(knowingDate = it, color = intimacyColor) }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    contact.relationship?.takeIf { it.isNotBlank() }?.let { rel ->
                        val relColor = relationshipTypes.find { it.name == rel }?.color.toComposeColor(SignalAmber)
                        HeaderTagChip(text = rel, color = relColor, icon = Icons.Default.Link)
                    }
                    ZodiacUtils.fromBirthday(contact.birthday)?.let { zodiac ->
                        ZodiacTagChip(zodiac = zodiac)
                    }
                    contact.education?.takeIf { it.isNotBlank() }?.let {
                        HeaderTagChip(text = it, color = SignalSky, icon = Icons.Default.School)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderTagChip(text: String, color: Color, icon: ImageVector? = null) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Surface(shape = shapes.xl, color = color.copy(alpha = motion.alphaFaint)) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = typography.weightSemiBold
            )
        }
    }
}

@Composable
private fun ZodiacTagChip(zodiac: Zodiac) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val zodiacColor = Color(zodiac.colorValue)
    val tagColor = Color(zodiac.tagColorValue)
    val context = androidx.compose.ui.platform.LocalContext.current
    val iconResId = remember(zodiac.iconName) {
        context.resources.getIdentifier("ic_zodiac_${zodiac.iconName}", "drawable", context.packageName)
    }
    Surface(shape = shapes.xl, color = tagColor) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (iconResId != 0) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = zodiac.displayName,
                    tint = zodiacColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = zodiac.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = zodiacColor,
                fontWeight = typography.weightSemiBold
            )
        }
    }
}

@Composable
private fun DaysKnownBadge(knowingDate: Long, color: Color) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    // 使用 produceState 而非 remember：让 badge 在跨日时自动更新（页面停留到午夜也会刷新）。
    // remember(knowingDate) 仅在 knowingDate 变化时重算，长时间停留同一页面会显示过期天数。
    val text by produceState(initialValue = "", knowingDate) {
        while (true) {
            value = formatKnownDuration(knowingDate) ?: "0天"
            // 计算到下一次午夜的时长，跨日时自动重新计算
            val nextMidnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            delay((nextMidnight - System.currentTimeMillis()).coerceAtLeast(0L))
        }
    }
    Surface(shape = RoundedCornerShape(14.dp), color = color.copy(alpha = motion.alphaFaint)) { // Phase3-Custom: 14dp 非标准圆角档位
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Schedule,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = typography.weightBold,
                color = color
            )
        }
    }
}

@Composable
private fun IntimacyBadge(score: Int, color: Color, level: IntimacyLevelInfo) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Surface(shape = RoundedCornerShape(14.dp), color = color.copy(alpha = motion.alphaFaint)) { // Phase3-Custom: 14dp 非标准圆角档位
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(28.dp).background(color.copy(alpha = motion.alphaSubtle), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = level.icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Text(text = level.name, style = MaterialTheme.typography.labelLarge, fontWeight = typography.weightBold, color = color)
            IntimacyProgressBar(
                score = score,
                fillBrush = SolidColor(color),
                modifier = Modifier.width(48.dp),
                height = 4.dp,
                cornerRadius = 2.dp,
                background = color.copy(alpha = motion.alphaSubtle)
            )
            Text(
                text = "$score",
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = typography.weightBold,
                fontSize = Dimens.fontSizeCaption
            )
        }
    }
}

internal fun getIntimacyColor(score: Int): Color =
    Color(com.tang.prm.domain.model.IntimacyTier.of(score).colorValue)

internal fun getIntimacyLevel(score: Int): IntimacyLevelInfo {
    val tier = com.tang.prm.domain.model.IntimacyTier.of(score)
    return IntimacyLevelInfo(tier.label, tier.icon)
}

internal data class IntimacyLevelInfo(val name: String, val icon: ImageVector)
