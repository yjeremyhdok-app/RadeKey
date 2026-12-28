package com.yjorimhdok.radekey.model

import androidx.compose.ui.graphics.Color

/**
 * 1:1 port of src/types/keyboard.ts
 */
enum class InputMode(val wireId: String) {
    VI_TELEX("vi-telex"),
    VI_VNI("vi-vni"),
    EDE("ede"),
    EN("en");

    companion object {
        fun fromWireId(id: String): InputMode =
            entries.firstOrNull { it.wireId == id } ?: EDE
    }
}

enum class KeyboardThemeId(val wireId: String) {
    LIGHT("light"),
    DARK("dark"),
    OCEAN("ocean"),
    FOREST("forest"),
    CLAY("clay"),
    SAKURA("sakura"),
    LAVENDER("lavender"),
    SUNSET("sunset"),
    CYBER("cyber"),
    AMOLED("amoled");

    companion object {
        fun fromWireId(id: String): KeyboardThemeId =
            entries.firstOrNull { it.wireId == id } ?: LIGHT
    }
}

enum class KeyboardAccentId(val wireId: String, val label: String) {
    AUTO("auto", "Mặc định"),
    CYAN("cyan", "Cyan"),
    MAGENTA("magenta", "Hồng"),
    YELLOW("yellow", "Vàng"),
    INK("ink", "Mực"),
    EMERALD("emerald", "Ngọc"),
    INDIGO("indigo", "Chàm"),
    CORAL("coral", "Cam");

    companion object {
        fun fromWireId(id: String): KeyboardAccentId =
            entries.firstOrNull { it.wireId == id } ?: AUTO
    }
}

enum class CornerRadiusPreset(val wireId: String, val radiusDp: Int) {
    SHARP("sharp", 5),
    ROUNDED("rounded", 9),
    PILL("pill", 14);

    companion object {
        fun fromWireId(id: String): CornerRadiusPreset =
            entries.firstOrNull { it.wireId == id } ?: ROUNDED
    }
}

enum class KeyFontScale(val wireId: String, val multiplier: Float) {
    SMALL("small", 0.9f),
    NORMAL("normal", 1.0f),
    LARGE("large", 1.12f);

    companion object {
        fun fromWireId(id: String): KeyFontScale =
            entries.firstOrNull { it.wireId == id } ?: NORMAL
    }
}

enum class KeyGapPreset(val wireId: String, val padHorizontalDp: Float) {
    TIGHT("tight", 2f),
    NORMAL("normal", 3f),
    AIRY("airy", 4f);

    companion object {
        fun fromWireId(id: String): KeyGapPreset =
            entries.firstOrNull { it.wireId == id } ?: NORMAL
    }
}

data class EffectiveAccent(
    val bg: Color,
    val activeBg: Color,
    val text: Color,
    val trail: Color
)

data class AccentPresetTokens(
    val id: KeyboardAccentId,
    val label: String,
    val swatch: Color,
    val bg: Color,
    val activeBg: Color,
    val text: Color,
    val trail: Color
)

val ACCENT_PRESETS: List<AccentPresetTokens> = listOf(
    AccentPresetTokens(KeyboardAccentId.AUTO, "Mặc định", Color(0xFFFF2D8A), Color.Transparent, Color.Transparent, Color.Transparent, Color.Transparent),
    AccentPresetTokens(KeyboardAccentId.CYAN, "Cyan", Color(0xFF0098C7), Color(0xFF0098C7), Color(0xFF007DA5), Color.White, Color(0xFF00B4EA)),
    AccentPresetTokens(KeyboardAccentId.MAGENTA, "Hồng", Color(0xFFE6227A), Color(0xFFE6227A), Color(0xFFC41864), Color.White, Color(0xFFFF2D8A)),
    AccentPresetTokens(KeyboardAccentId.YELLOW, "Vàng", Color(0xFFF5C400), Color(0xFFF5C400), Color(0xFFD9AD00), Color(0xFF14141A), Color(0xFFFFD60A)),
    AccentPresetTokens(KeyboardAccentId.INK, "Mực", Color(0xFF14141A), Color(0xFF14141A), Color(0xFF2A2A35), Color.White, Color(0xFF14141A)),
    AccentPresetTokens(KeyboardAccentId.EMERALD, "Ngọc", Color(0xFF10996B), Color(0xFF10996B), Color(0xFF0B7A54), Color.White, Color(0xFF10B981)),
    AccentPresetTokens(KeyboardAccentId.INDIGO, "Chàm", Color(0xFF5B4FE9), Color(0xFF5B4FE9), Color(0xFF473AC8), Color.White, Color(0xFF7C72FF)),
    AccentPresetTokens(KeyboardAccentId.CORAL, "Cam", Color(0xFFEA580C), Color(0xFFEA580C), Color(0xFFC2410C), Color.White, Color(0xFFFB923C))
)

fun resolveEffectiveAccent(theme: KeyboardThemeTokens, accentColorId: KeyboardAccentId): EffectiveAccent {
    if (accentColorId == KeyboardAccentId.AUTO) {
        return EffectiveAccent(theme.accentBg, theme.accentActiveBg, theme.accentText, theme.trailColor)
    }
    val preset = ACCENT_PRESETS.firstOrNull { it.id == accentColorId }
        ?: return EffectiveAccent(theme.accentBg, theme.accentActiveBg, theme.accentText, theme.trailColor)
    if (theme.isDark && preset.id == KeyboardAccentId.INK) {
        return EffectiveAccent(Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF0F172A), Color(0xFFE2E8F0))
    }
    return EffectiveAccent(preset.bg, preset.activeBg, preset.text, preset.trail)
}

enum class SoundPreset(val wireId: String) {
    SOFT("soft"),
    MECHANICAL("mechanical"),
    OFF("off");

    companion object {
        fun fromWireId(id: String): SoundPreset =
            entries.firstOrNull { it.wireId == id } ?: SOFT
    }
}

enum class OneHandedMode(val wireId: String) {
    OFF("off"),
    LEFT("left"),
    RIGHT("right");

    companion object {
        fun fromWireId(id: String): OneHandedMode =
            entries.firstOrNull { it.wireId == id } ?: OFF
    }
}

enum class KeyboardHeightPreset(val wireId: String, val keyHeightDp: Int) {
    COMPACT("compact", 40),
    NORMAL("normal", 46),
    TALL("tall", 52),
    EXTRA("extra", 58);

    companion object {
        fun fromWireId(id: String): KeyboardHeightPreset =
            entries.firstOrNull { it.wireId == id } ?: NORMAL
    }
}

enum class KeyboardLayer {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2
}

enum class ShiftState {
    OFF,
    ONCE,
    CAPS
}

enum class KeyboardPanel {
    KEYS,
    EMOJI,
    CLIPBOARD,
    EDIT
}

enum class KeyVisualStyle(val wireId: String) {
    HYBRID("hybrid"),
    GBOARD("gboard"),
    IPHONE("iphone");

    companion object {
        fun fromWireId(id: String): KeyVisualStyle =
            entries.firstOrNull { it.wireId == id } ?: HYBRID
    }
}

enum class AppLanguage(val wireId: String) {
    VI("vi"),
    EDE("ede");

    companion object {
        fun fromWireId(id: String): AppLanguage =
            entries.firstOrNull { it.wireId == id } ?: VI
    }
}

enum class AppTab {
    SETTINGS,
    THEMES,
    SHORTCUTS,
    TEST
}

data class TextShortcut(
    val id: String,
    val trigger: String,
    val expansion: String,
    val enabled: Boolean
)

data class ClipboardItem(
    val id: String,
    val text: String,
    val pinned: Boolean,
    val createdAt: Long
)

data class SetupState(
    val completed: Boolean = false,
    val systemEnabled: Boolean = false,
    val isDefaultKeyboard: Boolean = false
)

data class KeyboardSettings(
    val appLanguage: AppLanguage = AppLanguage.VI,
    val inputMode: InputMode = InputMode.EDE,
    val enabledInputModes: List<InputMode> = listOf(InputMode.EDE, InputMode.VI_TELEX),
    val theme: KeyboardThemeId = KeyboardThemeId.LIGHT,
    val keyStyle: KeyVisualStyle = KeyVisualStyle.HYBRID,
    val accentColorId: KeyboardAccentId = KeyboardAccentId.AUTO,
    val cornerRadiusPreset: CornerRadiusPreset = CornerRadiusPreset.ROUNDED,
    val keyFontScale: KeyFontScale = KeyFontScale.NORMAL,
    val keyGapPreset: KeyGapPreset = KeyGapPreset.NORMAL,
    val showKeyHints: Boolean = true,
    val keyElevation: Boolean = true,
    val showSpaceLabel: Boolean = true,
    val showNumberRow: Boolean = false,
    val showEdeQuickBar: Boolean = false,
    val showKeyBorders: Boolean = true,
    val showKeyPopup: Boolean = true,
    val soundPreset: SoundPreset = SoundPreset.SOFT,
    val vibrate: Boolean = true,
    val glideTyping: Boolean = true,
    val showSuggestions: Boolean = true,
    val oneHanded: OneHandedMode = OneHandedMode.OFF,
    val heightPreset: KeyboardHeightPreset = KeyboardHeightPreset.NORMAL,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true
)

data class KeyboardThemeTokens(
    val id: KeyboardThemeId,
    val name: String,
    val isDark: Boolean,
    val swatch: Color,
    val boardBg: Color,
    val toolbarBg: Color,
    val keyBg: Color,
    val keyActiveBg: Color,
    val keyText: Color,
    val keyHintText: Color,
    val keyBorder: Color,
    val fnKeyBg: Color,
    val fnKeyActiveBg: Color,
    val fnKeyText: Color,
    val accentBg: Color,
    val accentActiveBg: Color,
    val accentText: Color,
    val spaceBg: Color,
    val popupBg: Color,
    val popupText: Color,
    val suggestionActiveBg: Color,
    val suggestionText: Color,
    val divider: Color,
    val trailColor: Color
)

data class InputModeMeta(
    val shortLabel: String,
    val label: String,
    val spaceLabel: String
)

data class EdeRuleDetail(
    val combo: String,
    val rawInput: String,
    val lower: String,
    val upper: String,
    val codePoints: String,
    val example: String
)

val KEYBOARD_THEMES: Map<KeyboardThemeId, KeyboardThemeTokens> = mapOf(
    KeyboardThemeId.LIGHT to KeyboardThemeTokens(
        id = KeyboardThemeId.LIGHT,
        name = "Giấy Offset",
        isDark = false,
        swatch = Color(0xFFEDEFF3),
        boardBg = Color(0xFFEDEFF3),
        toolbarBg = Color(0xFFE4E7EE),
        keyBg = Color(0xFFFFFFFF),
        keyActiveBg = Color(0xFFDCE0E8),
        keyText = Color(0xFF14141A),
        keyHintText = Color(0xFF636572),
        keyBorder = Color(0xFFD5D8E0),
        fnKeyBg = Color(0xFFDCDFE7),
        fnKeyActiveBg = Color(0xFFCDD1DC),
        fnKeyText = Color(0xFF14141A),
        accentBg = Color(0xFF14141A),
        accentActiveBg = Color(0xFF2A2A35),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFFFFFFF),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF14141A),
        suggestionActiveBg = Color(0xFFDCE0E8),
        suggestionText = Color(0xFF14141A),
        divider = Color(0xFFD5D8E0),
        trailColor = Color(0xFFFF2D8A)
    ),
    KeyboardThemeId.DARK to KeyboardThemeTokens(
        id = KeyboardThemeId.DARK,
        name = "Tối chuẩn",
        isDark = true,
        swatch = Color(0xFF272C35),
        boardBg = Color(0xFF1C1F24),
        toolbarBg = Color(0xFF16191E),
        keyBg = Color(0xFF2B3038),
        keyActiveBg = Color(0xFF3C434E),
        keyText = Color(0xFFF1F5F9),
        keyHintText = Color(0xFF9AA4B2),
        keyBorder = Color(0x12FFFFFF),
        fnKeyBg = Color(0xFF23272E),
        fnKeyActiveBg = Color(0xFF343A44),
        fnKeyText = Color(0xFFD6DDE6),
        accentBg = Color(0xFF8AB4F8),
        accentActiveBg = Color(0xFF669DF6),
        accentText = Color(0xFF0F172A),
        spaceBg = Color(0xFF323842),
        popupBg = Color(0xFF39404B),
        popupText = Color(0xFFF8FAFC),
        suggestionActiveBg = Color(0xFF2E3848),
        suggestionText = Color(0xFFE6EDF3),
        divider = Color(0x14FFFFFF),
        trailColor = Color(0xFF8AB4F8)
    ),
    KeyboardThemeId.OCEAN to KeyboardThemeTokens(
        id = KeyboardThemeId.OCEAN,
        name = "Xanh dương",
        isDark = false,
        swatch = Color(0xFFC8E0F8),
        boardBg = Color(0xFFDFEAFA),
        toolbarBg = Color(0xFFD1E2F6),
        keyBg = Color(0xFFF6FAFF),
        keyActiveBg = Color(0xFFC9DCF5),
        keyText = Color(0xFF0D2642),
        keyHintText = Color(0xFF49688C),
        keyBorder = Color(0x1A0D2642),
        fnKeyBg = Color(0xFFBFD6F2),
        fnKeyActiveBg = Color(0xFFA8C6EB),
        fnKeyText = Color(0xFF113358),
        accentBg = Color(0xFF0B57D0),
        accentActiveBg = Color(0xFF0842A0),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFF6FAFF),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF0D2642),
        suggestionActiveBg = Color(0xFFC4DBF7),
        suggestionText = Color(0xFF0D2642),
        divider = Color(0x170D2642),
        trailColor = Color(0xFF0B57D0)
    ),
    KeyboardThemeId.FOREST to KeyboardThemeTokens(
        id = KeyboardThemeId.FOREST,
        name = "Xanh rừng",
        isDark = false,
        swatch = Color(0xFFCDE3D5),
        boardBg = Color(0xFFE1EDE5),
        toolbarBg = Color(0xFFD3E4D9),
        keyBg = Color(0xFFF7FBF8),
        keyActiveBg = Color(0xFFC8DFD0),
        keyText = Color(0xFF132A1D),
        keyHintText = Color(0xFF466955),
        keyBorder = Color(0x1A132A1D),
        fnKeyBg = Color(0xFFC1D8C9),
        fnKeyActiveBg = Color(0xFFABC8B5),
        fnKeyText = Color(0xFF183726),
        accentBg = Color(0xFF1B6F47),
        accentActiveBg = Color(0xFF145536),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFF7FBF8),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF132A1D),
        suggestionActiveBg = Color(0xFFC3DCCB),
        suggestionText = Color(0xFF132A1D),
        divider = Color(0x17132A1D),
        trailColor = Color(0xFF1B6F47)
    ),
    KeyboardThemeId.CLAY to KeyboardThemeTokens(
        id = KeyboardThemeId.CLAY,
        name = "Đất nung",
        isDark = false,
        swatch = Color(0xFFEAD6CC),
        boardBg = Color(0xFFF1E5DE),
        toolbarBg = Color(0xFFE7D7CE),
        keyBg = Color(0xFFFCF9F7),
        keyActiveBg = Color(0xFFE2CCC0),
        keyText = Color(0xFF331E16),
        keyHintText = Color(0xFF755346),
        keyBorder = Color(0x1A331E16),
        fnKeyBg = Color(0xFFDEC8BC),
        fnKeyActiveBg = Color(0xFFCFB4A5),
        fnKeyText = Color(0xFF45281E),
        accentBg = Color(0xFF9A4326),
        accentActiveBg = Color(0xFF7A331C),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFFCF9F7),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF331E16),
        suggestionActiveBg = Color(0xFFE3CDC1),
        suggestionText = Color(0xFF331E16),
        divider = Color(0x17331E16),
        trailColor = Color(0xFF9A4326)
    ),
    KeyboardThemeId.SAKURA to KeyboardThemeTokens(
        id = KeyboardThemeId.SAKURA,
        name = "Hồng phấn",
        isDark = false,
        swatch = Color(0xFFF6D8E3),
        boardBg = Color(0xFFFAF0F3),
        toolbarBg = Color(0xFFF3E3E9),
        keyBg = Color(0xFFFFFFFF),
        keyActiveBg = Color(0xFFF0D4DE),
        keyText = Color(0xFF3B1A26),
        keyHintText = Color(0xFF8C5A6C),
        keyBorder = Color(0x173B1A26),
        fnKeyBg = Color(0xFFEDD3DC),
        fnKeyActiveBg = Color(0xFFE3C1CD),
        fnKeyText = Color(0xFF4C2231),
        accentBg = Color(0xFFD6336C),
        accentActiveBg = Color(0xFFB82558),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFFFFFFF),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF3B1A26),
        suggestionActiveBg = Color(0xFFEED4DE),
        suggestionText = Color(0xFF3B1A26),
        divider = Color(0x143B1A26),
        trailColor = Color(0xFFD6336C)
    ),
    KeyboardThemeId.LAVENDER to KeyboardThemeTokens(
        id = KeyboardThemeId.LAVENDER,
        name = "Oải hương",
        isDark = false,
        swatch = Color(0xFFDED6F7),
        boardBg = Color(0xFFF1EEFA),
        toolbarBg = Color(0xFFE6E1F6),
        keyBg = Color(0xFFFFFFFF),
        keyActiveBg = Color(0xFFDCD4F5),
        keyText = Color(0xFF241B3E),
        keyHintText = Color(0xFF6D5E94),
        keyBorder = Color(0x17241B3E),
        fnKeyBg = Color(0xFFDFD8F2),
        fnKeyActiveBg = Color(0xFFCEC3EC),
        fnKeyText = Color(0xFF312554),
        accentBg = Color(0xFF6D4AFF),
        accentActiveBg = Color(0xFF5535E0),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFFFFFFF),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF241B3E),
        suggestionActiveBg = Color(0xFFDFD6F6),
        suggestionText = Color(0xFF241B3E),
        divider = Color(0x14241B3E),
        trailColor = Color(0xFF6D4AFF)
    ),
    KeyboardThemeId.SUNSET to KeyboardThemeTokens(
        id = KeyboardThemeId.SUNSET,
        name = "Hoàng hôn",
        isDark = false,
        swatch = Color(0xFFF6D8BF),
        boardBg = Color(0xFFFAF0E6),
        toolbarBg = Color(0xFFF3E3D4),
        keyBg = Color(0xFFFFFDFA),
        keyActiveBg = Color(0xFFF2D9C2),
        keyText = Color(0xFF3B2314),
        keyHintText = Color(0xFF876045),
        keyBorder = Color(0x1A3B2314),
        fnKeyBg = Color(0xFFEDD8C5),
        fnKeyActiveBg = Color(0xFFE2C5AB),
        fnKeyText = Color(0xFF4C2D19),
        accentBg = Color(0xFFE8590C),
        accentActiveBg = Color(0xFFC94A06),
        accentText = Color(0xFFFFFFFF),
        spaceBg = Color(0xFFFFFDFA),
        popupBg = Color(0xFFFFFFFF),
        popupText = Color(0xFF3B2314),
        suggestionActiveBg = Color(0xFFF1D8C2),
        suggestionText = Color(0xFF3B2314),
        divider = Color(0x143B2314),
        trailColor = Color(0xFFE8590C)
    ),
    KeyboardThemeId.CYBER to KeyboardThemeTokens(
        id = KeyboardThemeId.CYBER,
        name = "Midnight",
        isDark = true,
        swatch = Color(0xFF162440),
        boardBg = Color(0xFF0F172A),
        toolbarBg = Color(0xFF0B1120),
        keyBg = Color(0xFF1E293B),
        keyActiveBg = Color(0xFF334155),
        keyText = Color(0xFFF1F5F9),
        keyHintText = Color(0xFF94A3B8),
        keyBorder = Color(0x2994A3B8),
        fnKeyBg = Color(0xFF162033),
        fnKeyActiveBg = Color(0xFF27354D),
        fnKeyText = Color(0xFFCBD5E1),
        accentBg = Color(0xFF22D3EE),
        accentActiveBg = Color(0xFF06B6D4),
        accentText = Color(0xFF082F49),
        spaceBg = Color(0xFF1E293B),
        popupBg = Color(0xFF27354D),
        popupText = Color(0xFFF8FAFC),
        suggestionActiveBg = Color(0xFF1E3A5F),
        suggestionText = Color(0xFFE2E8F0),
        divider = Color(0x1F94A3B8),
        trailColor = Color(0xFF22D3EE)
    ),
    KeyboardThemeId.AMOLED to KeyboardThemeTokens(
        id = KeyboardThemeId.AMOLED,
        name = "AMOLED",
        isDark = true,
        swatch = Color(0xFF000000),
        boardBg = Color(0xFF000000),
        toolbarBg = Color(0xFF08080A),
        keyBg = Color(0xFF17171B),
        keyActiveBg = Color(0xFF27272D),
        keyText = Color(0xFFF4F4F5),
        keyHintText = Color(0xFF8C8C96),
        keyBorder = Color(0x1AFFFFFF),
        fnKeyBg = Color(0xFF0F0F12),
        fnKeyActiveBg = Color(0xFF222227),
        fnKeyText = Color(0xFFD4D4D8),
        accentBg = Color(0xFF60A5FA),
        accentActiveBg = Color(0xFF3B82F6),
        accentText = Color(0xFF09090B),
        spaceBg = Color(0xFF1C1C21),
        popupBg = Color(0xFF27272E),
        popupText = Color(0xFFFFFFFF),
        suggestionActiveBg = Color(0xFF1E293B),
        suggestionText = Color(0xFFF4F4F5),
        divider = Color(0x14FFFFFF),
        trailColor = Color(0xFF60A5FA)
    )
)

val INPUT_MODE_META: Map<InputMode, InputModeMeta> = mapOf(
    InputMode.VI_TELEX to InputModeMeta("Telex", "Tiếng Việt · Telex", "Tiếng Việt (Telex)"),
    InputMode.VI_VNI to InputModeMeta("VNI", "Tiếng Việt · VNI", "Tiếng Việt (VNI)"),
    InputMode.EDE to InputModeMeta("Êđê", "Tiếng Êđê (Rade)", "Klei Êđê"),
    InputMode.EN to InputModeMeta("EN", "English (US)", "English")
)

val EDE_RULES_LIST: List<EdeRuleDetail> = listOf(
    EdeRuleDetail("B + B", "bb", "ƀ", "Ƀ", "U+0180 / U+0243", "ƀăng · Ƀuôn"),
    EdeRuleDetail("C + C", "cc", "č", "Č", "U+010D / U+010C", "čơh · Čĭ"),
    EdeRuleDetail("D + D", "dd", "đ", "Đ", "U+0111 / U+0110", "đưm · Đăm"),
    EdeRuleDetail("E + E", "ee", "ê", "Ê", "U+00EA / U+00CA", "êđê · Êmă"),
    EdeRuleDetail("O + O", "oo", "ô", "Ô", "U+00F4 / U+00D4", "pô · Ôn"),
    EdeRuleDetail("A + A", "aa", "â", "Â", "U+00E2 / U+00C2", "kâo · Âo"),
    EdeRuleDetail("A + X", "ax", "ă", "Ă", "U+0103 / U+0102", "băng · Ă"),
    EdeRuleDetail("I + X", "ix", "i\u0306", "I\u0306", "U+0069 + U+0306", "i\u0306 · bi\u0306"),
    EdeRuleDetail("U + U", "uu", "u\u0306", "U\u0306", "U+0075 + U+0306", "u\u0306 · tu\u0306"),
    EdeRuleDetail("O + X", "ox", "o\u0306", "O\u0306", "U+006F + U+0306", "o\u0306 · ro\u0306ng"),
    EdeRuleDetail("Ô + X", "oox", "ô\u0306", "Ô\u0306", "U+00F4 + U+0306", "ô\u0306 · Ô\u0306"),
    EdeRuleDetail("Â + X", "aax", "â\u0306", "Â\u0306", "U+00E2 + U+0306", "â\u0306 · Â\u0306"),
    EdeRuleDetail("O + W", "ow", "ơ", "Ơ", "U+01A1 / U+01A0", "mơak · Ơi")
)
