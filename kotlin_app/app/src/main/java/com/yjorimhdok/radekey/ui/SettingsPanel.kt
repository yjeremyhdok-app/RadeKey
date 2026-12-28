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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.i18n.getAppStrings
import com.yjorimhdok.radekey.model.AppLanguage
import com.yjorimhdok.radekey.model.INPUT_MODE_META
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KEYBOARD_THEMES
import com.yjorimhdok.radekey.model.KeyVisualStyle
import com.yjorimhdok.radekey.model.KeyboardSettings
import com.yjorimhdok.radekey.model.KeyboardThemeId
import com.yjorimhdok.radekey.theme.OffsetPoppy

private data class KeyStyleOption(val id: KeyVisualStyle, val label: String, val desc: String)

private val THEME_IDS = listOf(
    KeyboardThemeId.LIGHT,
    KeyboardThemeId.DARK,
    KeyboardThemeId.OCEAN,
    KeyboardThemeId.FOREST,
    KeyboardThemeId.CLAY,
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

/**
 * 1:1 port of src/components/SettingsPanel.tsx with Display Language selector (Tiếng Việt / Klei Êđê).
 */
@Composable
fun SettingsPanel(
    settings: KeyboardSettings,
    section: String,
    systemEnabled: Boolean = false,
    isDefaultKeyboard: Boolean = false,
    onChange: (KeyboardSettings) -> Unit,
    onReset: () -> Unit,
    onReplayOnboarding: (() -> Unit)? = null,
    onEnableSystemSettings: (() -> Unit)? = null,
    onSetDefaultKeyboard: (() -> Unit)? = null,
    onGoToTest: (() -> Unit)? = null
) {
    val s = getAppStrings(settings.appLanguage)
    val showSettings = section == "all" || section == "settings"
    val showThemes = section == "all" || section == "themes"

    val keyStyleOptions = listOf(
        KeyStyleOption(KeyVisualStyle.HYBRID, s.keyStyleHybrid, s.keyStyleHybridDesc),
        KeyStyleOption(KeyVisualStyle.GBOARD, s.keyStyleGboard, s.keyStyleGboardDesc),
        KeyStyleOption(KeyVisualStyle.IPHONE, s.keyStyleIphone, s.keyStyleIphoneDesc)
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // System setup card: enable as system keyboard + set as default keyboard
        if (section == "settings" && (onEnableSystemSettings != null || onSetDefaultKeyboard != null || onReplayOnboarding != null)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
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
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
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
                        .heightIn(min = 58.dp)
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
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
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

        // Themes view
        if (showThemes) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(OffsetPoppy.Spacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(s.themePreviewTitle, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                    Text(
                        text = KEYBOARD_THEMES[settings.theme]?.name ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = OffsetPoppy.Colors.secondary
                    )
                }
                MiniKeyboardPreview(settings.theme, settings.keyStyle, settings.showKeyBorders)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(OffsetPoppy.Spacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(s.themeColorTitle, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                THEME_IDS.chunked(3).forEach { rowIds ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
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
                                        .height(58.dp)
                                        .border(
                                            width = 2.5.dp,
                                            color = if (active) OffsetPoppy.Colors.ink else Color.Transparent,
                                            shape = RoundedCornerShape(OffsetPoppy.Radii.thumbRing)
                                        )
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(OffsetPoppy.Radii.thumb))
                                        .background(t.boardBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 24.dp, height = 16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(t.keyBg)
                                    )
                                }
                                Text(
                                    text = t.name.split(" ").first(),
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(OffsetPoppy.Spacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.keyStyleTitle, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                Column {
                    keyStyleOptions.forEachIndexed { idx, opt ->
                        val active = settings.keyStyle == opt.id
                        val dot = when (idx) {
                            0 -> OffsetPoppy.Colors.cyan
                            1 -> OffsetPoppy.Colors.magenta
                            else -> OffsetPoppy.Colors.yellow
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .clickable { onChange(settings.copy(keyStyle = opt.id)) }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (active) dot else OffsetPoppy.Colors.canvas)
                                )
                                Column {
                                    Text(opt.label, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.ink)
                                    Text(opt.desc, fontSize = 12.5.sp, color = OffsetPoppy.Colors.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Text(
                                text = if (active) s.displayLangUsing else s.displayLangPick,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary
                            )
                        }
                        if (idx < keyStyleOptions.lastIndex) {
                            HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                        }
                    }
                }
            }

            if (onGoToTest != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OffsetPoppy.Spacing.ctaHeight)
                        .clip(CircleShape)
                        .background(OffsetPoppy.Colors.ink)
                        .clickable { onGoToTest() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.applyAndTest,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OffsetPoppy.Colors.onInk
                    )
                }
            }
        }

        // Full Settings cards
        if (showSettings) {
            // Display language selector (Tiếng Việt / Klei Êđê)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = 12.dp)
            ) {
                Text(
                    text = s.displayLangTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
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
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = OffsetPoppy.Colors.ink
                            )
                        }
                        Text(
                            text = if (active) s.displayLangUsing else s.displayLangPick,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary
                        )
                    }
                    if (idx < APP_LANGUAGES.lastIndex) {
                        HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                    }
                }
            }

            // Keyboard / Input mode picker with Êđê locked as default
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = 12.dp)
            ) {
                Text(
                    text = s.chooseKeyboardTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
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
                            Column {
                                Text(
                                    text = INPUT_MODE_META[mode]?.label ?: mode.wireId,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = OffsetPoppy.Colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        isDefaultMode -> s.modeDefaultLocked
                                        checked -> s.modeEnabledDesc
                                        else -> s.modeDisabledDesc
                                    },
                                    fontSize = 12.5.sp,
                                    color = OffsetPoppy.Colors.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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

            // Toggle list with 22dp process-ink dots
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = 8.dp)
            ) {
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(horizontal = OffsetPoppy.Spacing.cardPadding, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.versionLabel, fontSize = 15.5.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.ink)
                    Text("1.0.0", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.secondary)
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
                    Text(s.developerLabel, fontSize = 15.5.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.ink)
                    Text(
                        text = "Jeremy S.M Hendrawan",
                        fontSize = 14.5.sp,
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
            .heightIn(min = 54.dp)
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
                Text(label, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.ink)
                Text(description, fontSize = 12.5.sp, color = OffsetPoppy.Colors.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        OffsetSwitch(
            checked = checked,
            trackColor = if (checked) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.canvas
        )
    }
}

@Composable
private fun MiniKeyboardPreview(
    themeId: KeyboardThemeId,
    keyStyle: KeyVisualStyle,
    showBorders: Boolean
) {
    val t = KEYBOARD_THEMES[themeId]!!
    val radius = when (keyStyle) {
        KeyVisualStyle.IPHONE -> 4.dp
        KeyVisualStyle.GBOARD -> 8.dp
        KeyVisualStyle.HYBRID -> 6.dp
    }
    val hasBorder = showBorders || keyStyle == KeyVisualStyle.IPHONE
    val rows = listOf(
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
        listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
        listOf("Z", "X", "C", "V", "B", "N", "M")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OffsetPoppy.Radii.galleryImage))
            .background(t.boardBg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEachIndexed { rIdx, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = when (rIdx) { 1 -> 12.dp; 2 -> 28.dp; else -> 0.dp }),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { ch ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(radius))
                            .background(t.keyBg)
                            .then(
                                if (hasBorder) Modifier.border(1.dp, t.keyBorder, RoundedCornerShape(radius))
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ch, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = t.keyText)
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 24.dp)
                    .clip(CircleShape)
                    .background(t.fnKeyBg),
                contentAlignment = Alignment.Center
            ) {
                Text("?123", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = t.fnKeyText)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .clip(CircleShape)
                    .background(t.spaceBg)
                    .then(
                        if (hasBorder) Modifier.border(1.dp, t.keyBorder, CircleShape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("RadeKey · Êđê", fontSize = 10.sp, color = t.keyHintText)
            }
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 24.dp)
                    .clip(CircleShape)
                    .background(t.accentBg),
                contentAlignment = Alignment.Center
            ) {
                Text("Gửi", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = t.accentText)
            }
        }
    }
}
