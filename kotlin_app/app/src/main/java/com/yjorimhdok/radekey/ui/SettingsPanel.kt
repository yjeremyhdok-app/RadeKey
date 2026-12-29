package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.i18n.getAppStrings
import com.yjorimhdok.radekey.model.ACCENT_PRESETS
import com.yjorimhdok.radekey.model.AppLanguage
import com.yjorimhdok.radekey.model.CornerRadiusPreset
import com.yjorimhdok.radekey.model.INPUT_MODE_META
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KEYBOARD_THEMES
import com.yjorimhdok.radekey.model.KeyFontScale
import com.yjorimhdok.radekey.model.KeyGapPreset
import com.yjorimhdok.radekey.model.KeyVisualStyle
import com.yjorimhdok.radekey.model.KeyboardAccentId
import com.yjorimhdok.radekey.model.KeyboardHeightPreset
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.KeyboardThemeId
import com.yjorimhdok.radekey.model.SoundPreset
import com.yjorimhdok.radekey.model.resolveEffectiveAccent
import com.yjorimhdok.radekey.theme.OffsetPoppy
import com.yjorimhdok.radekey.engine.SoundEffects

private data class KeyStyleOption(val id: KeyVisualStyle, val label: String, val radiusDp: Int)
private data class SegOption<T>(val id: T, val label: String)

private val THEME_IDS = listOf(
    KeyboardThemeId.LIGHT,
    KeyboardThemeId.OCEAN,
    KeyboardThemeId.FOREST,
    KeyboardThemeId.CLAY,
    KeyboardThemeId.SAKURA,
    KeyboardThemeId.LAVENDER,
    KeyboardThemeId.SUNSET,
    KeyboardThemeId.DARK,
    KeyboardThemeId.CYBER,
    KeyboardThemeId.AMOLED
)

private val ALL_INPUT_MODES = listOf(
    InputMode.EDE,
    InputMode.VI_TELEX,
    InputMode.VI_VNI,
    InputMode.EN
)

private val APP_LANGUAGES = listOf(
    AppLanguage.VI,
    AppLanguage.EDE
)

private enum class ThemeFilter { ALL, LIGHT, DARK }

/**
 * Premium elevated card container matching .op-card-premium on Web.
 */
@Composable
internal fun PremiumCard(
    modifier: Modifier = Modifier,
    verticalPadding: androidx.compose.ui.unit.Dp = OffsetPoppy.Spacing.cardPadding,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(OffsetPoppy.Radii.card)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color(0x1C14141A),
                spotColor = Color(0x2214141A)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xF8FFFFFF), Color.White)
                )
            )
            .border(1.dp, Color(0xF0FFFFFF), shape)
            .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = verticalPadding),
        content = content
    )
}

@Composable
private fun SectionEyebrow(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.1.sp,
        color = OffsetPoppy.Colors.secondary,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun <T> SegmentedControl(
    options: List<SegOption<T>>,
    value: T,
    onChange: (T) -> Unit
) {
    val trackShape = RoundedCornerShape(15.dp)
    val activeShape = RoundedCornerShape(11.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(Color(0x0E14141A))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { opt ->
            val active = opt.id == value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .then(
                        if (active) {
                            Modifier.shadow(
                                elevation = 4.dp,
                                shape = activeShape,
                                ambientColor = Color(0x1A14141A),
                                spotColor = Color(0x1F14141A)
                            )
                        } else Modifier
                    )
                    .clip(activeShape)
                    .background(if (active) Color.White else Color.Transparent)
                    .clickable { onChange(opt.id) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = opt.label,
                    fontSize = 12.5.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Extracted live keyboard preview card so AppTab.THEMES can float it inside LazyColumn stickyHeader.
 */
@Composable
internal fun ThemePreviewCard(
    settings: KeyboardSettings,
    modifier: Modifier = Modifier
) {
    val s = getAppStrings(settings.appLanguage)
    val activeTheme = KEYBOARD_THEMES[settings.theme] ?: KEYBOARD_THEMES.values.first()
    val shape = RoundedCornerShape(OffsetPoppy.Radii.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = shape,
                ambientColor = Color(0x2814141A),
                spotColor = Color(0x3014141A)
            )
            .clip(shape)
            .background(Color(0xF5FFFFFF))
            .border(1.dp, Color.White, shape)
            .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = OffsetPoppy.Spacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = OffsetPoppy.Colors.ink,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    s.themePreviewTitle,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = OffsetPoppy.Colors.ink
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x0F14141A))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = activeTheme.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OffsetPoppy.Colors.ink
                )
            }
        }
        MiniKeyboardPreview(settings)
    }
}

/**
 * 1:1 port of src/components/SettingsPanel.tsx with premium Studio Giao diện tab.
 */
@Composable
fun SettingsPanel(
    settings: KeyboardSettings,
    section: String,
    systemEnabled: Boolean = false,
    isDefaultKeyboard: Boolean = false,
    includePreview: Boolean = true,
    onChange: (KeyboardSettings) -> Unit,
    onReset: () -> Unit,
    onReplayOnboarding: (() -> Unit)? = null,
    onEnableSystemSettings: (() -> Unit)? = null,
    onSetDefaultKeyboard: (() -> Unit)? = null,
    onGoToTest: (() -> Unit)? = null
) {
    val s = getAppStrings(settings.appLanguage)
    val context = LocalContext.current
    val showSettings = section == "all" || section == "settings"
    val showThemes = section == "all" || section == "themes"
    val isEde = settings.appLanguage == AppLanguage.EDE
    var themeFilter by remember { mutableStateOf(ThemeFilter.ALL) }

    val filteredThemeIds = remember(themeFilter) {
        when (themeFilter) {
            ThemeFilter.ALL -> THEME_IDS
            ThemeFilter.LIGHT -> THEME_IDS.filter { !(KEYBOARD_THEMES[it]?.isDark ?: false) }
            ThemeFilter.DARK -> THEME_IDS.filter { KEYBOARD_THEMES[it]?.isDark ?: false }
        }
    }

    val keyStyleOptions = listOf(
        KeyStyleOption(KeyVisualStyle.HYBRID, s.keyStyleHybrid.replace(Regex("^Style\\s+", RegexOption.IGNORE_CASE), ""), 8),
        KeyStyleOption(KeyVisualStyle.GBOARD, s.keyStyleGboard.replace(Regex("^Style\\s+", RegexOption.IGNORE_CASE), ""), 10),
        KeyStyleOption(KeyVisualStyle.IPHONE, s.keyStyleIphone.replace(Regex("^Style\\s+", RegexOption.IGNORE_CASE), ""), 4)
    )

    val heightOptions = listOf(
        SegOption(KeyboardHeightPreset.COMPACT, if (isEde) "Điêt" else "Gọn"),
        SegOption(KeyboardHeightPreset.NORMAL, if (isEde) "Sơ" else "Chuẩn"),
        SegOption(KeyboardHeightPreset.TALL, if (isEde) "Dlông" else "Cao"),
        SegOption(KeyboardHeightPreset.EXTRA, if (isEde) "Dlông đei" else "Rất cao")
    )

    val radiusOptions = listOf(
        SegOption(CornerRadiusPreset.SHARP, if (isEde) "Kŭt" else "Gọn vuông"),
        SegOption(CornerRadiusPreset.ROUNDED, if (isEde) "Klơ̆" else "Bo vừa"),
        SegOption(CornerRadiusPreset.PILL, if (isEde) "Wlŏ" else "Bo tròn")
    )

    val gapOptions = listOf(
        SegOption(KeyGapPreset.TIGHT, if (isEde) "Kơp" else "Sát"),
        SegOption(KeyGapPreset.NORMAL, if (isEde) "Sơ" else "Chuẩn"),
        SegOption(KeyGapPreset.AIRY, if (isEde) "Čơh" else "Thoáng")
    )

    val fontScaleOptions = listOf(
        SegOption(KeyFontScale.SMALL, if (isEde) "Điêt" else "Nhỏ"),
        SegOption(KeyFontScale.NORMAL, if (isEde) "Sơ" else "Vừa"),
        SegOption(KeyFontScale.LARGE, if (isEde) "Prŏng" else "Lớn")
    )

    val soundOptions = listOf(
        SegOption(SoundPreset.SOFT, if (isEde) "Mơêm" else "Êm ái"),
        SegOption(SoundPreset.MECHANICAL, "Cơ học"),
        SegOption(SoundPreset.OFF, if (isEde) "Phŭi" else "Tắt")
    )

    val activeTheme = KEYBOARD_THEMES[settings.theme] ?: KEYBOARD_THEMES.values.first()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // System setup card
        if (section == "settings" && (onEnableSystemSettings != null || onSetDefaultKeyboard != null || onReplayOnboarding != null)) {
            PremiumCard(verticalPadding = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .clickable { (onEnableSystemSettings ?: onReplayOnboarding)?.invoke() }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (systemEnabled) OffsetPoppy.Colors.cyan else OffsetPoppy.Colors.tickOff)
                        )
                        Column {
                            Text(
                                text = s.setupSystemTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OffsetPoppy.Colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (systemEnabled) s.setupSystemOn else s.setupSystemOff,
                                fontSize = 12.5.sp,
                                color = OffsetPoppy.Colors.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = OffsetPoppy.Colors.secondary
                    )
                }

                HorizontalDivider(color = OffsetPoppy.Colors.canvas)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .clickable { (onSetDefaultKeyboard ?: onReplayOnboarding)?.invoke() }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (isDefaultKeyboard) OffsetPoppy.Colors.magenta else OffsetPoppy.Colors.tickOff)
                        )
                        Column {
                            Text(
                                text = s.setupBaseTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OffsetPoppy.Colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isDefaultKeyboard -> s.setupBaseOn
                                    systemEnabled -> s.setupBaseReady
                                    else -> s.setupBaseNeedFirst
                                },
                                fontSize = 12.5.sp,
                                color = OffsetPoppy.Colors.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = OffsetPoppy.Colors.secondary
                    )
                }
            }
        }

        // Upgraded Themes & Visual Studio view
        if (showThemes) {
            // Live Preview Studio Card (skipped when parent floats it inside stickyHeader)
            if (includePreview) {
                ThemePreviewCard(settings)
            }

            // Theme Gallery Card with Filter
            PremiumCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            s.themeColorTitle,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = "${filteredThemeIds.size} / ${THEME_IDS.size}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OffsetPoppy.Colors.secondary
                        )
                    }

                    SegmentedControl(
                        options = listOf(
                            SegOption(ThemeFilter.ALL, if (isEde) "Abih" else "Tất cả"),
                            SegOption(ThemeFilter.LIGHT, if (isEde) "Hri" else "Sáng"),
                            SegOption(ThemeFilter.DARK, if (isEde) "Mlam" else "Tối")
                        ),
                        value = themeFilter,
                        onChange = { themeFilter = it }
                    )

                    filteredThemeIds.chunked(2).forEach { rowIds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowIds.forEach { id ->
                                val t = KEYBOARD_THEMES[id]!!
                                val active = settings.theme == id
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onChange(settings.copy(theme = id)) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                width = 2.dp,
                                                color = if (active) OffsetPoppy.Colors.ink else Color(0x0F14141A),
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                            .padding(3.dp)
                                            .height(64.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(t.boardBg)
                                            .padding(8.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                repeat(3) {
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(12.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(t.keyBg)
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 18.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(12.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(t.spaceBg)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 20.dp, height = 12.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(t.accentBg)
                                                )
                                            }
                                        }
                                        if (active) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(if (t.isDark) Color.White else OffsetPoppy.Colors.ink),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = if (t.isDark) OffsetPoppy.Colors.ink else Color.White,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = t.name,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (rowIds.size == 1) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Accent Color Discs Card
            PremiumCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEde) "Màu nhấn" else "Màu nhấn phím",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = settings.accentColorId.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = OffsetPoppy.Colors.secondary
                        )
                    }
                    ACCENT_PRESETS.chunked(4).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val active = settings.accentColorId == preset.id
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onChange(settings.copy(accentColorId = preset.id)) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .border(
                                                width = 2.dp,
                                                color = if (active) OffsetPoppy.Colors.ink else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .padding(3.dp)
                                            .clip(CircleShape)
                                            .then(
                                                if (preset.id == KeyboardAccentId.AUTO) {
                                                    Modifier.background(
                                                        Brush.linearGradient(
                                                            listOf(
                                                                OffsetPoppy.Colors.cyan,
                                                                OffsetPoppy.Colors.magenta,
                                                                OffsetPoppy.Colors.yellow
                                                            )
                                                        )
                                                    )
                                                } else {
                                                    Modifier.background(preset.swatch)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (active) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = if (preset.id == KeyboardAccentId.YELLOW) OffsetPoppy.Colors.ink else Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = preset.label,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Key Style Visual Cards
            PremiumCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        s.keyStyleTitle,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = OffsetPoppy.Colors.ink
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        keyStyleOptions.forEach { opt ->
                            val active = settings.keyStyle == opt.id
                            val shape = RoundedCornerShape(18.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (active) Modifier.shadow(8.dp, shape, ambientColor = Color(0x4014141A), spotColor = Color(0x4014141A))
                                        else Modifier
                                    )
                                    .clip(shape)
                                    .background(if (active) OffsetPoppy.Colors.ink else Color(0x0A14141A))
                                    .clickable { onChange(settings.copy(keyStyle = opt.id)) }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("A", "B").forEach { ch ->
                                        Box(
                                            modifier = Modifier
                                                .size(width = 24.dp, height = 28.dp)
                                                .clip(RoundedCornerShape(opt.radiusDp.dp))
                                                .background(if (active) Color(0x29FFFFFF) else Color.White)
                                                .border(
                                                    width = if (opt.id == KeyVisualStyle.IPHONE) 1.dp else 0.5.dp,
                                                    color = if (active) Color(0x40FFFFFF) else Color(0x1A14141A),
                                                    shape = RoundedCornerShape(opt.radiusDp.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ch,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (active) Color.White else OffsetPoppy.Colors.ink
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = opt.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else OffsetPoppy.Colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Proportions, Shape & Sound Studio Card
            PremiumCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        if (isEde) "Kích thước & Âm thanh" else "Hình dáng & Tỷ lệ phím",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = OffsetPoppy.Colors.ink
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionEyebrow(if (isEde) "Dlông bàn phím" else "Chiều cao bàn phím")
                        SegmentedControl(heightOptions, settings.heightPreset) {
                            onChange(settings.copy(heightPreset = it))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionEyebrow(if (isEde) "Bo góc phím" else "Độ bo góc phím")
                        SegmentedControl(radiusOptions, settings.cornerRadiusPreset) {
                            onChange(settings.copy(cornerRadiusPreset = it))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionEyebrow(if (isEde) "Khoảng cách" else "Khoảng cách giữa phím")
                        SegmentedControl(gapOptions, settings.keyGapPreset) {
                            onChange(settings.copy(keyGapPreset = it))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionEyebrow(if (isEde) "Prŏng chữ" else "Cỡ chữ trên phím")
                        SegmentedControl(fontScaleOptions, settings.keyFontScale) {
                            onChange(settings.copy(keyFontScale = it))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = (if (isEde) "Âm thanh phím" else "Âm thanh gõ phím").uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.1.sp,
                                color = OffsetPoppy.Colors.secondary
                            )
                            Icon(
                                imageVector = if (settings.soundPreset == SoundPreset.OFF) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (settings.soundPreset == SoundPreset.OFF) OffsetPoppy.Colors.secondary else OffsetPoppy.Colors.ink,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        SegmentedControl(soundOptions, settings.soundPreset) { nextSound ->
                            onChange(settings.copy(soundPreset = nextSound))
                            if (nextSound != SoundPreset.OFF) {
                                SoundEffects.playKeyFeedback(context, SoundEffects.KeyFeedbackKind.CHAR, nextSound, false)
                            }
                        }
                    }
                }
            }

            // Visual Details & Effects Card
            PremiumCard(verticalPadding = 8.dp) {
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.cyan,
                    label = if (isEde) "Hiện ký tự phụ" else "Gợi ý phụ trên phím",
                    description = if (isEde) "Số & ký tự Êđê ở góc phím" else "Số & ký tự Êđê nhỏ ở góc trên phím",
                    checked = settings.showKeyHints
                ) { onChange(settings.copy(showKeyHints = !settings.showKeyHints)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.magenta,
                    label = if (isEde) "Độ nổi 3D" else "Bóng đổ & độ nổi 3D",
                    description = if (isEde) "Tạo cảm giác phím nổi" else "Hiệu ứng chiều sâu tinh tế cho từng phím",
                    checked = settings.keyElevation
                ) { onChange(settings.copy(keyElevation = !settings.keyElevation)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.yellow,
                    label = s.settingKeyBorders,
                    description = s.settingKeyBordersDesc,
                    checked = settings.showKeyBorders
                ) { onChange(settings.copy(showKeyBorders = !settings.showKeyBorders)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.ink,
                    label = if (isEde) "Nhãn dấu cách" else "Tên ngôn ngữ trên dấu cách",
                    description = if (isEde) "Ẩn để tối giản hơn" else "Tắt để dùng thanh gạch tối giản",
                    checked = settings.showSpaceLabel
                ) { onChange(settings.copy(showSpaceLabel = !settings.showSpaceLabel)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.cyan,
                    label = s.settingKeyPopup,
                    description = s.settingKeyPopupDesc,
                    checked = settings.showKeyPopup
                ) { onChange(settings.copy(showKeyPopup = !settings.showKeyPopup)) }
            }

            // Reset appearance pill button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(10.dp, CircleShape, ambientColor = Color(0x1614141A), spotColor = Color(0x1C14141A))
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xF0FFFFFF), CircleShape)
                    .clickable { onReset() },
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    tint = OffsetPoppy.Colors.ink,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isEde) "Đặt lại giao diện" else "Đặt lại giao diện mặc định",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OffsetPoppy.Colors.ink
                )
            }
        }

        // Full Settings cards
        if (showSettings) {
            // Display language selector
            PremiumCard(verticalPadding = 12.dp) {
                Text(
                    text = s.displayLangTitle,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = OffsetPoppy.Colors.ink,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                APP_LANGUAGES.forEachIndexed { idx, lang ->
                    val active = settings.appLanguage == lang
                    val dotColor = if (lang == AppLanguage.EDE) OffsetPoppy.Colors.cyan else OffsetPoppy.Colors.magenta
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { onChange(settings.copy(appLanguage = lang)) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (active) dotColor else OffsetPoppy.Colors.canvas)
                            )
                            Text(
                                text = if (lang == AppLanguage.EDE) s.displayLangEde else s.displayLangVi,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OffsetPoppy.Colors.ink
                            )
                        }
                        Text(
                            text = if (active) s.displayLangUsing else s.displayLangPick,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary
                        )
                    }
                    if (idx < APP_LANGUAGES.lastIndex) {
                        HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                    }
                }
            }

            // Keyboard / Input mode picker
            PremiumCard(verticalPadding = 12.dp) {
                Text(
                    text = s.chooseKeyboardTitle,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = OffsetPoppy.Colors.ink,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                ALL_INPUT_MODES.forEachIndexed { idx, mode ->
                    val isDefaultMode = mode == InputMode.EDE
                    val checked = isDefaultMode || mode in settings.enabledInputModes
                    val dotColor = when (mode) {
                        InputMode.EDE -> OffsetPoppy.Colors.cyan
                        InputMode.EN -> OffsetPoppy.Colors.yellow
                        else -> OffsetPoppy.Colors.magenta
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clickable(enabled = !isDefaultMode) {
                                val nextModes = if (checked) {
                                    settings.enabledInputModes.filter { it != mode }
                                } else {
                                    (listOf(InputMode.EDE) + settings.enabledInputModes + mode).distinct()
                                }
                                val safeModes = (listOf(InputMode.EDE) + nextModes.filter { it != InputMode.EDE }).distinct()
                                val nextActive = if (settings.inputMode in safeModes) settings.inputMode else InputMode.EDE
                                onChange(settings.copy(enabledInputModes = safeModes, inputMode = nextActive))
                            }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (checked) dotColor else OffsetPoppy.Colors.canvas)
                            )
                            Text(
                                text = INPUT_MODE_META[mode]?.label ?: mode.wireId,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OffsetPoppy.Colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .alpha(if (isDefaultMode) 0.72f else 1f)
                                .clip(CircleShape)
                                .background(if (checked) OffsetPoppy.Colors.ink else Color.Transparent)
                                .border(
                                    2.dp,
                                    if (checked) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.tickOff,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (checked) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = OffsetPoppy.Colors.onInk,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    if (idx < ALL_INPUT_MODES.lastIndex) {
                        HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                    }
                }
            }

            // Toggle list
            PremiumCard(verticalPadding = 8.dp) {
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.cyan,
                    label = s.settingNumberRow,
                    description = s.settingNumberRowDesc,
                    checked = settings.showNumberRow
                ) { onChange(settings.copy(showNumberRow = !settings.showNumberRow)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.yellow,
                    label = s.settingEdeBar,
                    description = s.settingEdeBarDesc,
                    checked = settings.showEdeQuickBar
                ) { onChange(settings.copy(showEdeQuickBar = !settings.showEdeQuickBar)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.magenta,
                    label = s.settingKeyBorders,
                    description = s.settingKeyBordersDesc,
                    checked = settings.showKeyBorders
                ) { onChange(settings.copy(showKeyBorders = !settings.showKeyBorders)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.yellow,
                    label = s.settingKeyPopup,
                    description = s.settingKeyPopupDesc,
                    checked = settings.showKeyPopup
                ) { onChange(settings.copy(showKeyPopup = !settings.showKeyPopup)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.magenta,
                    label = s.settingGlide,
                    description = s.settingGlideDesc,
                    checked = settings.glideTyping
                ) { onChange(settings.copy(glideTyping = !settings.glideTyping)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.cyan,
                    label = s.settingSuggestions,
                    description = s.settingSuggestionsDesc,
                    checked = settings.showSuggestions
                ) { onChange(settings.copy(showSuggestions = !settings.showSuggestions)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.ink,
                    label = s.settingVibrate,
                    description = s.settingVibrateDesc,
                    checked = settings.vibrate
                ) { onChange(settings.copy(vibrate = !settings.vibrate)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.yellow,
                    label = s.settingDoubleSpace,
                    description = s.settingDoubleSpaceDesc,
                    checked = settings.doubleSpacePeriod
                ) { onChange(settings.copy(doubleSpacePeriod = !settings.doubleSpacePeriod)) }
            }

            // Version & developer info card
            PremiumCard(verticalPadding = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.versionLabel, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                    Text("1.0.0", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.secondary)
                }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.developerLabel, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                    Text(
                        text = "Jeremy S.M Hendrawan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = OffsetPoppy.Colors.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    dotColor: Color,
    label: String,
    description: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onToggle() }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (checked) dotColor else OffsetPoppy.Colors.canvas)
            )
            Column {
                Text(label, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                Text(description, fontSize = 12.sp, color = OffsetPoppy.Colors.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        OffsetSwitch(
            checked = checked,
            trackColor = if (checked) OffsetPoppy.Colors.ink else Color(0x1A14141A)
        )
    }
}

@Composable
private fun MiniKeyboardPreview(settings: KeyboardSettings) {
    val t = KEYBOARD_THEMES[settings.theme] ?: KEYBOARD_THEMES.values.first()
    val accent = resolveEffectiveAccent(t, settings.accentColorId)
    val radiusDp = if (settings.keyStyle == KeyVisualStyle.IPHONE && settings.cornerRadiusPreset == CornerRadiusPreset.ROUNDED) {
        5.dp
    } else {
        (settings.cornerRadiusPreset.radiusDp * 0.8f).coerceAtLeast(4f).dp
    }
    val hasBorder = settings.showKeyBorders || settings.keyStyle == KeyVisualStyle.IPHONE
    val gapDp = (settings.keyGapPreset.padHorizontalDp * 2f - 1f).coerceAtLeast(3f).dp
    val keyHeightDp = when (settings.heightPreset) {
        KeyboardHeightPreset.COMPACT -> 24.dp
        KeyboardHeightPreset.NORMAL -> 27.dp
        KeyboardHeightPreset.TALL -> 30.dp
        KeyboardHeightPreset.EXTRA -> 33.dp
    }
    val elevDp = if (settings.keyElevation) 1.5.dp else 0.dp
    val fontSizeSp = (11f * settings.keyFontScale.multiplier).sp
    val rows = listOf(
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
        listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
        listOf("Z", "X", "C", "V", "B", "N", "M")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x1A14141A), spotColor = Color(0x2014141A))
            .clip(RoundedCornerShape(22.dp))
            .background(t.boardBg)
            .border(1.dp, Color(0x1214141A), RoundedCornerShape(22.dp))
    ) {
        // Mini suggestion bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(t.toolbarBg)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Klei", fontSize = 10.5.sp, color = t.suggestionText.copy(alpha = 0.7f))
            Text("RadeKey", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = t.suggestionText)
            Text("Êđê", fontSize = 10.5.sp, color = t.suggestionText.copy(alpha = 0.7f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(gapDp + 1.dp)
        ) {
            rows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = when (rIdx) { 1 -> 12.dp; 2 -> 24.dp; else -> 0.dp }),
                    horizontalArrangement = Arrangement.spacedBy(gapDp)
                ) {
                    row.forEach { ch ->
                        val hint = if (!settings.showKeyHints) null else when {
                            ch == "Q" -> "1"
                            ch == "W" -> "2"
                            ch == "E" -> "3"
                            ch == "B" && settings.inputMode == InputMode.EDE -> "ƀ"
                            ch == "C" && settings.inputMode == InputMode.EDE -> "č"
                            else -> null
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(keyHeightDp)
                                .shadow(elevDp, RoundedCornerShape(radiusDp))
                                .clip(RoundedCornerShape(radiusDp))
                                .background(t.keyBg)
                                .then(
                                    if (hasBorder) Modifier.border(1.dp, t.keyBorder, RoundedCornerShape(radiusDp))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (hint != null) {
                                Text(
                                    text = hint,
                                    fontSize = 7.5.sp,
                                    color = t.keyHintText.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 1.dp, end = 2.5.dp)
                                )
                            }
                            Text(ch, fontSize = fontSizeSp, fontWeight = FontWeight.Medium, color = t.keyText)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(gapDp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 24.dp)
                        .shadow(elevDp, RoundedCornerShape(radiusDp))
                        .clip(RoundedCornerShape(radiusDp))
                        .background(t.fnKeyBg)
                        .then(
                            if (hasBorder) Modifier.border(1.dp, t.keyBorder, RoundedCornerShape(radiusDp))
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("?123", fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = t.fnKeyText)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .shadow(elevDp, RoundedCornerShape(radiusDp))
                        .clip(RoundedCornerShape(radiusDp))
                        .background(t.spaceBg)
                        .then(
                            if (hasBorder) Modifier.border(1.dp, t.keyBorder, RoundedCornerShape(radiusDp))
                            else Modifier
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (settings.showSpaceLabel) {
                        Box(
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(OffsetPoppy.Colors.cyan)
                        )
                        Text(
                            text = INPUT_MODE_META[settings.inputMode]?.spaceLabel ?: "RadeKey",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = t.keyHintText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(t.keyHintText.copy(alpha = 0.35f))
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 24.dp)
                        .shadow(elevDp, RoundedCornerShape(radiusDp))
                        .clip(RoundedCornerShape(radiusDp))
                        .background(accent.bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Gửi", fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = accent.text)
                }
            }
        }
    }
}
