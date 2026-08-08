package com.tang.prm.feature.reflect.favorites

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Favorite

/**
 * 列表 Tab 内容（终端风格 `ls -la` 视图）。
 *
 * 改为 [LazyListScope] 扩展（原为 `ColumnScope`），由调用方用 `LazyColumn { tabListItems(...) }`
 * 承载，避免大量收藏时一次性组合渲染。同时解除 `ColumnScope` 接收者耦合，便于复用。
 */
internal fun LazyListScope.tabListItems(
    favorites: List<Favorite>,
    dateFormat: (Long) -> String,
    selectedFavorite: Favorite?,
    onFavoriteClick: (Favorite) -> Unit,
    onFavoriteNavigate: (Favorite) -> Unit
) {
    item(key = "pathBar") { TermPathBar(segments = listOf("~", "favorites", "all")) }
    item(key = "comment") { TermCommentLine("# 总计 ${favorites.size} 项收藏") }
    item(key = "prompt") { TermPromptLine("ls -la") }
    item(key = "separatorHeader") { TermSeparator() }
    item(key = "tableHeader") { TermTableHeader() }

    items(favorites, key = { it.id }) { favorite ->
        TermTableRow(
            favorite = favorite,
            dateFormat = dateFormat,
            isSelected = favorite == selectedFavorite,
            onClick = { onFavoriteClick(favorite) }
        )
    }

    item(key = "separatorTail") { TermSeparator() }

    if (favorites.isEmpty()) {
        item(key = "emptyState") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "∅",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 28.sp, // Phase3-Custom: 28sp 终端空态大字号
                        color = TermComment
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "暂无收藏记录",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                        color = TermComment
                    )
                }
            }
        }
    } else {
        item(key = "detailPanel") {
            TermDetailPanel(
                favorite = selectedFavorite,
                onClick = {
                    selectedFavorite?.let { onFavoriteNavigate(it) }
                }
            )
        }
    }
}
