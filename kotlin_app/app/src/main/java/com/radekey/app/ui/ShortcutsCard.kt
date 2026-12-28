package com.radekey.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.radekey.app.model.TextShortcut
import com.radekey.app.theme.OffsetPoppy

/**
 * 1:1 port of src/components/ShortcutsCard.tsx
 */
@Composable
fun ShortcutsCard(
    shortcuts: List<TextShortcut>,
    onAdd: (trigger: String, expansion: String) -> Unit,
    onToggle: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var trigger by remember { mutableStateOf("") }
    var expansion by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val cleanTrigger = trigger.trim().lowercase().replace(Regex("\\s+"), "")
        val cleanExpansion = expansion.trim()
        if (cleanTrigger.isEmpty() || cleanExpansion.isEmpty()) {
            error = "Nhập cả phím tắt lẫn nội dung mở rộng."
            return
        }
        if (shortcuts.any { it.trigger.lowercase() == cleanTrigger }) {
            error = "Phím tắt \"$cleanTrigger\" đã tồn tại."
            return
        }
        error = null
        onAdd(cleanTrigger, cleanExpansion)
        trigger = ""
        expansion = ""
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
            .background(OffsetPoppy.Colors.card)
            .padding(OffsetPoppy.Spacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Từ điển gõ tắt",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = OffsetPoppy.Colors.ink
            )
            Text(
                text = "${shortcuts.count { it.enabled }} / ${shortcuts.size} đang bật",
                fontSize = 12.sp,
                color = OffsetPoppy.Colors.secondary
            )
        }

        Text(
            text = "Gõ từ viết tắt rồi bấm phím Cách hoặc Enter để tự động mở rộng câu đầy đủ.",
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = OffsetPoppy.Colors.secondary
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PillInputField(
                value = trigger,
                onValueChange = { trigger = it },
                placeholder = "Viết tắt (vd: bmt)",
                mono = true
            )
            PillInputField(
                value = expansion,
                onValueChange = { expansion = it },
                placeholder = "Nội dung (vd: Buôn Ma Thuột)",
                mono = false
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(OffsetPoppy.Colors.ink)
                    .clickable { submit() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = OffsetPoppy.Colors.onInk,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Thêm",
                    color = OffsetPoppy.Colors.onInk,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }

        error?.let {
            Text(
                text = it,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFC2185B),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        if (shortcuts.isNotEmpty()) {
            Column {
                shortcuts.forEachIndexed { idx, item ->
                    val dot = when (idx % 3) {
                        0 -> OffsetPoppy.Colors.cyan
                        1 -> OffsetPoppy.Colors.magenta
                        else -> OffsetPoppy.Colors.yellow
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (item.enabled) dot else OffsetPoppy.Colors.canvas)
                                    .clickable { onToggle(item.id) }
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = item.trigger,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (item.enabled) TextDecoration.None else TextDecoration.LineThrough,
                                    color = OffsetPoppy.Colors.ink,
                                    modifier = Modifier.alpha(if (item.enabled) 1f else 0.45f)
                                )
                                Text(
                                    text = "→",
                                    fontSize = 13.sp,
                                    color = OffsetPoppy.Colors.secondary
                                )
                                Text(
                                    text = item.expansion,
                                    fontSize = 14.sp,
                                    color = OffsetPoppy.Colors.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (item.enabled) 1f else 0.45f)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDelete(item.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Xóa phím tắt ${item.trigger}",
                                tint = OffsetPoppy.Colors.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (idx < shortcuts.lastIndex) {
                        HorizontalDivider(color = OffsetPoppy.Colors.canvas, thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PillInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    mono: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(OffsetPoppy.Colors.canvas)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                fontSize = 13.5.sp,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                color = OffsetPoppy.Colors.secondary.copy(alpha = 0.7f)
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = OffsetPoppy.Colors.ink,
                fontSize = 13.5.sp,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default
            ),
            cursorBrush = SolidColor(OffsetPoppy.Colors.ink),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
