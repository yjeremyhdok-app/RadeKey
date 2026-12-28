package com.yjorimhdok.radekey.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.theme.OffsetPoppy

/**
 * 1:1 port of updated src/components/PreviewStage.tsx
 * Clean typing area with no status bar, no Ghi chú nhanh header, no mode switchers.
 */
@Composable
fun PreviewStage(
    inputMode: InputMode,
    textFieldValue: TextFieldValue,
    keyboardOpen: Boolean,
    onValueChange: (TextFieldValue) -> Unit,
    onOpenKeyboard: () -> Unit,
    onLoadSample: (kind: String) -> Unit
) {
    val placeholder = when (inputMode) {
        InputMode.EDE -> "Thử gõ Êđê: bb→ƀ, cc→č, dd→đ, oo→ô, ee→ê, ii→ĭ, ox→ŏ, ôx→ô̆, âx→â̆, uu→ŭ, aa→â, ow→ơ..."
        InputMode.VI_VNI -> "Thử gõ VNI (vd: Tie6ng1 Vie6t5 tre6n Android)..."
        InputMode.EN -> "Start typing or swipe across RadeKey..."
        InputMode.VI_TELEX -> "Thử gõ Telex (vd: Xin chao, ddaay laf banf phims RadeKey)..."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OffsetPoppy.Colors.card)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .heightIn(min = 165.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 115.dp)
                .clickable { onOpenKeyboard() }
        ) {
            if (textFieldValue.text.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 15.5.sp,
                    lineHeight = 24.sp,
                    color = OffsetPoppy.Colors.secondary.copy(alpha = 0.65f)
                )
            }
            BasicTextField(
                value = textFieldValue,
                onValueChange = { next -> onValueChange(next) },
                textStyle = TextStyle(
                    color = OffsetPoppy.Colors.ink,
                    fontSize = 15.5.sp,
                    lineHeight = 24.sp
                ),
                cursorBrush = SolidColor(OffsetPoppy.Colors.ink),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (textFieldValue.text.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Chèn nhanh:", fontSize = 12.sp, color = OffsetPoppy.Colors.secondary)
                    Text(
                        text = "Mẫu tiếng Việt",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OffsetPoppy.Colors.ink,
                        modifier = Modifier.clickable { onLoadSample("vi") }
                    )
                    Text("·", fontSize = 12.sp, color = OffsetPoppy.Colors.secondary)
                    Text(
                        text = "Mẫu tiếng Êđê",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OffsetPoppy.Colors.ink,
                        modifier = Modifier.clickable { onLoadSample("ede") }
                    )
                }
            } else {
                Spacer(Modifier.size(1.dp))
            }

            if (!keyboardOpen) {
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(OffsetPoppy.Colors.ink)
                        .clickable { onOpenKeyboard() }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Keyboard, null, tint = OffsetPoppy.Colors.onInk, modifier = Modifier.size(14.dp))
                    Text("Mở phím", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.onInk)
                }
            }
        }
    }
}
