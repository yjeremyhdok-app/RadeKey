package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.ClipboardItem
import com.yjorimhdok.radekey.model.KeyboardThemeTokens

/**
 * 1:1 port of src/components/ClipboardPanel.tsx
 */
@Composable
fun ClipboardPanel(
    theme: KeyboardThemeTokens,
    heightDp: Dp,
    items: List<ClipboardItem>,
    currentText: String,
    onPaste: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDelete: (String) -> Unit,
    onSaveCurrent: () -> Unit,
    onBack: () -> Unit
) {
    val sorted = items.sortedWith(
        compareByDescending<ClipboardItem> { it.pinned }.thenByDescending { it.createdAt }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .background(theme.boardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.toolbarBg)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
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
                Text(
                    text = "Bảng nhớ tạm",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.keyText
                )
            }

            val canSave = currentText.isNotBlank()
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .alpha(if (canSave) 1f else 0.4f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.accentBg)
                    .clickable(enabled = canSave) { onSaveCurrent() }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = theme.accentText,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Lưu đoạn đang gõ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = theme.accentText
                )
            }
        }
        HorizontalDivider(color = theme.divider, thickness = 1.dp)

        if (sorted.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Bảng nhớ tạm đang trống",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = theme.keyText.copy(alpha = 0.8f)
                )
                Text(
                    text = "Lưu câu thường dùng để chèn nhanh chỉ với một lần chạm.",
                    fontSize = 12.sp,
                    color = theme.keyText.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sorted, key = { it.id }) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.keyBg)
                            .border(1.dp, theme.keyBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.text,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = theme.keyText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 36.dp)
                                .clickable { onPaste(item.text) }
                        )
                        HorizontalDivider(color = theme.divider, thickness = 1.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (item.pinned) "Đã ghim" else "Gần đây",
                                fontSize = 11.sp,
                                color = theme.keyHintText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onTogglePin(item.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (item.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = if (item.pinned) "Bỏ ghim" else "Ghim mục này",
                                        tint = if (item.pinned) theme.accentBg else theme.keyHintText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onDelete(item.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Xóa mục này",
                                        tint = theme.keyHintText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
