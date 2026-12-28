package com.yjorimhdok.radekey.ime

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.yjorimhdok.radekey.model.AppLanguage
import com.yjorimhdok.radekey.model.ClipboardItem
import com.yjorimhdok.radekey.model.CornerRadiusPreset
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KeyFontScale
import com.yjorimhdok.radekey.model.KeyGapPreset
import com.yjorimhdok.radekey.model.KeyVisualStyle
import com.yjorimhdok.radekey.model.KeyboardAccentId
import com.yjorimhdok.radekey.model.KeyboardHeightPreset
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.KeyboardThemeId
import com.yjorimhdok.radekey.model.OneHandedMode
import com.yjorimhdok.radekey.model.SetupState
import com.yjorimhdok.radekey.model.SoundPreset
import com.yjorimhdok.radekey.model.TextShortcut
import org.json.JSONArray
import org.json.JSONObject

object ImeSystemHelper {
    const val PREFS_NAME = "radekey_android_prefs_v1"
    const val KEY_SETTINGS = "settings"
    const val KEY_CLIPBOARD = "clipboard"
    const val KEY_SETUP = "setup"
    const val KEY_SHORTCUTS = "shortcuts"
    const val KEY_RECENT_EMOJIS = "recent_emojis"
    private const val KEY_MIGRATION_V2 = "migration_v2_done"
    private const val KEY_MIGRATION_V3 = "migration_v3_done"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isRadeKeyEnabled(context: Context): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return false
        return imm.enabledInputMethodList.any { it.packageName == context.packageName }
    }

    fun isRadeKeyDefault(context: Context): Boolean {
        val defaultIme = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: return false
        return defaultIme.startsWith("${context.packageName}/")
    }

    fun openInputMethodSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    fun showInputMethodPicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return
        imm.showInputMethodPicker()
    }

    private val LEGACY_CLIPBOARD_KEYS = setOf(
        "c1::Xin chào! Đây là bàn phím RadeKey hỗ trợ gõ tiếng Êđê và tiếng Việt Telex.",
        "c2::Klei mơak kơ ih — Chúc bạn một ngày thật vui vẻ."
    )

    private val LEGACY_SHORTCUT_KEYS = setOf(
        "s1::rk::RadeKey",
        "s2::bmt::Buôn Ma Thuột",
        "s3::kmk::Klei mơak kơ ih",
        "s4::xc::Xin chào bạn"
    )

    private fun runLegacyMigrationOnce(prefs: SharedPreferences) {
        if (prefs.getBoolean(KEY_MIGRATION_V2, false)) return
        val editor = prefs.edit()

        prefs.getString(KEY_SETTINGS, null)?.let { raw ->
            try {
                val o = JSONObject(raw)
                o.put("showEdeQuickBar", false)
                editor.putString(KEY_SETTINGS, o.toString())
            } catch (_: Exception) {}
        }

        prefs.getString(KEY_CLIPBOARD, null)?.let { raw ->
            try {
                val arr = JSONArray(raw)
                val next = JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val key = "${o.optString("id")}::${o.optString("text")}"
                    if (key !in LEGACY_CLIPBOARD_KEYS) next.put(o)
                }
                editor.putString(KEY_CLIPBOARD, next.toString())
            } catch (_: Exception) {}
        }

        prefs.getString(KEY_SHORTCUTS, null)?.let { raw ->
            try {
                val arr = JSONArray(raw)
                val next = JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val key = "${o.optString("id")}::${o.optString("trigger")}::${o.optString("expansion")}"
                    if (key !in LEGACY_SHORTCUT_KEYS) next.put(o)
                }
                editor.putString(KEY_SHORTCUTS, next.toString())
            } catch (_: Exception) {}
        }

        editor.putBoolean(KEY_MIGRATION_V2, true).apply()
    }

    private fun runModesMigrationV3Once(prefs: SharedPreferences) {
        if (prefs.getBoolean(KEY_MIGRATION_V3, false)) return
        val editor = prefs.edit()
        prefs.getString(KEY_SETTINGS, null)?.let { raw ->
            try {
                val o = JSONObject(raw)
                val filtered = buildList {
                    add(InputMode.EDE.wireId)
                    val arr = o.optJSONArray("enabledInputModes")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val id = arr.optString(i)
                            if (id == InputMode.VI_TELEX.wireId) add(id)
                        }
                    }
                }.distinct()
                o.put("enabledInputModes", JSONArray(filtered))
                if (o.optString("inputMode", "ede") !in filtered) {
                    o.put("inputMode", InputMode.EDE.wireId)
                }
                editor.putString(KEY_SETTINGS, o.toString())
            } catch (_: Exception) {}
        }
        editor.putBoolean(KEY_MIGRATION_V3, true).apply()
    }

    fun defaultClipboard(): List<ClipboardItem> = emptyList()

    fun defaultShortcuts(): List<TextShortcut> = emptyList()

    fun serializeSettings(s: KeyboardSettings): String = JSONObject()
        .put("appLanguage", s.appLanguage.wireId)
        .put("inputMode", s.inputMode.wireId)
        .put("enabledInputModes", JSONArray(s.enabledInputModes.map { it.wireId }))
        .put("theme", s.theme.wireId)
        .put("keyStyle", s.keyStyle.wireId)
        .put("accentColorId", s.accentColorId.wireId)
        .put("cornerRadiusPreset", s.cornerRadiusPreset.wireId)
        .put("keyFontScale", s.keyFontScale.wireId)
        .put("keyGapPreset", s.keyGapPreset.wireId)
        .put("showKeyHints", s.showKeyHints)
        .put("keyElevation", s.keyElevation)
        .put("showSpaceLabel", s.showSpaceLabel)
        .put("showNumberRow", s.showNumberRow)
        .put("showEdeQuickBar", s.showEdeQuickBar)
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

    fun loadSettings(prefs: SharedPreferences): KeyboardSettings {
        runLegacyMigrationOnce(prefs)
        runModesMigrationV3Once(prefs)
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return KeyboardSettings()
        return try {
            val o = JSONObject(raw)
            val parsedModes = o.optJSONArray("enabledInputModes")?.let { arr ->
                buildList {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i)
                        InputMode.entries.firstOrNull { it.wireId == id }?.let { add(it) }
                    }
                }
            }?.distinct() ?: listOf(InputMode.EDE, InputMode.VI_TELEX)
            val safeModes = (listOf(InputMode.EDE) + parsedModes.filter { it != InputMode.EDE })
            val parsedMode = InputMode.fromWireId(o.optString("inputMode", "ede"))
            KeyboardSettings(
                appLanguage = AppLanguage.fromWireId(o.optString("appLanguage", "vi")),
                inputMode = if (parsedMode in safeModes) parsedMode else InputMode.EDE,
                enabledInputModes = safeModes,
                theme = KeyboardThemeId.fromWireId(o.optString("theme", "light")),
                keyStyle = KeyVisualStyle.fromWireId(o.optString("keyStyle", "hybrid")),
                accentColorId = KeyboardAccentId.fromWireId(o.optString("accentColorId", "auto")),
                cornerRadiusPreset = CornerRadiusPreset.fromWireId(o.optString("cornerRadiusPreset", "rounded")),
                keyFontScale = KeyFontScale.fromWireId(o.optString("keyFontScale", "normal")),
                keyGapPreset = KeyGapPreset.fromWireId(o.optString("keyGapPreset", "normal")),
                showKeyHints = o.optBoolean("showKeyHints", true),
                keyElevation = o.optBoolean("keyElevation", true),
                showSpaceLabel = o.optBoolean("showSpaceLabel", true),
                showNumberRow = o.optBoolean("showNumberRow", false),
                showEdeQuickBar = o.optBoolean("showEdeQuickBar", false),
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

    fun saveSettings(prefs: SharedPreferences, settings: KeyboardSettings) {
        prefs.edit().putString(KEY_SETTINGS, serializeSettings(settings)).apply()
    }

    fun loadSetup(prefs: SharedPreferences, context: Context): SetupState {
        val realEnabled = isRadeKeyEnabled(context)
        val realDefault = isRadeKeyDefault(context)
        val raw = prefs.getString(KEY_SETUP, null)
        val completed = if (raw != null) {
            try {
                JSONObject(raw).optBoolean("completed", false)
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
        return SetupState(
            completed = completed || (realEnabled && realDefault),
            systemEnabled = realEnabled,
            isDefaultKeyboard = realDefault
        )
    }

    fun saveSetup(prefs: SharedPreferences, next: SetupState) {
        prefs.edit().putString(
            KEY_SETUP,
            JSONObject()
                .put("completed", next.completed)
                .put("systemEnabled", next.systemEnabled)
                .put("isDefaultKeyboard", next.isDefaultKeyboard)
                .toString()
        ).apply()
    }

    fun loadClipboard(prefs: SharedPreferences): List<ClipboardItem> {
        runLegacyMigrationOnce(prefs)
        val raw = prefs.getString(KEY_CLIPBOARD, null) ?: return defaultClipboard()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ClipboardItem(
                            o.getString("id"),
                            o.getString("text"),
                            o.optBoolean("pinned", false),
                            o.optLong("createdAt", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            defaultClipboard()
        }
    }

    fun saveClipboard(prefs: SharedPreferences, items: List<ClipboardItem>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("text", it.text)
                    .put("pinned", it.pinned)
                    .put("createdAt", it.createdAt)
            )
        }
        prefs.edit().putString(KEY_CLIPBOARD, arr.toString()).apply()
    }

    fun loadShortcuts(prefs: SharedPreferences): List<TextShortcut> {
        runLegacyMigrationOnce(prefs)
        val raw = prefs.getString(KEY_SHORTCUTS, null) ?: return defaultShortcuts()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        TextShortcut(
                            o.getString("id"),
                            o.getString("trigger"),
                            o.getString("expansion"),
                            o.optBoolean("enabled", true)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            defaultShortcuts()
        }
    }

    fun saveShortcuts(prefs: SharedPreferences, items: List<TextShortcut>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("trigger", it.trigger)
                    .put("expansion", it.expansion)
                    .put("enabled", it.enabled)
            )
        }
        prefs.edit().putString(KEY_SHORTCUTS, arr.toString()).apply()
    }

    fun loadRecentEmojis(prefs: SharedPreferences): List<String> {
        val raw = prefs.getString(KEY_RECENT_EMOJIS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i)
                    if (s.isNotEmpty()) add(s)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveRecentEmojis(prefs: SharedPreferences, items: List<String>) {
        val arr = JSONArray()
        items.take(28).forEach { arr.put(it) }
        prefs.edit().putString(KEY_RECENT_EMOJIS, arr.toString()).apply()
    }
}
