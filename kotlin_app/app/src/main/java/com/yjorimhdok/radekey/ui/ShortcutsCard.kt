package com.yjorimhdok.radekey.ui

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yjorimhdok.radekey.i18n.getAppStrings
import com.yjorimhdok.radekey.model.AppLanguage
import com.yjorimhdok.radekey.model.TextShortcut
import com.yjorimhdok.radekey.theme.OffsetPoppy

/**
 * 1:1 port of src/components/ShortcutsCard.tsx
 * List-first layout with a '+' button that opens a modal dialog to add a new shortcut.
 */
@Composable
fun ShortcutsCard(
    shortcuts: List<TextShortcut>,
    appLanguage: AppLanguage = AppLanguage.VI,
    onAdd: (trigger: String, expansion: String) -> Unit,
    onToggle: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = getAppStrings(appLanguage)
    var dialogOpen by remember { mutableStateOf(false) }
    var trigger by remember { mutableStateOf("") }
    var expansion by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun openDialog() {
        trigger = ""
        expansion = ""
        error = null
        dialogOpen = true
    }

    fun closeDialog() {
        dialogOpen = false
        error = null
    }

    fun submit() {
        val cleanTrigger = trigger.trim().lowercase().replace(Regex("\\s+"), "")
        val cleanExpansion = expansion.trim()
        if (cleanTrigger.isEmpty() || cleanExpansion.isEmpty()) {
            error = s.shortcutErrEmpty
            return
        }
        if (shortcuts.any { it.trigger.lowercase() == cleanTrigger }) {
            error = s.shortcutErrExists(cleanTrigger)
            return
        }
        error = null
        onAdd(cleanTrigger, cleanExpansion)
        trigger = ""
        expansion = ""
        dialogOpen = false
    }

    PremiumCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.shortcutsTitle,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                color = OffsetPoppy.Colors.ink
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(OffsetPoppy.Colors.ink)
                    .clickable { openDialog() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = s.shortcutAdd,
                    tint = OffsetPoppy.Colors.onInk,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        if (shortcuts.isEmpty()) {
            Text(
                text = if (appLanguage == AppLanguage.EDE) "Ka hiu klei čih klah čŭn" else "Chưa có từ gõ tắt",
                fontSize = 13.5.sp,
                color = OffsetPoppy.Colors.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
            )
        } else {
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

    if (dialogOpen) {
        Dialog(
            onDismissRequest = { closeDialog() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .shadow(24.dp, RoundedCornerShape(OffsetPoppy.Radii.card))
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.EDE) "Mtŭk klei čih klah čŭn" else "Thêm từ gõ tắt",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OffsetPoppy.Colors.ink
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.canvas)
                            .clickable { closeDialog() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Đóng hộp thoại",
                            tint = OffsetPoppy.Colors.ink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                PillInputField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    placeholder = s.shortcutTriggerPh,
                    mono = true
                )
                PillInputField(
                    value = expansion,
                    onValueChange = { expansion = it },
                    placeholder = s.shortcutExpansionPh,
                    mono = false
                )

                error?.let {
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFC2185B),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.canvas)
                            .clickable { closeDialog() }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (appLanguage == AppLanguage.EDE) "Phŭi" else "Hủy",
                            color = OffsetPoppy.Colors.ink,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.ink)
                            .clickable { submit() }
                            .padding(horizontal = 20.dp),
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
                            text = s.shortcutAdd,
                            color = OffsetPoppy.Colors.onInk,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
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
