package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.KeyboardThemeTokens

private data class EmojiCategory(
    val id: String,
    val label: String,
    val icon: String,
    val items: List<String>
)

private val EMOJI_CATEGORIES = listOf(
    EmojiCategory(
        "recent", "Phổ biến", "😀",
        listOf(
            "😀", "😂", "🥹", "😊", "😍", "🥰", "😘", "😎", "🤔", "😅",
            "😭", "😴", "🥳", "🤗", "🙏", "👍", "❤️", "🔥", "✨", "🎉",
            "☕", "🍜", "🌸", "☀️", "🌙", "💯", "👌", "🤝", "💪", "🙌"
        )
    ),
    EmojiCategory(
        "faces", "Cảm xúc", "😊",
        listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃",
            "😉", "😊", "😇", "🥰", "😍", "🤩", "😘", "😗", "😚", "😋",
            "😛", "😜", "🤪", "😝", "🤑", "🤗", "🤭", "🤫", "🤔", "🤐",
            "😐", "😑", "😶", "😏", "😒", "🙄", "😬", "😮‍💨", "😌", "😔",
            "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🥵", "🥶", "🥳"
        )
    ),
    EmojiCategory(
        "hands", "Cử chỉ", "👋",
        listOf(
            "👋", "🤚", "🖐️", "✋", "👌", "🤌", "🤏", "✌️", "🤞", "🫰",
            "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "👍", "👎", "✊",
            "👊", "🤛", "🤜", "👏", "🙌", "🫶", "👐", "🤲", "🤝", "🙏",
            "✍️", "💅", "💪", "🦾", "☝️", "🫵"
        )
    ),
    EmojiCategory(
        "hearts", "Trái tim", "❤️",
        listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🤎", "🖤", "🤍", "🩷",
            "🩵", "🩶", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟",
            "❣️", "💔", "❤️‍🔥", "❤️‍🩹", "🫶", "💌", "💐", "🌹", "🌷", "🌸"
        )
    ),
    EmojiCategory(
        "life", "Đời sống", "☕",
        listOf(
            "☕", "🍵", "🧋", "🥤", "🍺", "🍜", "🍚", "🥖", "🍰",
            "📱", "⌨️", "💻", "🎧", "📷", "🎮", "🎵", "🎸", "✈️", "🛵",
            "🏠", "🌳", "⛰️", "🌊", "🌧️", "🌈", "⭐", "🔥", "💡", "📌"
        )
    ),
    EmojiCategory(
        "kaomoji", "Ký tự vui", "^_^",
        listOf(
            "^_^", "(^_^)", "(≧▽≦)", "(づ｡◕‿‿◕｡)づ", "¯\\_(ツ)_/¯",
            "(¬‿¬)", "(ಥ_ಥ)", "(•̀ᴗ•́)و", "♡(ŐωŐ人)", "( T_T)＼(^-^ )",
            "(*^▽^*)", "(o_o)", "(๑˃̵ᴗ˂̵)و", "ʕ•ᴥ•ʔ", "(=^･ω･^=)",
            "(╯°□°）╯︵ ┻━┻", "ヾ(＾-＾)ノ", "( ˘ ³˘)♥"
        )
    )
)

/**
 * 1:1 port of src/components/EmojiPanel.tsx
 */
@Composable
fun EmojiPanel(
    theme: KeyboardThemeTokens,
    heightDp: Dp,
    onSelect: (String) -> Unit,
    onBackspace: () -> Unit,
    onBack: () -> Unit
) {
    var categoryId by remember { mutableStateOf("recent") }
    var query by remember { mutableStateOf("") }

    val activeCategory = EMOJI_CATEGORIES.firstOrNull { it.id == categoryId } ?: EMOJI_CATEGORIES.first()
    val visibleItems = remember(activeCategory, query) {
        if (query.isBlank()) activeCategory.items
        else {
            val q = query.trim().lowercase()
            val matched = EMOJI_CATEGORIES.filter {
                it.label.lowercase().contains(q) || it.id.contains(q)
            }.flatMap { it.items }.distinct()
            if (matched.isNotEmpty()) matched else activeCategory.items
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .background(theme.boardBg)
    ) {
        // Search bar row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.toolbarBg)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.fnKeyBg)
                    .clickable { onBack() }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại bàn phím",
                    tint = theme.fnKeyText,
                    modifier = Modifier.size(16.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(theme.keyBg)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = theme.keyText.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Lọc nhóm: cảm xúc, tim, đời sống...",
                            fontSize = 12.sp,
                            color = theme.keyText.copy(alpha = 0.55f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = theme.keyText, fontSize = 12.sp),
                        cursorBrush = SolidColor(theme.keyText),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.fnKeyBg)
                    .clickable { onBackspace() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Xóa",
                    tint = theme.fnKeyText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        HorizontalDivider(color = theme.divider, thickness = 1.dp)

        // Category tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EMOJI_CATEGORIES.forEach { cat ->
                val active = cat.id == categoryId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) theme.suggestionActiveBg else Color.Transparent)
                        .clickable {
                            categoryId = cat.id
                            query = ""
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (active) theme.keyText else theme.keyHintText
                    )
                }
            }
        }
        HorizontalDivider(color = theme.divider, thickness = 1.dp)

        // Grid
        val isKaomoji = activeCategory.id == "kaomoji"
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isKaomoji) 2 else 7),
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(if (isKaomoji) 6.dp else 4.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isKaomoji) 6.dp else 4.dp)
        ) {
            items(visibleItems) { item ->
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isKaomoji) theme.keyBg else Color.Transparent)
                        .clickable { onSelect(item) }
                        .padding(horizontal = if (isKaomoji) 8.dp else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        fontSize = if (isKaomoji) 12.sp else 20.sp,
                        fontWeight = if (isKaomoji) FontWeight.Medium else FontWeight.Normal,
                        color = theme.keyText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
