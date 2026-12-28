package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.SelectAll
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.KeyboardThemeTokens

/**
 * 1:1 port of src/components/TextEditPanel.tsx
 */
@Composable
fun TextEditPanel(
    theme: KeyboardThemeTokens,
    heightDp: Dp,
    hasSelection: Boolean,
    onMoveCaret: (delta: Int, extend: Boolean) -> Unit,
    onMoveLine: (dir: String) -> Unit,
    onMoveEdge: (edge: String) -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onBackspace: () -> Unit,
    onBack: () -> Unit
) {
    var selecting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .background(theme.boardBg)
    ) {
        // Header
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
                    text = "Điều khiển con trỏ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.keyText
                )
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.keyBg)
                    .border(1.dp, theme.keyBorder, RoundedCornerShape(8.dp))
                    .clickable { onSelectAll() }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.SelectAll, null, tint = theme.keyText, modifier = Modifier.size(14.dp))
                Text("Chọn hết", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = theme.keyText)
            }
        }
        HorizontalDivider(color = theme.divider, thickness = 1.dp)

        // Main D-pad & quick actions
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left column: edge + select toggle
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditActionBtn("Đầu văn bản", theme.fnKeyBg, theme.fnKeyText, theme.keyBorder, Modifier.weight(1f)) {
                    onMoveEdge("start")
                }
                EditActionBtn(
                    text = if (selecting) "Đang chọn" else "Chọn chữ",
                    bg = if (selecting) theme.accentBg else theme.fnKeyBg,
                    fg = if (selecting) theme.accentText else theme.fnKeyText,
                    border = theme.keyBorder,
                    modifier = Modifier.weight(1f),
                    bold = true
                ) { selecting = !selecting }
                EditActionBtn("Cuối văn bản", theme.fnKeyBg, theme.fnKeyText, theme.keyBorder, Modifier.weight(1f)) {
                    onMoveEdge("end")
                }
            }

            // Center directional pad
            Column(
                modifier = Modifier
                    .weight(1.4f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Spacer(Modifier.weight(1f))
                    DpadIconBtn(Icons.Default.ArrowUpward, "Lên một dòng", theme.keyBg, theme.keyText, theme.keyBorder, Modifier.weight(1f)) {
                        onMoveLine("up")
                    }
                    Spacer(Modifier.weight(1f))
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DpadIconBtn(Icons.AutoMirrored.Filled.ArrowBack, "Sang trái", theme.keyBg, theme.keyText, theme.keyBorder, Modifier.weight(1f)) {
                        onMoveCaret(-1, selecting)
                    }
                    DpadIconBtn(Icons.AutoMirrored.Filled.Backspace, "Xóa", theme.fnKeyBg, theme.fnKeyText, theme.keyBorder, Modifier.weight(1f)) {
                        onBackspace()
                    }
                    DpadIconBtn(Icons.AutoMirrored.Filled.ArrowForward, "Sang phải", theme.keyBg, theme.keyText, theme.keyBorder, Modifier.weight(1f)) {
                        onMoveCaret(1, selecting)
                    }
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Spacer(Modifier.weight(1f))
                    DpadIconBtn(Icons.Default.ArrowDownward, "Xuống một dòng", theme.keyBg, theme.keyText, theme.keyBorder, Modifier.weight(1f)) {
                        onMoveLine("down")
                    }
                    Spacer(Modifier.weight(1f))
                }
            }

            // Right column: Copy / Cut / Paste
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditIconTextBtn(Icons.Default.ContentCopy, "Sao chép", theme.keyBg, theme.keyText, theme.keyBorder, true, Modifier.weight(1f), onCopy)
                EditIconTextBtn(Icons.Default.ContentCut, "Cắt", theme.keyBg, theme.keyText, theme.keyBorder, hasSelection, Modifier.weight(1f), onCut)
                EditIconTextBtn(Icons.Default.ContentPaste, "Dán", theme.accentBg, theme.accentText, Color.Transparent, true, Modifier.weight(1f), onPaste)
            }
        }
    }
}

@Composable
private fun EditActionBtn(
    text: String,
    bg: Color,
    fg: Color,
    border: Color,
    modifier: Modifier,
    bold: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DpadIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cd: String,
    bg: Color,
    fg: Color,
    border: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, cd, tint = fg, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun EditIconTextBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    bg: Color,
    fg: Color,
    border: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(14.dp))
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
