package com.yjorimhdok.radekey.ime

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.yjorimhdok.radekey.MainActivity
import com.yjorimhdok.radekey.engine.SoundEffects
import com.yjorimhdok.radekey.engine.Suggestions
import com.yjorimhdok.radekey.engine.TypingEngine
import com.yjorimhdok.radekey.model.ClipboardItem
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.OneHandedMode
import com.yjorimhdok.radekey.model.ShiftState
import com.yjorimhdok.radekey.model.TextShortcut
import com.yjorimhdok.radekey.ui.AndroidKeyboard
import kotlin.math.abs

/**
 * Android System InputMethodService wrapping the Compose AndroidKeyboard & TypingEngine.
 * Implements LifecycleOwner, ViewModelStoreOwner, and SavedStateRegistryOwner so ComposeView
 * renders cleanly inside the system IME window without crashing.
 */
class RadeKeyImeService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private var settings by mutableStateOf(KeyboardSettings())
    private var shiftState by mutableStateOf(ShiftState.ONCE)
    private var clipboardItems by mutableStateOf<List<ClipboardItem>>(emptyList())
    private var shortcuts by mutableStateOf<List<TextShortcut>>(emptyList())
    private var textBeforeCursor by mutableStateOf("")
    private var hasSelection by mutableStateOf(false)
    private var lastSpaceMs = 0L
    private var clipboardManager: ClipboardManager? = null

    private val clipChangedListener = ClipboardManager.OnPrimaryClipChangedListener {
        syncSystemClipboard()
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        SoundEffects.warmUp(this)
        reloadFromPrefs()
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboardManager?.addPrimaryClipChangedListener(clipChangedListener)
        syncSystemClipboard()
    }

    override fun onCreateInputView(): View {
        attachViewTreeOwners(window?.window?.decorView)
        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            attachViewTreeOwners(this)
            setContent {
                val (prefix, word) = TypingEngine.getActiveWord(textBeforeCursor)
                val prevWord = prefix.trim().split(Regex("\\s+")).lastOrNull() ?: ""
                val suggestions = Suggestions.getSuggestions(word, prevWord, settings.inputMode)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    AndroidKeyboard(
                        settings = settings,
                        suggestions = suggestions,
                        currentText = textBeforeCursor,
                        clipboardItems = clipboardItems,
                        shiftState = shiftState,
                        hasSelection = hasSelection,
                        onShiftChange = { shiftState = it },
                        onKeyChar = { ch -> commitTypedChar(ch) },
                        onBackspace = { deleteOneGrapheme() },
                        onDeleteWord = { deleteWordBeforeCursor() },
                        onDeletePhrase = { deletePhraseBeforeCursor() },
                        onSpace = { commitSpace() },
                        onEnter = { commitEnter() },
                        onMoveCaret = { delta, _ -> moveCaret(delta) },
                        onMoveLine = { dir -> moveLine(dir) },
                        onMoveEdge = { },
                        onSelectAll = {
                            currentInputConnection?.performContextMenuAction(android.R.id.selectAll)
                        },
                        onCopyText = {
                            currentInputConnection?.performContextMenuAction(android.R.id.copy)
                            syncSystemClipboard()
                        },
                        onCutText = {
                            currentInputConnection?.performContextMenuAction(android.R.id.cut)
                            syncSystemClipboard()
                        },
                        onPasteSystem = {
                            currentInputConnection?.performContextMenuAction(android.R.id.paste)
                        },
                        onSuggestionPick = { pickSuggestion(it) },
                        onCycleInputMode = {
                            SoundEffects.playKeyFeedback(this@RadeKeyImeService, SoundEffects.KeyFeedbackKind.FN, settings.soundPreset, settings.vibrate)
                            val enabled = (listOf(InputMode.EDE) + settings.enabledInputModes.filter { it != InputMode.EDE }).distinct()
                            val curIdx = enabled.indexOf(settings.inputMode).coerceAtLeast(0)
                            val next = settings.copy(inputMode = enabled[(curIdx + 1) % enabled.size])
                            settings = next
                            ImeSystemHelper.saveSettings(ImeSystemHelper.prefs(this@RadeKeyImeService), next)
                        },
                        onLongPressGlobe = {
                            ImeSystemHelper.showInputMethodPicker(this@RadeKeyImeService)
                        },
                        onToggleOneHanded = { side ->
                            val next = settings.copy(
                                oneHanded = side ?: if (settings.oneHanded == OneHandedMode.OFF) OneHandedMode.RIGHT else OneHandedMode.OFF
                            )
                            settings = next
                            ImeSystemHelper.saveSettings(ImeSystemHelper.prefs(this@RadeKeyImeService), next)
                        },
                        onOpenSettings = {
                            val intent = Intent(this@RadeKeyImeService, MainActivity::class.java).apply {
                                putExtra("open_tab", "settings")
                                addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                                )
                            }
                            startActivity(intent)
                        },
                        onPasteClipboard = { snippet ->
                            currentInputConnection?.commitText(snippet, 1)
                            syncTextState()
                        },
                        onTogglePinClipboard = { id ->
                            val next = clipboardItems.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
                            clipboardItems = next
                            ImeSystemHelper.saveClipboard(ImeSystemHelper.prefs(this@RadeKeyImeService), next)
                        },
                        onDeleteClipboard = { id ->
                            val next = clipboardItems.filterNot { it.id == id }
                            clipboardItems = next
                            ImeSystemHelper.saveClipboard(ImeSystemHelper.prefs(this@RadeKeyImeService), next)
                        },
                        onSaveCurrentToClipboard = {
                            val txt = currentInputConnection?.getTextBeforeCursor(500, 0)?.toString()?.trim().orEmpty()
                            if (txt.isNotEmpty()) {
                                val next = listOf(
                                    ClipboardItem("c-${System.currentTimeMillis()}", txt, false, System.currentTimeMillis())
                                ) + clipboardItems.filter { it.text != txt }
                                clipboardItems = next
                                ImeSystemHelper.saveClipboard(ImeSystemHelper.prefs(this@RadeKeyImeService), next)
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        attachViewTreeOwners(window?.window?.decorView)
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
        reloadFromPrefs()
        syncSystemClipboard()
        syncTextState()
        if (settings.autoCapitalize && textBeforeCursor.isEmpty()) {
            shiftState = ShiftState.ONCE
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        attachViewTreeOwners(window?.window?.decorView)
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
        syncSystemClipboard()
    }

    override fun onWindowHidden() {
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }
        super.onWindowHidden()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        hasSelection = newSelStart != newSelEnd
        syncTextState()
    }

    override fun onDestroy() {
        clipboardManager?.removePrimaryClipChangedListener(clipChangedListener)
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
        super.onDestroy()
    }

    private fun attachViewTreeOwners(view: View?) {
        view ?: return
        view.setViewTreeLifecycleOwner(this)
        view.setViewTreeViewModelStoreOwner(this)
        view.setViewTreeSavedStateRegistryOwner(this)
    }

    private fun reloadFromPrefs() {
        val prefs = ImeSystemHelper.prefs(this)
        settings = ImeSystemHelper.loadSettings(prefs)
        clipboardItems = ImeSystemHelper.loadClipboard(prefs)
        shortcuts = ImeSystemHelper.loadShortcuts(prefs)
    }

    private fun syncSystemClipboard() {
        try {
            val clipText = clipboardManager?.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(this)
                ?.toString()
                ?.trim()
                .orEmpty()
            if (clipText.isEmpty()) return
            if (clipboardItems.firstOrNull()?.text == clipText) return
            val newItem = ClipboardItem(
                id = "c-${System.currentTimeMillis()}",
                text = clipText,
                pinned = false,
                createdAt = System.currentTimeMillis()
            )
            val updated = (listOf(newItem) + clipboardItems.filter { it.text != clipText }).take(40)
            clipboardItems = updated
            ImeSystemHelper.saveClipboard(ImeSystemHelper.prefs(this), updated)
        } catch (_: Exception) {
            // Clipboard access may be restricted by OS when backgrounded
        }
    }

    private fun syncTextState() {
        textBeforeCursor = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString() ?: ""
    }

    private fun findShortcutExpansion(rawText: String): Pair<String, String>? {
        val (prefix, word) = TypingEngine.getActiveWord(rawText)
        if (word.isEmpty()) return null
        val lower = word.lowercase()
        val match = shortcuts.firstOrNull { it.enabled && it.trigger.lowercase() == lower } ?: return null
        return prefix to match.expansion
    }

    private fun commitTypedChar(ch: String) {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.CHAR, settings.soundPreset, settings.vibrate)
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        val res = TypingEngine.insertWithInputMode(before, before.length, before.length, ch, settings.inputMode)
        ic.beginBatchEdit()
        if (before.isNotEmpty()) ic.deleteSurroundingText(before.length, 0)
        ic.commitText(res.text, 1)
        ic.endBatchEdit()
        syncTextState()
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
    }

    private fun deleteOneGrapheme() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        if (hasSelection) {
            ic.commitText("", 1)
            syncTextState()
            return
        }
        val before = ic.getTextBeforeCursor(16, 0)?.toString() ?: ""
        if (before.isEmpty()) return
        val last = TypingEngine.splitGraphemes(before).lastOrNull() ?: return
        ic.deleteSurroundingText(last.length, 0)
        syncTextState()
        if (textBeforeCursor.isEmpty() && settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    private fun deleteWordBeforeCursor() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        if (before.isEmpty()) return
        val trimmed = before.replace(Regex("\\s+$"), "")
        val nextBefore = trimmed.replace(Regex("[^\\s]+$"), "")
        ic.deleteSurroundingText(before.length - nextBefore.length, 0)
        syncTextState()
        if (textBeforeCursor.isEmpty() && settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    private fun deletePhraseBeforeCursor() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        if (hasSelection) {
            ic.commitText("", 1)
            syncTextState()
            return
        }
        val before = ic.getTextBeforeCursor(200, 0)?.toString() ?: ""
        if (before.isEmpty()) return
        val start = TypingEngine.getPhraseDeleteStart(before)
        val removeCount = (before.length - start).coerceAtLeast(1)
        ic.deleteSurroundingText(removeCount, 0)
        syncTextState()
        if (textBeforeCursor.isEmpty() && settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    private fun commitSpace() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.SPACE, settings.soundPreset, settings.vibrate)

        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        val shortcutHit = findShortcutExpansion(before)
        if (shortcutHit != null) {
            ic.beginBatchEdit()
            if (before.isNotEmpty()) ic.deleteSurroundingText(before.length, 0)
            ic.commitText("${shortcutHit.first}${shortcutHit.second} ", 1)
            ic.endBatchEdit()
            lastSpaceMs = System.currentTimeMillis()
            syncTextState()
            return
        }

        val now = System.currentTimeMillis()
        if (
            settings.doubleSpacePeriod &&
            now - lastSpaceMs < 320L &&
            before.length >= 2 &&
            before.last() == ' ' &&
            !before[before.length - 2].isWhitespace() &&
            before[before.length - 2] !in ".!?"
        ) {
            ic.beginBatchEdit()
            ic.deleteSurroundingText(1, 0)
            ic.commitText(". ", 1)
            ic.endBatchEdit()
            if (settings.autoCapitalize) shiftState = ShiftState.ONCE
            lastSpaceMs = 0L
            syncTextState()
            return
        }

        lastSpaceMs = now
        ic.commitText(" ", 1)
        syncTextState()
    }

    private fun commitEnter() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.ENTER, settings.soundPreset, settings.vibrate)
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        val shortcutHit = findShortcutExpansion(before)
        ic.beginBatchEdit()
        if (shortcutHit != null) {
            if (before.isNotEmpty()) ic.deleteSurroundingText(before.length, 0)
            ic.commitText("${shortcutHit.first}${shortcutHit.second}", 1)
        }
        val imeAction = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (imeAction != EditorInfo.IME_ACTION_NONE && imeAction != EditorInfo.IME_ACTION_UNSPECIFIED &&
            (currentInputEditorInfo?.inputType ?: 0) and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE == 0
        ) {
            ic.performEditorAction(imeAction)
        } else {
            ic.commitText("\n", 1)
        }
        ic.endBatchEdit()
        if (settings.autoCapitalize) shiftState = ShiftState.ONCE
        syncTextState()
    }

    private fun moveCaret(delta: Int) {
        val ic = currentInputConnection ?: return
        val code = if (delta < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        repeat(abs(delta)) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        }
    }

    private fun moveLine(dir: String) {
        val ic = currentInputConnection ?: return
        val code = if (dir == "up") KeyEvent.KEYCODE_DPAD_UP else KeyEvent.KEYCODE_DPAD_DOWN
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    private fun pickSuggestion(word: String) {
        val ic = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.FN, settings.soundPreset, settings.vibrate)
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        val (_, active) = TypingEngine.getActiveWord(before)
        ic.beginBatchEdit()
        if (active.isNotEmpty()) ic.deleteSurroundingText(active.length, 0)
        ic.commitText("$word ", 1)
        ic.endBatchEdit()
        syncTextState()
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
    }
}
