package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.theme.OffsetPoppy

/**
 * 1:1 port of updated src/components/PreviewStage.tsx
 * Fills all space above the docked keyboard and sets readOnly = true so the Android
 * system keyboard is never invoked.
 */
@Composable
fun PreviewStage(
    inputMode: InputMode,
    textFieldValue: TextFieldValue,
    keyboardOpen: Boolean,
    onValueChange: (TextFieldValue) -> Unit,
    onOpenKeyboard: () -> Unit,
    onLoadSample: (kind: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        keyboardController?.hide()
    }

    val placeholder = when (inputMode) {
        InputMode.EDE -> "Thử gõ Êđê: bb→ƀ, cc→č, dd→đ, oo→ô, ee→ê, ii→ĭ, ox→ŏ, ôx→ô̆, âx→â̆, uu→ŭ, aa→â, ow→ơ..."
        InputMode.VI_VNI -> "Thử gõ VNI (vd: Tie6ng1 Vie6t5 tre6n Android)..."
        InputMode.EN -> "Start typing or swipe across RadeKey..."
        InputMode.VI_TELEX -> "Thử gõ Telex (vd: Xin chao, ddaay laf banf phims RadeKey)..."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OffsetPoppy.Colors.card)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    keyboardController?.hide()
                    onOpenKeyboard()
                }
        ) {
            if (textFieldValue.text.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = OffsetPoppy.Colors.secondary.copy(alpha = 0.65f)
                )
            }
            BasicTextField(
                value = textFieldValue,
                onValueChange = { next ->
                    keyboardController?.hide()
                    onValueChange(next)
                },
                readOnly = true,
                textStyle = TextStyle(
                    color = OffsetPoppy.Colors.ink,
                    fontSize = 16.sp,
                    lineHeight = 25.sp
                ),
                cursorBrush = SolidColor(OffsetPoppy.Colors.ink),
                modifier = Modifier.fillMaxSize()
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
                        modifier = Modifier.clickable {
                            keyboardController?.hide()
                            onLoadSample("vi")
                        }
                    )
                    Text("·", fontSize = 12.sp, color = OffsetPoppy.Colors.secondary)
                    Text(
                        text = "Mẫu tiếng Êđê",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OffsetPoppy.Colors.ink,
                        modifier = Modifier.clickable {
                            keyboardController?.hide()
                            onLoadSample("ede")
                        }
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
                        .clickable {
                            keyboardController?.hide()
                            onOpenKeyboard()
                        }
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
