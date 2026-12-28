package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.yjorimhdok.radekey.engine.TypingEngine
import com.yjorimhdok.radekey.model.ClipboardItem
import com.yjorimhdok.radekey.model.INPUT_MODE_META
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KEYBOARD_THEMES
import com.yjorimhdok.radekey.model.KeyVisualStyle
import com.yjorimhdok.radekey.model.KeyboardLayer
import com.yjorimhdok.radekey.model.KeyboardPanel
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.KeyboardThemeTokens
import com.yjorimhdok.radekey.model.OneHandedMode
import com.yjorimhdok.radekey.model.ShiftState
import com.yjorimhdok.radekey.theme.OffsetPoppy
import kotlin.math.abs

private val ROW_1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
private val ROW_2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
private val ROW_3 = listOf("z", "x", "c", "v", "b", "n", "m")
private val NUM_ROW = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

private val SYM1_ROW_1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val SYM1_ROW_2 = listOf("@", "#", "₫", "_", "&", "-", "+", "(", ")", "/")
private val SYM1_ROW_3 = listOf("*", "\"", "'", ":", ";", "!", "?")

private val SYM2_ROW_1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "Δ")
private val SYM2_ROW_2 = listOf("£", "€", "$", "¢", "^", "°", "=", "{", "}", "\\")
private val SYM2_ROW_3 = listOf("%", "©", "®", "™", "✓", "[", "]")

private val ROW_HINTS = mapOf(
    "q" to "1", "w" to "2", "e" to "3", "r" to "4", "t" to "5",
    "y" to "6", "u" to "7", "i" to "8", "o" to "9", "p" to "0"
)

/**
 * 1:1 port of src/components/AndroidKeyboard.tsx
 */
@Composable
fun AndroidKeyboard(
    settings: KeyboardSettings,
    suggestions: List<String>,
    currentText: String,
    clipboardItems: List<ClipboardItem>,
    shiftState: ShiftState,
    hasSelection: Boolean,
    translateApiBaseUrl: String,
    onShiftChange: (ShiftState) -> Unit,
    onKeyChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onMoveCaret: (delta: Int, extend: Boolean) -> Unit,
    onMoveLine: (dir: String) -> Unit,
    onMoveEdge: (edge: String) -> Unit,
    onSelectAll: () -> Unit,
    onCopyText: () -> Unit,
    onCutText: () -> Unit,
    onPasteSystem: () -> Unit,
    onSuggestionPick: (String) -> Unit,
    onCycleInputMode: () -> Unit,
    onToggleOneHanded: (OneHandedMode?) -> Unit,
    onOpenSettings: () -> Unit,
    onVoiceSimulate: () -> Unit,
    onPasteClipboard: (String) -> Unit,
    onTogglePinClipboard: (String) -> Unit,
    onDeleteClipboard: (String) -> Unit,
    onSaveCurrentToClipboard: () -> Unit,
    onCollapse: () -> Unit
) {
    val theme = KEYBOARD_THEMES[settings.theme]!!
    var layer by remember { mutableStateOf(KeyboardLayer.ALPHA) }
    var panel by remember { mutableStateOf(KeyboardPanel.KEYS) }
    var showToolsStrip by remember { mutableStateOf(false) }
    var lastShiftTapMs by remember { mutableLongStateOf(0L) }
    var spaceSliding by remember { mutableStateOf(false) }
    var spaceDragAccum by remember { mutableStateOf(0f) }
    var longPressOptions by remember { mutableStateOf<List<String>?>(null) }

    val keyHeight = settings.heightPreset.keyHeightDp.dp
    val isUpper = shiftState != ShiftState.OFF
    val keyRadius = when (settings.keyStyle) {
        KeyVisualStyle.IPHONE -> 6.dp
        KeyVisualStyle.GBOARD -> 10.dp
        KeyVisualStyle.HYBRID -> 8.dp
    }
    val showBorder = settings.showKeyBorders || settings.keyStyle == KeyVisualStyle.IPHONE

    val panelHeightDp: Dp = remember(settings.heightPreset, settings.inputMode, settings.showNumberRow) {
        val rows = if (settings.showNumberRow) 5 else 4
        val edeBonus = if (settings.inputMode == InputMode.EDE) 38 else 0
        (rows * (settings.heightPreset.keyHeightDp + 7) + edeBonus + 52).dp
    }

    fun displayChar(ch: String): String =
        if (layer == KeyboardLayer.ALPHA && isUpper && ch.length == 1 && ch[0] in 'a'..'z') {
            ch.uppercase()
        } else ch

    fun getAlternates(baseKey: String): List<String> {
        val raw = TypingEngine.LONG_PRESS_MAP[baseKey.lowercase()] ?: return emptyList()
        return if (layer == KeyboardLayer.ALPHA && isUpper) {
            raw.map { ch -> ch.uppercase() }
        } else raw
    }

    fun handleShiftTap() {
        val now = System.currentTimeMillis()
        if (now - lastShiftTapMs < 280L) {
            onShiftChange(if (shiftState == ShiftState.CAPS) ShiftState.OFF else ShiftState.CAPS)
        } else {
            onShiftChange(if (shiftState == ShiftState.OFF) ShiftState.ONCE else ShiftState.OFF)
        }
        lastShiftTapMs = now
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.boardBg)
    ) {
        // Toolbar strip (only shown when on main KEYS panel)
        if (panel == KeyboardPanel.KEYS) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(theme.toolbarBg)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Grid toggle
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (showToolsStrip) theme.suggestionActiveBg else Color.Transparent)
                        .clickable { showToolsStrip = !showToolsStrip },
                    contentAlignment = Alignment.Center
                ) {
                    if (showToolsStrip) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Hiện gợi ý từ", tint = theme.keyText, modifier = Modifier.size(16.dp))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(Modifier.size(5.dp).background(theme.keyHintText, RoundedCornerShape(1.dp)))
                                Box(Modifier.size(5.dp).background(theme.keyHintText, RoundedCornerShape(1.dp)))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(Modifier.size(5.dp).background(theme.keyHintText, RoundedCornerShape(1.dp)))
                                Box(Modifier.size(5.dp).background(theme.keyHintText, RoundedCornerShape(1.dp)))
                            }
                        }
                    }
                }

                // Quick 1-tap Translate trigger even while suggestions are visible
                if (!showToolsStrip && settings.showSuggestions) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (panel == KeyboardPanel.TRANSLATE) theme.suggestionActiveBg else Color.Transparent)
                            .clickable { panel = if (panel == KeyboardPanel.TRANSLATE) KeyboardPanel.KEYS else KeyboardPanel.TRANSLATE },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Translate, "Dịch văn bản", tint = theme.keyText, modifier = Modifier.size(16.dp))
                    }
                }

                if (showToolsStrip || !settings.showSuggestions) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolIconBtn(Icons.Default.Translate, "Dịch văn bản", theme, panel == KeyboardPanel.TRANSLATE) {
                            panel = if (panel == KeyboardPanel.TRANSLATE) KeyboardPanel.KEYS else KeyboardPanel.TRANSLATE
                        }
                        ToolIconBtn(Icons.Default.EmojiEmotions, "Emoji", theme, panel == KeyboardPanel.EMOJI) {
                            panel = if (panel == KeyboardPanel.EMOJI) KeyboardPanel.KEYS else KeyboardPanel.EMOJI
                        }
                        ToolIconBtn(Icons.Default.ContentPaste, "Bảng nhớ tạm", theme, panel == KeyboardPanel.CLIPBOARD) {
                            panel = if (panel == KeyboardPanel.CLIPBOARD) KeyboardPanel.KEYS else KeyboardPanel.CLIPBOARD
                        }
                        ToolIconBtn(Icons.Default.TextFields, "Điều khiển con trỏ", theme, panel == KeyboardPanel.EDIT) {
                            panel = if (panel == KeyboardPanel.EDIT) KeyboardPanel.KEYS else KeyboardPanel.EDIT
                        }
                        ToolIconBtn(Icons.Default.Smartphone, "Chế độ một tay", theme, settings.oneHanded != OneHandedMode.OFF) {
                            onToggleOneHanded(if (settings.oneHanded == OneHandedMode.OFF) OneHandedMode.RIGHT else OneHandedMode.OFF)
                        }
                        ToolIconBtn(Icons.Default.Settings, "Cài đặt bàn phím", theme, false) {
                            onOpenSettings()
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        suggestions.take(3).forEachIndexed { idx, word ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSuggestionPick(word) }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = word,
                                    fontSize = 13.sp,
                                    fontWeight = if (idx == 1) FontWeight.SemiBold else FontWeight.Normal,
                                    color = theme.suggestionText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (idx < 2) {
                                Box(Modifier.width(1.dp).height(16.dp).background(theme.divider))
                            }
                        }
                    }
                }

                // Mic shortcut
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onVoiceSimulate() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, "Nhập giọng nói mô phỏng", tint = theme.keyText, modifier = Modifier.size(16.dp))
                }
            }
            HorizontalDivider(color = theme.divider, thickness = 1.dp)
        }

        // Body content or sub-panel
        when (panel) {
            KeyboardPanel.EMOJI -> EmojiPanel(
                theme = theme,
                heightDp = panelHeightDp,
                onSelect = { onKeyChar(it) },
                onBackspace = onBackspace,
                onBack = { panel = KeyboardPanel.KEYS }
            )
            KeyboardPanel.CLIPBOARD -> ClipboardPanel(
                theme = theme,
                heightDp = panelHeightDp,
                items = clipboardItems,
                currentText = currentText,
                onPaste = {
                    onPasteClipboard(it)
                    panel = KeyboardPanel.KEYS
                },
                onTogglePin = onTogglePinClipboard,
                onDelete = onDeleteClipboard,
                onSaveCurrent = onSaveCurrentToClipboard,
                onBack = { panel = KeyboardPanel.KEYS }
            )
            KeyboardPanel.TRANSLATE -> TranslatePanel(
                theme = theme,
                heightDp = panelHeightDp,
                initialText = currentText,
                apiBaseUrl = translateApiBaseUrl,
                onInsert = {
                    onPasteClipboard(it)
                    panel = KeyboardPanel.KEYS
                },
                onBack = { panel = KeyboardPanel.KEYS }
            )
            KeyboardPanel.EDIT -> TextEditPanel(
                theme = theme,
                heightDp = panelHeightDp,
                hasSelection = hasSelection,
                onMoveCaret = onMoveCaret,
                onMoveLine = onMoveLine,
                onMoveEdge = onMoveEdge,
                onSelectAll = onSelectAll,
                onCopy = onCopyText,
                onCut = onCutText,
                onPaste = onPasteSystem,
                onBackspace = onBackspace,
                onBack = { panel = KeyboardPanel.KEYS }
            )
            KeyboardPanel.KEYS -> {
                val keyboardContent: @Composable () -> Unit = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 5.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // Êđê quick special char strip
                        if (layer == KeyboardLayer.ALPHA && settings.inputMode == InputMode.EDE) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TypingEngine.EDE_QUICK_CHARS.forEach { ch ->
                                    val shown = if (isUpper) ch.uppercase() else ch
                                    Box(
                                        modifier = Modifier
                                            .height(32.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(theme.keyBg)
                                            .border(1.dp, theme.keyBorder, RoundedCornerShape(7.dp))
                                            .clickable { onKeyChar(shown) }
                                            .padding(horizontal = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(shown, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = theme.keyText)
                                    }
                                }
                            }
                        }

                        // Optional number row
                        if (layer == KeyboardLayer.ALPHA && settings.showNumberRow) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                NUM_ROW.forEach { num ->
                                    KeyButton(
                                        label = num,
                                        theme = theme,
                                        keyRadius = keyRadius,
                                        showBorder = showBorder,
                                        height = (settings.heightPreset.keyHeightDp - 10).coerceAtLeast(32).dp,
                                        modifier = Modifier.weight(1f),
                                        onTap = { onKeyChar(num) },
                                        onLongPress = {
                                            val alts = getAlternates(num)
                                            if (alts.isNotEmpty()) longPressOptions = alts
                                        }
                                    )
                                }
                            }
                        }

                        // Row 1
                        val r1 = when (layer) {
                            KeyboardLayer.ALPHA -> ROW_1
                            KeyboardLayer.SYMBOLS_1 -> SYM1_ROW_1
                            KeyboardLayer.SYMBOLS_2 -> SYM2_ROW_1
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            r1.forEach { k ->
                                val edeAlt = if (settings.inputMode == InputMode.EDE && k in setOf("b", "c", "d", "n")) {
                                    when (k) { "b" -> "ƀ"; "c" -> "č"; "d" -> "đ"; else -> "ñ" }
                                } else null
                                KeyButton(
                                    label = displayChar(k),
                                    hint = if (layer == KeyboardLayer.ALPHA && !settings.showNumberRow) ROW_HINTS[k] else edeAlt,
                                    theme = theme,
                                    keyRadius = keyRadius,
                                    showBorder = showBorder,
                                    height = keyHeight,
                                    modifier = Modifier.weight(1f),
                                    onTap = { onKeyChar(displayChar(k)) },
                                    onLongPress = {
                                        val alts = getAlternates(k)
                                        if (alts.isNotEmpty()) longPressOptions = alts
                                    }
                                )
                            }
                        }

                        // Row 2
                        val r2 = when (layer) {
                            KeyboardLayer.ALPHA -> ROW_2
                            KeyboardLayer.SYMBOLS_1 -> SYM1_ROW_2
                            KeyboardLayer.SYMBOLS_2 -> SYM2_ROW_2
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (layer == KeyboardLayer.ALPHA) 14.dp else 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            r2.forEach { k ->
                                val edeAlt = if (settings.inputMode == InputMode.EDE && k in setOf("b", "c", "d", "n")) {
                                    when (k) { "b" -> "ƀ"; "c" -> "č"; "d" -> "đ"; else -> "ñ" }
                                } else null
                                KeyButton(
                                    label = displayChar(k),
                                    hint = edeAlt,
                                    theme = theme,
                                    keyRadius = keyRadius,
                                    showBorder = showBorder,
                                    height = keyHeight,
                                    modifier = Modifier.weight(1f),
                                    onTap = { onKeyChar(displayChar(k)) },
                                    onLongPress = {
                                        val alts = getAlternates(k)
                                        if (alts.isNotEmpty()) longPressOptions = alts
                                    }
                                )
                            }
                        }

                        // Row 3
                        val r3 = when (layer) {
                            KeyboardLayer.ALPHA -> ROW_3
                            KeyboardLayer.SYMBOLS_1 -> SYM1_ROW_3
                            KeyboardLayer.SYMBOLS_2 -> SYM2_ROW_3
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (layer == KeyboardLayer.ALPHA) {
                                val shiftBg = when (shiftState) {
                                    ShiftState.CAPS -> theme.accentBg
                                    ShiftState.ONCE -> theme.suggestionActiveBg
                                    ShiftState.OFF -> theme.fnKeyBg
                                }
                                val shiftFg = if (shiftState == ShiftState.CAPS) theme.accentText else theme.fnKeyText
                                Box(
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .height(keyHeight)
                                        .clip(RoundedCornerShape(keyRadius))
                                        .background(shiftBg)
                                        .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                        .clickable { handleShiftTap() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.ArrowUpward, "Phím hoa / Caps Lock", tint = shiftFg, modifier = Modifier.size(20.dp))
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .height(keyHeight)
                                        .clip(RoundedCornerShape(keyRadius))
                                        .background(theme.fnKeyBg)
                                        .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                        .clickable {
                                            layer = if (layer == KeyboardLayer.SYMBOLS_1) KeyboardLayer.SYMBOLS_2 else KeyboardLayer.SYMBOLS_1
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (layer == KeyboardLayer.SYMBOLS_1) "=\\<" else "?123",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = theme.fnKeyText
                                    )
                                }
                            }

                            r3.forEach { k ->
                                val edeAlt = if (settings.inputMode == InputMode.EDE && k in setOf("b", "c", "d", "n")) {
                                    when (k) { "b" -> "ƀ"; "c" -> "č"; "d" -> "đ"; else -> "ñ" }
                                } else null
                                KeyButton(
                                    label = displayChar(k),
                                    hint = edeAlt,
                                    theme = theme,
                                    keyRadius = keyRadius,
                                    showBorder = showBorder,
                                    height = keyHeight,
                                    modifier = Modifier.weight(1f),
                                    onTap = { onKeyChar(displayChar(k)) },
                                    onLongPress = {
                                        val alts = getAlternates(k)
                                        if (alts.isNotEmpty()) longPressOptions = alts
                                    }
                                )
                            }

                            // Backspace with swipe-left to delete word
                            Box(
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(keyHeight)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onTap = { onBackspace() })
                                    }
                                    .pointerInput(Unit) {
                                        var swiped = false
                                        var total = 0f
                                        detectHorizontalDragGestures(
                                            onDragStart = { swiped = false; total = 0f },
                                            onHorizontalDrag = { _, dragAmount ->
                                                total += dragAmount
                                                if (!swiped && total < -28f) {
                                                    swiped = true
                                                    onDeleteWord()
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, "Xóa ký tự", tint = theme.fnKeyText, modifier = Modifier.size(19.dp))
                            }
                        }

                        // Row 4 (Android bottom row)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(keyHeight)
                                    .clip(CircleShape)
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, CircleShape) else Modifier)
                                    .clickable { layer = if (layer == KeyboardLayer.ALPHA) KeyboardLayer.SYMBOLS_1 else KeyboardLayer.ALPHA },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (layer == KeyboardLayer.ALPHA) "?123" else "ABC",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.fnKeyText
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(keyHeight)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                    .clickable { onKeyChar(if (layer == KeyboardLayer.ALPHA) "," else "<") },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (layer == KeyboardLayer.ALPHA) "," else "<", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = theme.fnKeyText)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(keyHeight)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                    .clickable { onCycleInputMode() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Language, "Chuyển ngôn ngữ", tint = theme.fnKeyText, modifier = Modifier.size(18.dp))
                            }

                            // Spacebar with CMY mode dot & horizontal cursor slide
                            val modeDotColor = when (settings.inputMode) {
                                InputMode.EDE -> OffsetPoppy.Colors.cyan
                                InputMode.EN -> OffsetPoppy.Colors.yellow
                                else -> OffsetPoppy.Colors.magenta
                            }
                            Row(
                                modifier = Modifier
                                    .weight(3.8f)
                                    .height(keyHeight)
                                    .clip(CircleShape)
                                    .background(if (spaceSliding) theme.suggestionActiveBg else theme.spaceBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, CircleShape) else Modifier)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onTap = { onSpace() })
                                    }
                                    .pointerInput(Unit) {
                                        detectHorizontalDragGestures(
                                            onDragStart = {
                                                spaceDragAccum = 0f
                                                spaceSliding = false
                                            },
                                            onDragEnd = { spaceSliding = false },
                                            onDragCancel = { spaceSliding = false },
                                            onHorizontalDrag = { _, dragAmount ->
                                                spaceDragAccum += dragAmount
                                                val stepPx = 24f
                                                if (abs(spaceDragAccum) >= stepPx) {
                                                    val steps = (spaceDragAccum / stepPx).toInt()
                                                    spaceDragAccum -= steps * stepPx
                                                    spaceSliding = true
                                                    onMoveCaret(steps, false)
                                                }
                                            }
                                        )
                                    },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!spaceSliding) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(modeDotColor)
                                    )
                                }
                                Text(
                                    text = if (spaceSliding) "◀ Di chuyển con trỏ ▶"
                                    else INPUT_MODE_META[settings.inputMode]?.spaceLabel ?: "",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (spaceSliding) theme.keyText else theme.keyHintText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(keyHeight)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = { onKeyChar(".") },
                                            onLongPress = {
                                                val alts = TypingEngine.LONG_PRESS_MAP["."]
                                                if (!alts.isNullOrEmpty()) longPressOptions = alts
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(".", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = theme.fnKeyText)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(keyHeight)
                                    .clip(CircleShape)
                                    .background(theme.accentBg)
                                    .clickable { onEnter() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardReturn, "Xuống dòng", tint = theme.accentText, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }

                if (settings.oneHanded == OneHandedMode.OFF) {
                    keyboardContent()
                } else {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        if (settings.oneHanded == OneHandedMode.RIGHT) {
                            OneHandedRail(theme, OneHandedMode.RIGHT, onToggleOneHanded)
                        }
                        Box(modifier = Modifier.weight(1f)) { keyboardContent() }
                        if (settings.oneHanded == OneHandedMode.LEFT) {
                            OneHandedRail(theme, OneHandedMode.LEFT, onToggleOneHanded)
                        }
                    }
                }
            }
        }

        // Authentic Android bottom gesture navigation strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(theme.boardBg)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 28.dp)
                    .clickable { onCollapse() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.KeyboardArrowDown, "Thu gọn bàn phím", tint = theme.keyHintText, modifier = Modifier.size(16.dp))
            }

            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 4.dp)
                    .alpha(0.45f)
                    .clip(CircleShape)
                    .background(theme.keyText)
            )

            Text(
                text = INPUT_MODE_META[settings.inputMode]?.shortLabel ?: "",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = theme.keyHintText,
                modifier = Modifier
                    .clickable { onCycleInputMode() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }

    // Long-press alternate character popover
    longPressOptions?.let { options ->
        Popup(alignment = Alignment.Center, onDismissRequest = { longPressOptions = null }) {
            Row(
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.popupBg)
                    .border(1.dp, theme.keyBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                options.forEach { opt ->
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onKeyChar(opt)
                                longPressOptions = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(opt, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = theme.popupText)
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    theme: KeyboardThemeTokens,
    keyRadius: Dp,
    showBorder: Boolean,
    height: Dp,
    modifier: Modifier,
    hint: String? = null,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(keyRadius))
            .background(theme.keyBg)
            .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
            .pointerInput(label) {
                detectTapGestures(
                    onTap = { onTap() },
                    onLongPress = { onLongPress() }
                )
            }
    ) {
        if (hint != null) {
            Text(
                text = hint,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = theme.keyHintText,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp)
            )
        }
        Text(
            text = label,
            fontSize = 19.sp,
            color = theme.keyText,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun ToolIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cd: String,
    theme: KeyboardThemeTokens,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (active) theme.suggestionActiveBg else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, cd, tint = theme.keyText, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun OneHandedRail(
    theme: KeyboardThemeTokens,
    side: OneHandedMode,
    onToggleOneHanded: (OneHandedMode?) -> Unit
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .background(theme.toolbarBg)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(theme.keyBg)
                .clickable { onToggleOneHanded(OneHandedMode.OFF) },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.OpenInFull, "Mở rộng", tint = theme.keyText, modifier = Modifier.size(16.dp))
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(theme.keyBg)
                .clickable {
                    onToggleOneHanded(if (side == OneHandedMode.LEFT) OneHandedMode.RIGHT else OneHandedMode.LEFT)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (side == OneHandedMode.LEFT) Icons.AutoMirrored.Filled.KeyboardArrowLeft
                else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                "Đổi bên",
                tint = theme.keyText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
