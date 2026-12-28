package com.yjorimhdok.radekey

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.engine.SoundEffects
import com.yjorimhdok.radekey.engine.Suggestions
import com.yjorimhdok.radekey.engine.TypingEngine
import com.yjorimhdok.radekey.model.AppTab
import com.yjorimhdok.radekey.model.ClipboardItem
import com.yjorimhdok.radekey.model.INPUT_MODE_META
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KeyVisualStyle
import com.yjorimhdok.radekey.model.KeyboardHeightPreset
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.KeyboardThemeId
import com.yjorimhdok.radekey.model.OneHandedMode
import com.yjorimhdok.radekey.model.SetupState
import com.yjorimhdok.radekey.model.ShiftState
import com.yjorimhdok.radekey.model.SoundPreset
import com.yjorimhdok.radekey.model.TextShortcut
import com.yjorimhdok.radekey.theme.OffsetPoppy
import com.yjorimhdok.radekey.ui.AndroidKeyboard
import com.yjorimhdok.radekey.ui.CmyTriDots
import com.yjorimhdok.radekey.ui.OnboardingFlow
import com.yjorimhdok.radekey.ui.OnboardingStep
import com.yjorimhdok.radekey.ui.PreviewStage
import com.yjorimhdok.radekey.ui.RadeKeyLogo
import com.yjorimhdok.radekey.ui.SettingsPanel
import com.yjorimhdok.radekey.ui.ShortcutsCard
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private const val PREFS_NAME = "radekey_android_prefs_v1"
private const val KEY_SETTINGS = "settings"
private const val KEY_CLIPBOARD = "clipboard"
private const val KEY_SETUP = "setup"
private const val KEY_SHORTCUTS = "shortcuts"

private val INPUT_CYCLE = listOf(InputMode.EDE, InputMode.VI_TELEX, InputMode.VI_VNI, InputMode.EN)

private val VOICE_SAMPLES = mapOf(
    InputMode.VI_TELEX to "Hôm nay trời Buôn Ma Thuột mát mẻ quá.",
    InputMode.VI_VNI to "Mình đang thử bàn phím RadeKey trên điện thoại.",
    InputMode.EDE to "Klei mơak kơ aê, amĭ ama.",
    InputMode.EN to "Testing RadeKey keyboard right now."
)

private fun defaultClipboard(): List<ClipboardItem> = listOf(
    ClipboardItem("c1", "Xin chào! Đây là bàn phím RadeKey hỗ trợ gõ tiếng Êđê và tiếng Việt Telex.", true, System.currentTimeMillis() - 100000L),
    ClipboardItem("c2", "Klei mơak kơ ih — Chúc bạn một ngày thật vui vẻ.", false, System.currentTimeMillis() - 60000L)
)

private fun defaultShortcuts(): List<TextShortcut> = listOf(
    TextShortcut("s1", "rk", "RadeKey", true),
    TextShortcut("s2", "bmt", "Buôn Ma Thuột", true),
    TextShortcut("s3", "kmk", "Klei mơak kơ ih", true),
    TextShortcut("s4", "xc", "Xin chào bạn", true)
)

/**
 * 1:1 port of updated src/App.tsx
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RadeKeyApp()
        }
    }
}

@Composable
fun RadeKeyApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var setup by remember { mutableStateOf(loadSetup(prefs)) }
    var onboardingActive by remember { mutableStateOf(true) }
    var onboardingStartStep by remember { mutableStateOf(OnboardingStep.SPLASH) }
    var returningSplash by remember { mutableStateOf(setup.completed) }

    var activeTab by remember { mutableStateOf(AppTab.SETTINGS) }
    var settings by remember { mutableStateOf(loadSettings(prefs)) }
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var shiftState by remember { mutableStateOf(ShiftState.ONCE) }
    var keyboardOpen by remember { mutableStateOf(true) }
    var clipboardItems by remember { mutableStateOf(loadClipboard(prefs)) }
    var shortcuts by remember { mutableStateOf(loadShortcuts(prefs)) }
    var toast by remember { mutableStateOf<String?>(null) }
    var lastSpaceMs by remember { mutableLongStateOf(0L) }

    fun saveSettings(next: KeyboardSettings) {
        settings = next
        prefs.edit().putString(KEY_SETTINGS, serializeSettings(next)).apply()
    }

    fun saveSetup(next: SetupState) {
        setup = next
        prefs.edit().putString(KEY_SETUP, JSONObject()
            .put("completed", next.completed)
            .put("systemEnabled", next.systemEnabled)
            .put("isDefaultKeyboard", next.isDefaultKeyboard)
            .toString()
        ).apply()
    }

    fun saveClipboard(next: List<ClipboardItem>) {
        clipboardItems = next
        val arr = JSONArray()
        next.forEach {
            arr.put(JSONObject().put("id", it.id).put("text", it.text).put("pinned", it.pinned).put("createdAt", it.createdAt))
        }
        prefs.edit().putString(KEY_CLIPBOARD, arr.toString()).apply()
    }

    fun saveShortcuts(next: List<TextShortcut>) {
        shortcuts = next
        val arr = JSONArray()
        next.forEach {
            arr.put(JSONObject().put("id", it.id).put("trigger", it.trigger).put("expansion", it.expansion).put("enabled", it.enabled))
        }
        prefs.edit().putString(KEY_SHORTCUTS, arr.toString()).apply()
    }

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(1900)
            toast = null
        }
    }

    LaunchedEffect(returningSplash) {
        if (returningSplash) {
            delay(1000)
            returningSplash = false
            onboardingActive = false
        }
    }

    fun findShortcutExpansion(rawText: String, pos: Int): Pair<String, String>? {
        val safePos = pos.coerceIn(0, rawText.length)
        val (prefix, word) = TypingEngine.getActiveWord(rawText.substring(0, safePos))
        if (word.isEmpty()) return null
        val lower = word.lowercase()
        val match = shortcuts.firstOrNull { it.enabled && it.trigger.lowercase() == lower } ?: return null
        return prefix to match.expansion
    }

    fun applyChar(ch: String) {
        SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.CHAR, settings.soundPreset, settings.vibrate)
        val cur = textFieldValue
        val res = TypingEngine.insertWithInputMode(cur.text, cur.selection.start, cur.selection.end, ch, settings.inputMode)
        textFieldValue = TextFieldValue(res.text, TextRange(res.caret))
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
    }

    fun handleBackspace() {
        SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        val cur = textFieldValue
        val start = minOf(cur.selection.start, cur.selection.end)
        val end = maxOf(cur.selection.start, cur.selection.end)
        if (start != end) {
            val next = cur.text.substring(0, start) + cur.text.substring(end)
            textFieldValue = TextFieldValue(next, TextRange(start))
            return
        }
        if (start == 0) return
        val nextBefore = TypingEngine.splitGraphemes(cur.text.substring(0, start)).dropLast(1).joinToString("")
        val after = cur.text.substring(start)
        textFieldValue = TextFieldValue(nextBefore + after, TextRange(nextBefore.length))
        if (nextBefore.isEmpty() && settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    fun handleDeleteWord() {
        SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        val cur = textFieldValue
        val pos = minOf(cur.selection.start, cur.selection.end)
        if (pos == 0 && cur.selection.start == cur.selection.end) return
        val before = cur.text.substring(0, pos)
        val after = cur.text.substring(maxOf(cur.selection.start, cur.selection.end))
        val trimmed = before.replace(Regex("\\s+$"), "")
        val nextBefore = trimmed.replace(Regex("[^\\s]+$"), "")
        textFieldValue = TextFieldValue(nextBefore + after, TextRange(nextBefore.length))
        if (nextBefore.isEmpty() && settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    fun handleSpace() {
        SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.SPACE, settings.soundPreset, settings.vibrate)
        val cur = textFieldValue
        val pos = cur.selection.start
        val shortcutHit = findShortcutExpansion(cur.text, pos)
        if (shortcutHit != null) {
            val nextBefore = "${shortcutHit.first}${shortcutHit.second} "
            val next = nextBefore + cur.text.substring(pos)
            textFieldValue = TextFieldValue(next, TextRange(nextBefore.length))
            lastSpaceMs = System.currentTimeMillis()
            return
        }
        val now = System.currentTimeMillis()
        if (settings.doubleSpacePeriod && now - lastSpaceMs < 320L && pos >= 2 && cur.text[pos - 1] == ' ' && !cur.text[pos - 2].isWhitespace() && cur.text[pos - 2] !in ".!?") {
            val nextBefore = cur.text.substring(0, pos - 1) + ". "
            val next = nextBefore + cur.text.substring(pos)
            textFieldValue = TextFieldValue(next, TextRange(nextBefore.length))
            if (settings.autoCapitalize) shiftState = ShiftState.ONCE
            lastSpaceMs = 0L
            return
        }
        lastSpaceMs = now
        val nextBefore = cur.text.substring(0, pos) + " "
        val next = nextBefore + cur.text.substring(cur.selection.end)
        textFieldValue = TextFieldValue(next, TextRange(nextBefore.length))
    }

    fun handleEnter() {
        SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.ENTER, settings.soundPreset, settings.vibrate)
        val cur = textFieldValue
        val pos = cur.selection.start
        val hit = findShortcutExpansion(cur.text, pos)
        val workingText = if (hit != null) hit.first + hit.second + cur.text.substring(pos) else cur.text
        val workingCaret = if (hit != null) (hit.first + hit.second).length else pos
        val nextBefore = workingText.substring(0, workingCaret) + "\n"
        val next = nextBefore + workingText.substring(workingCaret)
        textFieldValue = TextFieldValue(next, TextRange(nextBefore.length))
        if (settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    fun handleMoveCaret(delta: Int, extend: Boolean) {
        val cur = textFieldValue
        val len = cur.text.length
        if (extend) {
            val nextEnd = (cur.selection.end + delta).coerceIn(0, len)
            textFieldValue = cur.copy(selection = TextRange(cur.selection.start, nextEnd))
        } else {
            val base = if (delta < 0) minOf(cur.selection.start, cur.selection.end) else maxOf(cur.selection.start, cur.selection.end)
            val nextPos = (base + delta).coerceIn(0, len)
            textFieldValue = cur.copy(selection = TextRange(nextPos))
        }
    }

    fun handleMoveLine(dir: String) {
        val cur = textFieldValue
        val pos = maxOf(cur.selection.start, cur.selection.end)
        val lines = cur.text.split("\n")
        var acc = 0
        var lineIdx = 0
        var col = 0
        for (i in lines.indices) {
            val l = lines[i].length
            if (pos <= acc + l) {
                lineIdx = i
                col = pos - acc
                break
            }
            acc += l + 1
        }
        val targetIdx = if (dir == "up") (lineIdx - 1).coerceAtLeast(0) else (lineIdx + 1).coerceAtMost(lines.lastIndex)
        if (targetIdx == lineIdx) {
            textFieldValue = cur.copy(selection = TextRange(if (dir == "up") 0 else cur.text.length))
            return
        }
        var targetPos = 0
        for (i in 0 until targetIdx) targetPos += lines[i].length + 1
        targetPos += minOf(col, lines[targetIdx].length)
        textFieldValue = cur.copy(selection = TextRange(targetPos))
    }

    fun handlePasteClipboard(snippet: String) {
        SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.FN, settings.soundPreset, settings.vibrate)
        val cur = textFieldValue
        val before = cur.text.substring(0, cur.selection.start)
        val after = cur.text.substring(cur.selection.end)
        val sep = if (before.isNotEmpty() && !before.last().isWhitespace()) " " else ""
        val nextBefore = before + sep + snippet
        textFieldValue = TextFieldValue(nextBefore + after, TextRange(nextBefore.length))
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
    }

    fun handleCopyText() {
        val cur = textFieldValue
        val start = minOf(cur.selection.start, cur.selection.end)
        val end = maxOf(cur.selection.start, cur.selection.end)
        val target = if (start != end) cur.text.substring(start, end) else cur.text
        if (target.isBlank()) return
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("RadeKey", target))
        toast = if (start != end) "Đã sao chép vùng chọn" else "Đã sao chép văn bản"
    }

    fun handleCutText() {
        val cur = textFieldValue
        val start = minOf(cur.selection.start, cur.selection.end)
        val end = maxOf(cur.selection.start, cur.selection.end)
        if (start == end) return
        val snippet = cur.text.substring(start, end)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("RadeKey", snippet))
        saveClipboard(
            listOf(ClipboardItem("c-${System.currentTimeMillis()}", snippet, false, System.currentTimeMillis())) +
                clipboardItems.filter { it.text != snippet }
        )
        textFieldValue = TextFieldValue(cur.text.substring(0, start) + cur.text.substring(end), TextRange(start))
        toast = "Đã cắt vùng chọn"
    }

    fun handlePasteSystem() {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
        if (!clip.isNullOrEmpty()) {
            val cur = textFieldValue
            val start = minOf(cur.selection.start, cur.selection.end)
            val end = maxOf(cur.selection.start, cur.selection.end)
            val nextBefore = cur.text.substring(0, start) + clip
            textFieldValue = TextFieldValue(nextBefore + cur.text.substring(end), TextRange(nextBefore.length))
            toast = "Đã dán văn bản"
            return
        }
        clipboardItems.firstOrNull()?.let {
            handlePasteClipboard(it.text)
            toast = "Đã dán mục gần nhất"
        }
    }

    val suggestions = remember(textFieldValue, settings.inputMode) {
        val before = textFieldValue.text.substring(0, textFieldValue.selection.start.coerceIn(0, textFieldValue.text.length))
        val (prefix, word) = TypingEngine.getActiveWord(before)
        val prevWords = prefix.trim().split(Regex("\\s+"))
        val prevWord = prevWords.lastOrNull() ?: ""
        Suggestions.getSuggestions(word, prevWord, settings.inputMode)
    }

    // Returning user splash screen
    if (returningSplash) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OffsetPoppy.Colors.canvas)
                .clickable {
                    returningSplash = false
                    onboardingActive = false
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RadeKeyLogo(size = 92.dp)
                Text("RadeKey", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = OffsetPoppy.Colors.ink)
                CmyTriDots(dotSize = 12.dp)
            }
        }
        return
    }

    // First-run onboarding
    if (onboardingActive && (!setup.completed || onboardingStartStep != OnboardingStep.SPLASH)) {
        OnboardingFlow(
            initialStep = onboardingStartStep,
            systemEnabled = setup.systemEnabled,
            isDefaultKeyboard = setup.isDefaultKeyboard,
            onEnableSystem = { saveSetup(setup.copy(systemEnabled = it)) },
            onSetDefault = { saveSetup(setup.copy(isDefaultKeyboard = it)) },
            onComplete = {
                saveSetup(setup.copy(completed = true))
                onboardingActive = false
                onboardingStartStep = OnboardingStep.SPLASH
                activeTab = AppTab.SETTINGS
                toast = "Đã sẵn sàng dùng RadeKey"
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OffsetPoppy.Colors.canvas)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar hidden on Test tab; title-only on Giao diện tab
            if (activeTab != AppTab.TEST) {
                val pageTitle = when (activeTab) {
                    AppTab.SETTINGS -> "Cài đặt"
                    AppTab.THEMES -> "Giao diện"
                    AppTab.SHORTCUTS -> "Gõ tắt"
                    AppTab.TEST -> ""
                }
                if (activeTab == AppTab.THEMES) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pageTitle,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffsetPoppy.Colors.ink
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(OffsetPoppy.Colors.glassBg)
                                .border(1.dp, OffsetPoppy.Colors.glassBorder, CircleShape)
                                .clickable {
                                    onboardingStartStep = OnboardingStep.WELCOME
                                    onboardingActive = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            RadeKeyLogo(size = 26.dp)
                        }

                        Text(
                            text = pageTitle,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffsetPoppy.Colors.ink
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(OffsetPoppy.Colors.ink)
                                .clickable { activeTab = AppTab.TEST },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Keyboard, "Mở Test văn bản", tint = OffsetPoppy.Colors.onInk, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Main scrollable content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 112.dp)
            ) {
                when (activeTab) {
                    AppTab.SETTINGS -> {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SettingsPanel(
                                settings = settings,
                                section = "settings",
                                systemEnabled = setup.systemEnabled,
                                isDefaultKeyboard = setup.isDefaultKeyboard,
                                onChange = { saveSettings(it) },
                                onReset = {
                                    saveSettings(KeyboardSettings())
                                    toast = "Đã khôi phục mặc định"
                                },
                                onReplayOnboarding = {
                                    onboardingStartStep = OnboardingStep.WELCOME
                                    onboardingActive = true
                                }
                            )
                        }
                    }

                    AppTab.THEMES -> {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SettingsPanel(
                                settings = settings,
                                section = "themes",
                                onChange = { saveSettings(it) },
                                onReset = {
                                    saveSettings(KeyboardSettings())
                                    toast = "Đã khôi phục mặc định"
                                },
                                onGoToTest = {
                                    activeTab = AppTab.TEST
                                    keyboardOpen = true
                                }
                            )
                        }
                    }

                    AppTab.SHORTCUTS -> {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ShortcutsCard(
                                shortcuts = shortcuts,
                                onAdd = { trigger, expansion ->
                                    saveShortcuts(listOf(TextShortcut("s-${System.currentTimeMillis()}", trigger, expansion, true)) + shortcuts)
                                    toast = "Đã thêm phím tắt \"$trigger\""
                                },
                                onToggle = { id ->
                                    saveShortcuts(shortcuts.map { if (it.id == id) it.copy(enabled = !it.enabled) else it })
                                },
                                onDelete = { id ->
                                    saveShortcuts(shortcuts.filterNot { it.id == id })
                                }
                            )
                        }
                    }

                    AppTab.TEST -> {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().background(OffsetPoppy.Colors.card)) {
                                PreviewStage(
                                    inputMode = settings.inputMode,
                                    textFieldValue = textFieldValue,
                                    keyboardOpen = keyboardOpen,
                                    onValueChange = { textFieldValue = it },
                                    onOpenKeyboard = { keyboardOpen = true },
                                    onLoadSample = { kind ->
                                        val sample = if (kind == "ede") {
                                            "Klei mơak kơ aê, amĭ ama. Bĭ ƀăng čơh đưm."
                                        } else {
                                            "Xin chào! Đây là bàn phím RadeKey hỗ trợ gõ tiếng Việt Telex và tiếng Êđê."
                                        }
                                        saveSettings(settings.copy(inputMode = if (kind == "ede") InputMode.EDE else InputMode.VI_TELEX))
                                        textFieldValue = TextFieldValue(sample, TextRange(sample.length))
                                        keyboardOpen = true
                                    }
                                )

                                if (keyboardOpen) {
                                    AndroidKeyboard(
                                        settings = settings,
                                        suggestions = suggestions,
                                        currentText = textFieldValue.text,
                                        clipboardItems = clipboardItems,
                                        shiftState = shiftState,
                                        hasSelection = textFieldValue.selection.start != textFieldValue.selection.end,
                                        translateApiBaseUrl = "https://ais-dev-scpz3dhmrwdic24su7oysw-422026861677.asia-northeast1.run.app",
                                        onShiftChange = { shiftState = it },
                                        onKeyChar = { applyChar(it) },
                                        onBackspace = { handleBackspace() },
                                        onDeleteWord = { handleDeleteWord() },
                                        onSpace = { handleSpace() },
                                        onEnter = { handleEnter() },
                                        onMoveCaret = { d, ext -> handleMoveCaret(d, ext) },
                                        onMoveLine = { handleMoveLine(it) },
                                        onMoveEdge = { edge ->
                                            val pos = if (edge == "start") 0 else textFieldValue.text.length
                                            textFieldValue = textFieldValue.copy(selection = TextRange(pos))
                                        },
                                        onSelectAll = {
                                            textFieldValue = textFieldValue.copy(selection = TextRange(0, textFieldValue.text.length))
                                        },
                                        onCopyText = { handleCopyText() },
                                        onCutText = { handleCutText() },
                                        onPasteSystem = { handlePasteSystem() },
                                        onSuggestionPick = { word ->
                                            SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.FN, settings.soundPreset, settings.vibrate)
                                            val res = TypingEngine.replaceActiveWord(
                                                textFieldValue.text,
                                                textFieldValue.selection.start,
                                                textFieldValue.selection.start,
                                                word,
                                                true
                                            )
                                            textFieldValue = TextFieldValue(res.text, TextRange(res.caret))
                                            if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
                                        },
                                        onCycleInputMode = {
                                            SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.FN, settings.soundPreset, settings.vibrate)
                                            val next = INPUT_CYCLE[(INPUT_CYCLE.indexOf(settings.inputMode) + 1) % INPUT_CYCLE.size]
                                            saveSettings(settings.copy(inputMode = next))
                                            toast = "Đã chuyển sang ${INPUT_MODE_META[next]?.label}"
                                        },
                                        onToggleOneHanded = { side ->
                                            val next = side ?: if (settings.oneHanded == OneHandedMode.OFF) OneHandedMode.RIGHT else OneHandedMode.OFF
                                            saveSettings(settings.copy(oneHanded = next))
                                        },
                                        onOpenSettings = { activeTab = AppTab.SETTINGS },
                                        onVoiceSimulate = {
                                            handlePasteClipboard(VOICE_SAMPLES[settings.inputMode] ?: "")
                                            toast = "Đã chèn câu mẫu giọng nói"
                                        },
                                        onPasteClipboard = { handlePasteClipboard(it) },
                                        onTogglePinClipboard = { id ->
                                            saveClipboard(clipboardItems.map { if (it.id == id) it.copy(pinned = !it.pinned) else it })
                                        },
                                        onDeleteClipboard = { id ->
                                            saveClipboard(clipboardItems.filterNot { it.id == id })
                                        },
                                        onSaveCurrentToClipboard = {
                                            val trimmed = textFieldValue.text.trim()
                                            if (trimmed.isNotEmpty()) {
                                                saveClipboard(
                                                    listOf(ClipboardItem("c-${System.currentTimeMillis()}", trimmed, false, System.currentTimeMillis())) +
                                                        clipboardItems.filter { it.text != trimmed }
                                                )
                                                toast = "Đã lưu vào bộ nhớ tạm"
                                            }
                                        },
                                        onCollapse = { keyboardOpen = false }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Offset Poppy floating glass capsule tab bar (4 tabs: Cài đặt, Giao diện, Gõ tắt, Test)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .shadow(10.dp, CircleShape, ambientColor = Color(0x1414141A), spotColor = Color(0x1414141A))
                    .clip(CircleShape)
                    .background(OffsetPoppy.Colors.glassBg)
                    .border(1.dp, OffsetPoppy.Colors.glassBorder, CircleShape)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    Triple(AppTab.SETTINGS, "Cài đặt", Icons.Default.Settings),
                    Triple(AppTab.THEMES, "Giao diện", Icons.Default.Palette),
                    Triple(AppTab.SHORTCUTS, "Gõ tắt", Icons.Default.Bolt),
                    Triple(AppTab.TEST, "Test", Icons.Default.Keyboard)
                )
                tabs.forEach { (id, label, icon) ->
                    val active = activeTab == id
                    Column(
                        modifier = Modifier
                            .size(width = OffsetPoppy.Spacing.tabItemWidth, height = OffsetPoppy.Spacing.tabItemHeight)
                            .clip(CircleShape)
                            .background(if (active) OffsetPoppy.Colors.ink else Color.Transparent)
                            .clickable { activeTab = id },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = label,
                            tint = if (active) OffsetPoppy.Colors.onInk else OffsetPoppy.Colors.ink,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) OffsetPoppy.Colors.onInk else OffsetPoppy.Colors.ink,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Subtle toast
        toast?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(OffsetPoppy.Colors.ink)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(msg, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.onInk)
            }
        }
    }
}

private fun serializeSettings(s: KeyboardSettings): String = JSONObject()
    .put("inputMode", s.inputMode.wireId)
    .put("theme", s.theme.wireId)
    .put("keyStyle", s.keyStyle.wireId)
    .put("showNumberRow", s.showNumberRow)
    .put("showKeyBorders", s.showKeyBorders)
    .put("showKeyPopup", s.showKeyPopup)
    .put("soundPreset", s.soundPreset.wireId)
    .put("vibrate", s.vibrate)
    .put("glideTyping", s.glideTyping)
    .put("showSuggestions", s.showSuggestions)
    .put("oneHanded", s.oneHanded.wireId)
    .put("heightPreset", s.heightPreset.wireId)
    .put("autoCapitalize", s.autoCapitalize)
    .put("doubleSpacePeriod", s.doubleSpacePeriod)
    .toString()

private fun loadSettings(prefs: android.content.SharedPreferences): KeyboardSettings {
    val raw = prefs.getString(KEY_SETTINGS, null) ?: return KeyboardSettings()
    return try {
        val o = JSONObject(raw)
        KeyboardSettings(
            inputMode = InputMode.fromWireId(o.optString("inputMode", "ede")),
            theme = KeyboardThemeId.fromWireId(o.optString("theme", "light")),
            keyStyle = KeyVisualStyle.fromWireId(o.optString("keyStyle", "hybrid")),
            showNumberRow = o.optBoolean("showNumberRow", false),
            showKeyBorders = o.optBoolean("showKeyBorders", true),
            showKeyPopup = o.optBoolean("showKeyPopup", true),
            soundPreset = SoundPreset.fromWireId(o.optString("soundPreset", "soft")),
            vibrate = o.optBoolean("vibrate", true),
            glideTyping = o.optBoolean("glideTyping", true),
            showSuggestions = o.optBoolean("showSuggestions", true),
            oneHanded = OneHandedMode.fromWireId(o.optString("oneHanded", "off")),
            heightPreset = KeyboardHeightPreset.fromWireId(o.optString("heightPreset", "normal")),
            autoCapitalize = o.optBoolean("autoCapitalize", true),
            doubleSpacePeriod = o.optBoolean("doubleSpacePeriod", true)
        )
    } catch (_: Exception) {
        KeyboardSettings()
    }
}

private fun loadSetup(prefs: android.content.SharedPreferences): SetupState {
    val raw = prefs.getString(KEY_SETUP, null) ?: return SetupState()
    return try {
        val o = JSONObject(raw)
        SetupState(
            completed = o.optBoolean("completed", false),
            systemEnabled = o.optBoolean("systemEnabled", false),
            isDefaultKeyboard = o.optBoolean("isDefaultKeyboard", false)
        )
    } catch (_: Exception) {
        SetupState()
    }
}

private fun loadClipboard(prefs: android.content.SharedPreferences): List<ClipboardItem> {
    val raw = prefs.getString(KEY_CLIPBOARD, null) ?: return defaultClipboard()
    return try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(ClipboardItem(o.getString("id"), o.getString("text"), o.optBoolean("pinned", false), o.optLong("createdAt", 0L)))
            }
        }
    } catch (_: Exception) {
        defaultClipboard()
    }
}

private fun loadShortcuts(prefs: android.content.SharedPreferences): List<TextShortcut> {
    val raw = prefs.getString(KEY_SHORTCUTS, null) ?: return defaultShortcuts()
    return try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(TextShortcut(o.getString("id"), o.getString("trigger"), o.getString("expansion"), o.optBoolean("enabled", true)))
            }
        }
    } catch (_: Exception) {
        defaultShortcuts()
    }
}
