package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.yjorimhdok.radekey.engine.TypingEngine
import com.yjorimhdok.radekey.i18n.getAppStrings
import com.yjorimhdok.radekey.ime.ImeSystemHelper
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
import com.yjorimhdok.radekey.model.resolveEffectiveAccent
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
    onShiftChange: (ShiftState) -> Unit,
    onKeyChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
    onDeletePhrase: () -> Unit = onDeleteWord,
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
    onLongPressGlobe: (() -> Unit)? = null,
    onToggleOneHanded: (OneHandedMode?) -> Unit,
    onOpenSettings: () -> Unit,
    onPasteClipboard: (String) -> Unit,
    onTogglePinClipboard: (String) -> Unit,
    onDeleteClipboard: (String) -> Unit,
    onSaveCurrentToClipboard: () -> Unit
) {
    val theme = KEYBOARD_THEMES[settings.theme] ?: KEYBOARD_THEMES.values.first()
    val accent = resolveEffectiveAccent(theme, settings.accentColorId)
    val s = getAppStrings(settings.appLanguage)
    var layer by remember { mutableStateOf(KeyboardLayer.ALPHA) }
    var panel by remember { mutableStateOf(KeyboardPanel.KEYS) }
    var showToolsStrip by remember { mutableStateOf(false) }
    var lastShiftTapMs by remember { mutableLongStateOf(0L) }
    var spaceSliding by remember { mutableStateOf(false) }
    var spaceDragAccum by remember { mutableStateOf(0f) }
    var backspacePressed by remember { mutableStateOf(false) }
    var longPressOptions by remember { mutableStateOf<List<String>?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestOnBackspace by rememberUpdatedState(onBackspace)
    val latestOnDeleteWord by rememberUpdatedState(onDeleteWord)
    val latestOnDeletePhrase by rememberUpdatedState(onDeletePhrase)
    val latestOnCycleInputMode by rememberUpdatedState(onCycleInputMode)
    val latestOnLongPressGlobe by rememberUpdatedState(
        onLongPressGlobe ?: { ImeSystemHelper.showInputMethodPicker(context) }
    )
    val latestOnKeyChar by rememberUpdatedState(onKeyChar)
    val latestOnSpace by rememberUpdatedState(onSpace)
    val latestOnMoveCaret by rememberUpdatedState(onMoveCaret)
    val latestOnEnter by rememberUpdatedState(onEnter)

    val config = LocalConfiguration.current
    val isNarrow = config.screenWidthDp < 360
    val isShortLandscape = config.screenHeightDp < 480
    val effectiveKeyHeightDp = if (isShortLandscape) minOf(settings.heightPreset.keyHeightDp, 36) else settings.heightPreset.keyHeightDp
    val keyHeight = effectiveKeyHeightDp.dp
    val charFontSp = (if (isNarrow) 17f else 19f) * settings.keyFontScale.multiplier
    val keyPadH = (if (isNarrow) (settings.keyGapPreset.padHorizontalDp - 0.7f).coerceAtLeast(1.3f) else settings.keyGapPreset.padHorizontalDp).dp
    val isUpper = shiftState != ShiftState.OFF
    val keyRadius = if (settings.keyStyle == KeyVisualStyle.IPHONE && settings.cornerRadiusPreset == com.yjorimhdok.radekey.model.CornerRadiusPreset.ROUNDED) {
        6.dp
    } else {
        settings.cornerRadiusPreset.radiusDp.dp
    }
    val showBorder = settings.showKeyBorders || settings.keyStyle == KeyVisualStyle.IPHONE
    val keyElevationDp = if (settings.keyElevation) 1.5.dp else 0.dp

    val panelHeightDp: Dp = remember(effectiveKeyHeightDp, settings.inputMode, settings.showNumberRow, settings.showEdeQuickBar) {
        val rows = if (settings.showNumberRow) 5 else 4
        val edeBonus = if (settings.inputMode == InputMode.EDE && settings.showEdeQuickBar) 38 else 0
        (rows * (effectiveKeyHeightDp + 9) + edeBonus + 56).dp
    }

    fun displayChar(ch: String): String =
        if (layer == KeyboardLayer.ALPHA && isUpper && ch.length == 1 && ch[0] in 'a'..'z') {
            ch.uppercase()
        } else ch

    fun getAlternates(baseKey: String): List<String> {
        val sourceMap = if (settings.inputMode == InputMode.EDE) {
            TypingEngine.LONG_PRESS_MAP_EDE
        } else {
            TypingEngine.LONG_PRESS_MAP
        }
        val raw = sourceMap[baseKey.lowercase()] ?: return emptyList()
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
            .background(theme.boardBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Toolbar strip (full-width background, centered 520.dp inner content)
        if (panel == KeyboardPanel.KEYS) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.toolbarBg),
                contentAlignment = Alignment.Center
            ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(44.dp)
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

                if (showToolsStrip || !settings.showSuggestions) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
            }
            }
            HorizontalDivider(color = theme.divider, thickness = 1.dp)
        }

        // Body content or sub-panel (width-capped and centered so keys/panels never stretch on tablets)
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
        when (panel) {
            KeyboardPanel.EMOJI -> EmojiPanel(
                theme = theme,
                heightDp = panelHeightDp,
                onSelect = { onKeyChar(it) },
                onBackspace = onBackspace,
                onBack = { panel = KeyboardPanel.KEYS },
                searchPlaceholder = s.emojiSearchPh,
                recentTitle = s.emojiRecent,
                noResultsText = s.emojiNoResults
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
                            .padding(horizontal = 3.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        // Êđê quick special char strip
                        if (layer == KeyboardLayer.ALPHA && settings.inputMode == InputMode.EDE && settings.showEdeQuickBar) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 3.dp, vertical = 4.dp)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                TypingEngine.EDE_QUICK_CHARS.forEach { ch ->
                                    val shown = if (isUpper) ch.uppercase() else ch
                                    Box(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(theme.keyBg)
                                            .border(1.dp, theme.keyBorder, RoundedCornerShape(7.dp))
                                            .clickable { latestOnKeyChar(shown) }
                                            .padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(shown, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = theme.keyText)
                                    }
                                }
                            }
                        }

                        // Optional number row (zero dead gaps between keys)
                        if (layer == KeyboardLayer.ALPHA && settings.showNumberRow) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NUM_ROW.forEach { num ->
                                    KeyButton(
                                        label = num,
                                        theme = theme,
                                        keyRadius = keyRadius,
                                        showBorder = showBorder,
                                        showPopup = settings.showKeyPopup,
                                        height = (effectiveKeyHeightDp - 8).coerceAtLeast(30).dp,
                                        modifier = Modifier.weight(1f),
                                        onTap = { latestOnKeyChar(num) },
                                        onLongPress = {
                                            val alts = getAlternates(num)
                                            if (alts.isNotEmpty()) longPressOptions = alts
                                        }
                                    )
                                }
                            }
                        }

                        // Row 1 (zero dead gaps — visual gap is padding inside each touch box)
                        val r1 = when (layer) {
                            KeyboardLayer.ALPHA -> ROW_1
                            KeyboardLayer.SYMBOLS_1 -> SYM1_ROW_1
                            KeyboardLayer.SYMBOLS_2 -> SYM2_ROW_1
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            r1.forEach { k ->
                                val edeAlt = if (settings.showKeyHints && settings.inputMode == InputMode.EDE && k in setOf("b", "c", "d", "n")) {
                                    when (k) { "b" -> "ƀ"; "c" -> "č"; "d" -> "đ"; else -> "ñ" }
                                } else null
                                KeyButton(
                                    label = displayChar(k),
                                    hint = if (!settings.showKeyHints) null else if (layer == KeyboardLayer.ALPHA && !settings.showNumberRow) ROW_HINTS[k] else edeAlt,
                                    hasAlternatesDot = settings.showKeyHints && layer != KeyboardLayer.ALPHA && getAlternates(k).isNotEmpty(),
                                    theme = theme,
                                    keyRadius = keyRadius,
                                    keyPadH = keyPadH,
                                    elevationDp = keyElevationDp,
                                    showBorder = showBorder,
                                    showPopup = settings.showKeyPopup,
                                    fontSizeSp = charFontSp,
                                    height = keyHeight,
                                    modifier = Modifier.weight(1f),
                                    onTap = { latestOnKeyChar(displayChar(k)) },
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
                                .padding(horizontal = if (layer == KeyboardLayer.ALPHA) 10.dp else 0.dp)
                        ) {
                            r2.forEach { k ->
                                val edeAlt = if (settings.showKeyHints && settings.inputMode == InputMode.EDE && k in setOf("b", "c", "d", "n")) {
                                    when (k) { "b" -> "ƀ"; "c" -> "č"; "d" -> "đ"; else -> "ñ" }
                                } else null
                                KeyButton(
                                    label = displayChar(k),
                                    hint = edeAlt,
                                    hasAlternatesDot = settings.showKeyHints && layer != KeyboardLayer.ALPHA && getAlternates(k).isNotEmpty(),
                                    theme = theme,
                                    keyRadius = keyRadius,
                                    keyPadH = keyPadH,
                                    elevationDp = keyElevationDp,
                                    showBorder = showBorder,
                                    showPopup = settings.showKeyPopup,
                                    fontSizeSp = charFontSp,
                                    height = keyHeight,
                                    modifier = Modifier.weight(1f),
                                    onTap = { latestOnKeyChar(displayChar(k)) },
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
                        Row(modifier = Modifier.fillMaxWidth()) {
                            if (layer == KeyboardLayer.ALPHA) {
                                val shiftBg = when (shiftState) {
                                    ShiftState.CAPS -> accent.bg
                                    ShiftState.ONCE -> theme.suggestionActiveBg
                                    ShiftState.OFF -> theme.fnKeyBg
                                }
                                val shiftFg = if (shiftState == ShiftState.CAPS) accent.text else theme.fnKeyText
                                Box(
                                    modifier = Modifier
                                        .weight(1.18f)
                                        .height(keyHeight + 9.dp)
                                        .padding(horizontal = keyPadH, vertical = 4.5.dp)
                                        .shadow(keyElevationDp, RoundedCornerShape(keyRadius))
                                        .clip(RoundedCornerShape(keyRadius))
                                        .background(shiftBg)
                                        .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                        .clickable { handleShiftTap() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.ArrowUpward, "Phím hoa / Caps Lock", tint = shiftFg, modifier = Modifier.size(18.dp))
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1.18f)
                                        .height(keyHeight + 9.dp)
                                        .padding(horizontal = keyPadH, vertical = 4.5.dp)
                                        .shadow(keyElevationDp, RoundedCornerShape(keyRadius))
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
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = theme.fnKeyText
                                    )
                                }
                            }

                            r3.forEach { k ->
                                val edeAlt = if (settings.showKeyHints && settings.inputMode == InputMode.EDE && k in setOf("b", "c", "d", "n")) {
                                    when (k) { "b" -> "ƀ"; "c" -> "č"; "d" -> "đ"; else -> "ñ" }
                                } else null
                                KeyButton(
                                    label = displayChar(k),
                                    hint = edeAlt,
                                    hasAlternatesDot = settings.showKeyHints && layer != KeyboardLayer.ALPHA && getAlternates(k).isNotEmpty(),
                                    theme = theme,
                                    keyRadius = keyRadius,
                                    keyPadH = keyPadH,
                                    elevationDp = keyElevationDp,
                                    showBorder = showBorder,
                                    showPopup = settings.showKeyPopup,
                                    fontSizeSp = charFontSp,
                                    height = keyHeight,
                                    modifier = Modifier.weight(1f),
                                    onTap = { latestOnKeyChar(displayChar(k)) },
                                    onLongPress = {
                                        val alts = getAlternates(k)
                                        if (alts.isNotEmpty()) longPressOptions = alts
                                    }
                                )
                            }

                            // Backspace: fires immediately on down, hold deletes phrase chunks, swipe left deletes word
                            Box(
                                modifier = Modifier
                                    .weight(1.18f)
                                    .height(keyHeight + 9.dp)
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            backspacePressed = true
                                            val startX = down.position.x
                                            var deletedWord = false
                                            latestOnBackspace()
                                            val repeatJob: Job = scope.launch {
                                                delay(340L)
                                                while (!deletedWord) {
                                                    latestOnDeletePhrase()
                                                    delay(260L)
                                                }
                                            }
                                            try {
                                                while (true) {
                                                    val ev = awaitPointerEvent()
                                                    val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                                                    if (!deletedWord && change.position.x - startX < -30f) {
                                                        deletedWord = true
                                                        repeatJob.cancel()
                                                        latestOnDeleteWord()
                                                    }
                                                    if (change.changedToUp() || !change.pressed) break
                                                }
                                            } finally {
                                                repeatJob.cancel()
                                                backspacePressed = false
                                            }
                                        }
                                    }
                                    .padding(horizontal = 3.dp, vertical = 4.5.dp)
                                    .scale(if (backspacePressed) 0.94f else 1f)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(if (backspacePressed) theme.fnKeyActiveBg else theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, "Xóa ký tự", tint = theme.fnKeyText, modifier = Modifier.size(17.dp))
                            }
                        }

                        // Row 4 (Android bottom row — compact non-letter keys, squared spacebar, zero dead gaps)
                        val row4Height = (effectiveKeyHeightDp - 2).coerceAtLeast(34).dp
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .weight(1.08f)
                                    .height(row4Height + 9.dp)
                                    .padding(horizontal = 3.dp, vertical = 4.5.dp)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                    .clickable { layer = if (layer == KeyboardLayer.ALPHA) KeyboardLayer.SYMBOLS_1 else KeyboardLayer.ALPHA },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (layer == KeyboardLayer.ALPHA) "?123" else "ABC",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.fnKeyText
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.82f)
                                    .height(row4Height + 9.dp)
                                    .padding(horizontal = 3.dp, vertical = 4.5.dp)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(if (panel == KeyboardPanel.EMOJI) theme.suggestionActiveBg else theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
                                    .clickable { panel = if (panel == KeyboardPanel.EMOJI) KeyboardPanel.KEYS else KeyboardPanel.EMOJI },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EmojiEmotions, "Emoji", tint = theme.fnKeyText, modifier = Modifier.size(16.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.82f)
                                    .height(row4Height + 9.dp)
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            var longPressed = false
                                            val lpJob = scope.launch {
                                                delay(320L)
                                                longPressed = true
                                                latestOnLongPressGlobe()
                                            }
                                            try {
                                                while (true) {
                                                    val ev = awaitPointerEvent()
                                                    val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                                                    if (change.changedToUp() || !change.pressed) break
                                                }
                                            } finally {
                                                lpJob.cancel()
                                            }
                                            if (!longPressed) {
                                                latestOnCycleInputMode()
                                            }
                                        }
                                    }
                                    .padding(horizontal = 3.dp, vertical = 4.5.dp)
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(theme.fnKeyBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Language, "Chuyển ngôn ngữ (giữ để đổi bàn phím)", tint = theme.fnKeyText, modifier = Modifier.size(16.dp))
                            }

                            // Spacebar: instant tap & forgiving horizontal cursor slide (rounded-square)
                            val modeDotColor = when (settings.inputMode) {
                                InputMode.EDE -> OffsetPoppy.Colors.cyan
                                InputMode.EN -> OffsetPoppy.Colors.yellow
                                else -> OffsetPoppy.Colors.magenta
                            }
                            Row(
                                modifier = Modifier
                                    .weight(4.4f)
                                    .height(row4Height + 9.dp)
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            var lastX = down.position.x
                                            var moved = false
                                            var accum = 0f
                                            while (true) {
                                                val ev = awaitPointerEvent()
                                                val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                                                val dx = change.position.x - lastX
                                                lastX = change.position.x
                                                accum += dx
                                                if (!moved && abs(accum) > 22f) {
                                                    moved = true
                                                    spaceSliding = true
                                                }
                                                if (moved && abs(accum) >= 24f) {
                                                    val steps = (accum / 24f).toInt()
                                                    accum -= steps * 24f
                                                    latestOnMoveCaret(steps, false)
                                                }
                                                if (change.changedToUp() || !change.pressed) break
                                            }
                                            if (!moved) latestOnSpace()
                                            spaceSliding = false
                                        }
                                    }
                                    .padding(horizontal = keyPadH, vertical = 4.5.dp)
                                    .shadow(keyElevationDp, RoundedCornerShape(keyRadius))
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(if (spaceSliding) theme.suggestionActiveBg else theme.spaceBg)
                                    .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (spaceSliding) {
                                    Text(
                                        text = "◀ Di chuyển con trỏ ▶",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = theme.keyText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else if (settings.showSpaceLabel) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(modeDotColor)
                                    )
                                    Text(
                                        text = INPUT_MODE_META[settings.inputMode]?.spaceLabel ?: "",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = theme.keyHintText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .width(34.dp)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(theme.keyHintText.copy(alpha = 0.35f))
                                    )
                                }
                            }

                            val commaKey = if (layer == KeyboardLayer.ALPHA) "," else "<"
                            KeyButton(
                                label = commaKey,
                                hasAlternatesDot = settings.showKeyHints,
                                theme = theme,
                                keyRadius = keyRadius,
                                keyPadH = keyPadH,
                                elevationDp = keyElevationDp,
                                showBorder = showBorder,
                                showPopup = false,
                                isFnStyle = true,
                                fontSizeSp = 15f,
                                height = row4Height,
                                modifier = Modifier.weight(0.72f),
                                onTap = { latestOnKeyChar(commaKey) },
                                onLongPress = {
                                    val alts = getAlternates(commaKey)
                                    if (alts.isNotEmpty()) longPressOptions = alts
                                }
                            )

                            KeyButton(
                                label = ".",
                                hasAlternatesDot = settings.showKeyHints,
                                theme = theme,
                                keyRadius = keyRadius,
                                keyPadH = keyPadH,
                                elevationDp = keyElevationDp,
                                showBorder = showBorder,
                                showPopup = false,
                                isFnStyle = true,
                                fontSizeSp = 15f,
                                height = row4Height,
                                modifier = Modifier.weight(0.78f),
                                onTap = { latestOnKeyChar(".") },
                                onLongPress = {
                                    val alts = getAlternates(".")
                                    if (alts.isNotEmpty()) longPressOptions = alts
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(row4Height + 9.dp)
                                    .padding(horizontal = keyPadH, vertical = 4.5.dp)
                                    .shadow(keyElevationDp, RoundedCornerShape(keyRadius))
                                    .clip(RoundedCornerShape(keyRadius))
                                    .background(accent.bg)
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            waitForUpOrCancellation()
                                            latestOnEnter()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardReturn, "Xuống dòng", tint = accent.text, modifier = Modifier.size(17.dp))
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
        }
    }

    // Expandable alternate character / punctuation dialog (wraps up to 6 symbols per row)
    longPressOptions?.let { options ->
        val rows = options.chunked(6)
        Popup(alignment = Alignment.Center, onDismissRequest = { longPressOptions = null }) {
            Column(
                modifier = Modifier
                    .shadow(12.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.popupBg)
                    .border(1.dp, theme.keyBorder, RoundedCornerShape(16.dp))
                    .padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                rows.forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        rowItems.forEach { opt ->
                            Box(
                                modifier = Modifier
                                    .size(width = 38.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onKeyChar(opt)
                                        longPressOptions = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(opt, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = theme.popupText)
                            }
                        }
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
    showPopup: Boolean,
    height: Dp,
    modifier: Modifier,
    keyPadH: Dp = 3.dp,
    elevationDp: Dp = 1.5.dp,
    hint: String? = null,
    hasAlternatesDot: Boolean = false,
    isFnStyle: Boolean = false,
    fontSizeSp: Float = 19f,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val latestOnTap by rememberUpdatedState(onTap)
    val latestOnLongPress by rememberUpdatedState(onLongPress)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val popupOffsetY = with(density) { (-52).dp.roundToPx() }

    Box(
        modifier = modifier
            .height(height + 9.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    var longPressed = false
                    val lpJob = scope.launch {
                        delay(270L)
                        longPressed = true
                        latestOnLongPress()
                    }
                    try {
                        while (true) {
                            val ev = awaitPointerEvent()
                            val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.changedToUp() || !change.pressed) break
                        }
                    } finally {
                        lpJob.cancel()
                        pressed = false
                    }
                    if (!longPressed) {
                        latestOnTap()
                    }
                }
            }
            .padding(horizontal = keyPadH, vertical = 4.5.dp)
            .scale(if (pressed) 0.94f else 1f)
            .shadow(if (pressed) 0.dp else elevationDp, RoundedCornerShape(keyRadius))
            .clip(RoundedCornerShape(keyRadius))
            .background(
                when {
                    isFnStyle && pressed -> theme.fnKeyActiveBg
                    isFnStyle -> theme.fnKeyBg
                    pressed -> theme.keyActiveBg
                    else -> theme.keyBg
                }
            )
            .then(if (showBorder) Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(keyRadius)) else Modifier)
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
        } else if (hasAlternatesDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(3.5.dp)
                    .clip(CircleShape)
                    .background(theme.keyHintText.copy(alpha = 0.55f))
            )
        }
        Text(
            text = label,
            fontSize = fontSizeSp.sp,
            fontWeight = if (isFnStyle) FontWeight.Medium else FontWeight.Normal,
            color = if (isFnStyle) theme.fnKeyText else theme.keyText,
            modifier = Modifier.align(Alignment.Center)
        )

        if (pressed && showPopup && !isFnStyle) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, popupOffsetY)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 48.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.popupBg)
                        .border(1.dp, theme.keyBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Medium,
                        color = theme.popupText
                    )
                }
            }
        }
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
