package com.tang.prm.feature.events

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomType
import com.tang.prm.ui.animation.core.AnimationTokens
import com.tang.prm.ui.theme.InsightPink
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.getEmotionIcon
import com.tang.prm.ui.theme.getWeatherIcon
import com.tang.prm.ui.theme.toComposeColor

@Composable
internal fun WeatherSelector(
    items: List<CustomType>,
    selectedItem: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
            Icon(
                imageVector = Icons.Default.WbSunny,
                contentDescription = null,
                tint = SignalAmber,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "今天天气",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(items, key = { it.id }) { item ->
                WeatherSelectorItem(
                    item = item,
                    isSelected = item.name == selectedItem,
                    onSelect = onSelect
                )
            }
        }
    }
}

@Composable
private fun WeatherSelectorItem(
    item: CustomType,
    isSelected: Boolean,
    onSelect: (String) -> Unit
) {
    val itemColor = item.color?.let { it.toComposeColor(SignalAmber) } ?: SignalAmber
    val icon = getWeatherIcon(item.name)
    val animatedSize by animateDpAsState(
        targetValue = if (isSelected) 56.dp else 48.dp,
        animationSpec = tween(200),
        label = "weatherSize"
    )
    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.5.dp else 0.dp,
        animationSpec = tween(200),
        label = "weatherBorder"
    )
    val animatedIconSize by animateDpAsState(
        targetValue = if (isSelected) 26.dp else 22.dp,
        animationSpec = tween(200),
        label = "weatherIcon"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(64.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onSelect(if (isSelected) "" else item.name) }
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isSelected) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    drawRoundRect(
                        color = itemColor.copy(alpha = AnimationTokens.Alpha.faint),
                        cornerRadius = CornerRadius(20.dp.toPx())
                    )
                }
            }
            SelectorItemSurface(
                isSelected = isSelected,
                itemColor = itemColor,
                animatedSize = animatedSize,
                animatedBorderWidth = animatedBorderWidth,
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) itemColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(animatedIconSize)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        SelectorItemLabel(
            text = item.name,
            isSelected = isSelected,
            itemColor = itemColor
        )
    }
}

@Composable
internal fun EmotionSelector(
    items: List<CustomType>,
    selectedItem: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = InsightPink,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "此刻心情",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(items, key = { it.id }) { item ->
                val isSelected = item.name == selectedItem
                val itemColor = item.color?.let { it.toComposeColor(SignalPurple) } ?: SignalPurple
                val icon = getEmotionIcon(item.name)
                val animatedSize by animateDpAsState(
                    targetValue = if (isSelected) 50.dp else 44.dp,
                    animationSpec = tween(200),
                    label = "emotionSize"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(58.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(if (isSelected) "" else item.name) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSelected) {
                            Canvas(modifier = Modifier.size(58.dp)) {
                                drawCircle(color = itemColor.copy(alpha = AnimationTokens.Alpha.faint))
                            }
                        }
                        SelectorItemSurface(
                            isSelected = isSelected,
                            itemColor = itemColor,
                            animatedSize = animatedSize,
                            animatedBorderWidth = if (isSelected) 2.dp else 0.dp,
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (icon != null) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) itemColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(if (isSelected) 24.dp else 20.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    SelectorItemLabel(
                        text = item.name,
                        isSelected = isSelected,
                        itemColor = itemColor
                    )
                }
            }
        }
    }
}

/**
 * 选择器条目（天气/情绪）共享的 Surface 样式：选中态有彩色描边，未选中态使用 outline。
 */
@Composable
private fun SelectorItemSurface(
    isSelected: Boolean,
    itemColor: Color,
    animatedSize: androidx.compose.ui.unit.Dp,
    animatedBorderWidth: androidx.compose.ui.unit.Dp,
    shape: androidx.compose.ui.graphics.Shape,
    content: @Composable () -> Unit
) {
    val itemBgColor = if (isSelected) {
        itemColor.copy(alpha = AnimationTokens.Alpha.subtle)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val itemBorder = if (isSelected) {
        BorderStroke(animatedBorderWidth, itemColor.copy(alpha = AnimationTokens.Alpha.half))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = AnimationTokens.Alpha.half))
    }
    Surface(
        modifier = Modifier.size(animatedSize),
        shape = shape,
        color = itemBgColor,
        border = itemBorder
    ) {
        content()
    }
}

/**
 * 选择器条目标签：选中态使用彩色高亮，未选中态使用 onSurfaceVariant。
 */
@Composable
private fun SelectorItemLabel(text: String, isSelected: Boolean, itemColor: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = if (isSelected) itemColor else MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
internal fun LinedPaperField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 3
) {
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = AnimationTokens.Alpha.half)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(surfaceVariantColor)
            .border(1.dp, outlineColor, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize().padding(start = 24.dp, top = 10.dp, end = 6.dp)) {
            val lineSpacingPx = 26.dp.toPx()
            for (i in 0..8) {
                drawLine(
                    surfaceVariantColor,
                    Offset(0f, i * lineSpacingPx),
                    Offset(size.width, i * lineSpacingPx),
                    1f
                )
            }
            drawLine(outlineColor, Offset(0f, 0f), Offset(0f, size.height), 1.5f)
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().padding(start = 28.dp, end = 6.dp),
            placeholder = {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontStyle = FontStyle.Italic
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 26.sp
            ),
            minLines = minLines,
            colors = transparentTextFieldColors()
        )
    }
}

@Composable
internal fun PolaroidContact(contact: Contact, onRemove: () -> Unit) {
    PolaroidCard(
        rotation = if (contact.id % 2 == 0L) -1.5f else 1.5f,
        modifier = Modifier.width(72.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(5.dp)) {
            Box(modifier = Modifier.size(50.dp)) {
                AvatarOrInitial(
                    avatarUrl = contact.avatar,
                    name = contact.name,
                    modifier = Modifier.size(50.dp),
                    shape = RoundedCornerShape(4.dp),
                    initialColor = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = contact.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 10.sp
            )
        }
    }
}

@Composable
internal fun PolaroidAddButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.width(72.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = AnimationTokens.Alpha.half)
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(5.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "添加",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
internal fun EditablePolaroidPhoto(photoUri: String, rotation: Float, onRemove: () -> Unit) {
    PolaroidCard(rotation = rotation) {
        Column(modifier = Modifier.padding(5.dp, 5.dp, 5.dp, 12.dp)) {
            Box(modifier = Modifier.size(80.dp)) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(3.dp)),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun PolaroidPhotoAddButton(onClick: () -> Unit) {
    PolaroidCard(
        rotation = 1f,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(5.dp, 5.dp, 5.dp, 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
