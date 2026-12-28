package com.yjorimhdok.radekey.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import com.yjorimhdok.radekey.engine.SoundEffects
import com.yjorimhdok.radekey.engine.Suggestions
import com.yjorimhdok.radekey.engine.TypingEngine
import com.yjorimhdok.radekey.model.ClipboardItem
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.OneHandedMode
import com.yjorimhdok.radekey.model.ShiftState
import com.yjorimhdok.radekey.ui.AndroidKeyboard

/**
 * Android System InputMethodService wrapping the exact Compose AndroidKeyboard & TypingEngine.
 */
class RadeKeyImeService : InputMethodService() {

    private var settings by mutableStateOf(KeyboardSettings())
    private var shiftState by mutableStateOf(ShiftState.ONCE)
    private var clipboardItems by mutableStateOf<List<ClipboardItem>>(emptyList())

    override fun onCreateInputView(): View {
        return ComposeView(this).apply {
            setContent {
                val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString() ?: ""
                val (prefix, word) = TypingEngine.getActiveWord(before)
                val prevWord = prefix.trim().split(Regex("\\s+")).lastOrNull() ?: ""
                val suggestions = Suggestions.getSuggestions(word, prevWord, settings.inputMode)

                AndroidKeyboard(
                    settings = settings,
                    suggestions = suggestions,
                    currentText = before,
                    clipboardItems = clipboardItems,
                    shiftState = shiftState,
                    hasSelection = false,
                    translateApiBaseUrl = "https://ais-dev-scpz3dhmrwdic24su7oysw-422026861677.asia-northeast1.run.app",
                    onShiftChange = { shiftState = it },
                    onKeyChar = { ch -> commitTypedChar(ch) },
                    onBackspace = { deleteOneGrapheme() },
                    onDeleteWord = { deleteWordBeforeCursor() },
                    onSpace = { commitSpace() },
                    onEnter = { commitEnter() },
                    onMoveCaret = { delta, _ -> moveCaret(delta) },
                    onMoveLine = { },
                    onMoveEdge = { },
                    onSelectAll = {
                        currentInputConnection?.performContextMenuAction(android.R.id.selectAll)
                    },
                    onCopyText = {
                        currentInputConnection?.performContextMenuAction(android.R.id.copy)
                    },
                    onCutText = {
                        currentInputConnection?.performContextMenuAction(android.R.id.cut)
                    },
                    onPasteSystem = {
                        currentInputConnection?.performContextMenuAction(android.R.id.paste)
                    },
                    onSuggestionPick = { pickSuggestion(it) },
                    onCycleInputMode = {
                        val all = listOf(InputMode.EDE, InputMode.VI_TELEX, InputMode.VI_VNI, InputMode.EN)
                        settings = settings.copy(inputMode = all[(all.indexOf(settings.inputMode) + 1) % all.size])
                    },
                    onToggleOneHanded = { side ->
                        settings = settings.copy(
                            oneHanded = side ?: if (settings.oneHanded == OneHandedMode.OFF) OneHandedMode.RIGHT else OneHandedMode.OFF
                        )
                    },
                    onOpenSettings = {
                        val intent = packageManager.getLaunchIntentForPackage(packageName)
                        intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        intent?.let { startActivity(it) }
                    },
                    onVoiceSimulate = { },
                    onPasteClipboard = { snippet ->
                        currentInputConnection?.commitText(snippet, 1)
                    },
                    onTogglePinClipboard = { id ->
                        clipboardItems = clipboardItems.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
                    },
                    onDeleteClipboard = { id ->
                        clipboardItems = clipboardItems.filterNot { it.id == id }
                    },
                    onSaveCurrentToClipboard = {
                        val txt = currentInputConnection?.getTextBeforeCursor(500, 0)?.toString()?.trim().orEmpty()
                        if (txt.isNotEmpty()) {
                            clipboardItems = listOf(ClipboardItem("c-${System.currentTimeMillis()}", txt, false, System.currentTimeMillis())) + clipboardItems
                        }
                    },
                    onCollapse = { requestHideSelf(0) }
                )
            }
        }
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
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
    }

    private fun deleteOneGrapheme() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        val before = ic.getTextBeforeCursor(16, 0)?.toString() ?: ""
        if (before.isEmpty()) return
        val last = TypingEngine.splitGraphemes(before).lastOrNull() ?: return
        ic.deleteSurroundingText(last.length, 0)
    }

    private fun deleteWordBeforeCursor() {
        val ic: InputConnection = currentInputConnection ?: return
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.BACKSPACE, settings.soundPreset, settings.vibrate)
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        if (before.isEmpty()) return
        val trimmed = before.replace(Regex("\\s+$"), "")
        val nextBefore = trimmed.replace(Regex("[^\\s]+$"), "")
        ic.deleteSurroundingText(before.length - nextBefore.length, 0)
    }

    private fun commitSpace() {
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.SPACE, settings.soundPreset, settings.vibrate)
        currentInputConnection?.commitText(" ", 1)
    }

    private fun commitEnter() {
        SoundEffects.playKeyFeedback(this, SoundEffects.KeyFeedbackKind.ENTER, settings.soundPreset, settings.vibrate)
        currentInputConnection?.commitText("\n", 1)
        if (settings.autoCapitalize) shiftState = ShiftState.ONCE
    }

    private fun moveCaret(delta: Int) {
        val ic = currentInputConnection ?: return
        val code = if (delta < 0) android.view.KeyEvent.KEYCODE_DPAD_LEFT else android.view.KeyEvent.KEYCODE_DPAD_RIGHT
        repeat(kotlin.math.abs(delta)) {
            ic.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, code))
            ic.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, code))
        }
    }

    private fun pickSuggestion(word: String) {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: ""
        val (_, active) = TypingEngine.getActiveWord(before)
        ic.beginBatchEdit()
        if (active.isNotEmpty()) ic.deleteSurroundingText(active.length, 0)
        ic.commitText("$word ", 1)
        ic.endBatchEdit()
        if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
    }
}
