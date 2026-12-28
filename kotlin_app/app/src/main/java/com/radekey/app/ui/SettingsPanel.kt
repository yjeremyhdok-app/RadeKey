package com.radekey.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.radekey.app.model.INPUT_MODE_META
import com.radekey.app.model.InputMode
import com.radekey.app.model.KEYBOARD_THEMES
import com.radekey.app.model.KeyVisualStyle
import com.radekey.app.model.KeyboardSettings
import com.radekey.app.model.KeyboardThemeId
import com.radekey.app.theme.OffsetPoppy

private data class InputModeItem(val id: InputMode, val dotColor: Color, val label: String)
private data class KeyStyleOption(val id: KeyVisualStyle, val label: String, val desc: String)

private val INPUT_MODES = listOf(
    InputModeItem(InputMode.EDE, OffsetPoppy.Colors.cyan, "Êđê"),
    InputModeItem(InputMode.VI_TELEX, OffsetPoppy.Colors.magenta, "Telex"),
    InputModeItem(InputMode.VI_VNI, OffsetPoppy.Colors.magenta, "VNI"),
    InputModeItem(InputMode.EN, OffsetPoppy.Colors.yellow, "EN")
)

private val THEME_IDS = listOf(
    KeyboardThemeId.LIGHT,
    KeyboardThemeId.DARK,
    KeyboardThemeId.OCEAN,
    KeyboardThemeId.FOREST,
    KeyboardThemeId.CLAY,
    KeyboardThemeId.AMOLED
)

private val KEY_STYLE_OPTIONS = listOf(
    KeyStyleOption(KeyVisualStyle.HYBRID, "Lai iPhone & Google", "Bo nhẹ, bóng mềm, thanh công cụ gọn"),
    KeyStyleOption(KeyVisualStyle.GBOARD, "Google", "Phẳng, bo tròn kiểu Material You"),
    KeyStyleOption(KeyVisualStyle.IPHONE, "iPhone", "Nổi khối cổ điển, viền mảnh rõ")
)

/**
 * 1:1 port of src/components/SettingsPanel.tsx
 * (After removing circled Chiều cao phím/Một tay/Âm thanh card & Sao lưu & khôi phục card)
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
    onGoToTest: (() -> Unit)? = null
) {
    val showSettings = section == "all" || section == "settings"
    val showThemes = section == "all" || section == "themes"

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // System setup card
        if (section == "settings" && onReplayOnboarding != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .clickable { onReplayOnboarding() }
                    .padding(OffsetPoppy.Spacing.cardPadding),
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
                            .background(
                                if (systemEnabled && isDefaultKeyboard) OffsetPoppy.Colors.cyan
                                else OffsetPoppy.Colors.tickOff
                            )
                    )
                    Column {
                        Text(
                            text = "Bàn phím hệ thống",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = "${if (systemEnabled) "Đã kích hoạt" else "Chưa kích hoạt"} · ${if (isDefaultKeyboard) "Bàn phím cơ sở" else "Chưa mặc định"}",
                            fontSize = 13.sp,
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

        // Themes view
        if (showThemes) {
            ProofCanvas(
                glyph = "Ƀ",
                height = 230.dp,
                interactive = true,
                labelLeft = "Bản in thử CMY",
                labelRight = "Kéo chấm mực"
            )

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
                    Text("Xem trước bàn phím", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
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
                Text("Màu bàn phím", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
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
                Text("Kiểu dáng phím", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                Column {
                    KEY_STYLE_OPTIONS.forEachIndexed { idx, opt ->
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
                                text = if (active) "Đang dùng" else "Chọn",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.secondary
                            )
                        }
                        if (idx < KEY_STYLE_OPTIONS.lastIndex) {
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
                        text = "Áp dụng & gõ thử",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OffsetPoppy.Colors.onInk
                    )
                }
            }
        }

        // Full Settings cards
        if (showSettings) {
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ngôn ngữ & kiểu gõ", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                    Row(
                        modifier = Modifier.clickable { onReset() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Refresh, null, tint = OffsetPoppy.Colors.secondary, modifier = Modifier.size(14.dp))
                        Text("Mặc định", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.secondary)
                    }
                }

                INPUT_MODES.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { m ->
                            val active = settings.inputMode == m.id
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(CircleShape)
                                    .background(if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.canvas)
                                    .clickable { onChange(settings.copy(inputMode = m.id)) }
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(m.dotColor)
                                )
                                Text(
                                    text = m.label,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) OffsetPoppy.Colors.onInk else OffsetPoppy.Colors.ink,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = INPUT_MODE_META[settings.inputMode]?.label ?: "",
                        fontSize = 12.sp,
                        color = OffsetPoppy.Colors.secondary
                    )
                    if (settings.inputMode == InputMode.EDE) {
                        Text(
                            text = "bb→ƀ/Ƀ · cc→č/Č · dd→đ/Đ · ee→ê/Ê · oo→ô/Ô · aa→â/Â · ii→ĭ/Ĭ · uu→ŭ/Ŭ · ox→ŏ/Ŏ · ôx→ô̆/Ô̆ · âx→â̆/Â̆ · ow→ơ/Ơ",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            lineHeight = 17.sp,
                            color = OffsetPoppy.Colors.secondary
                        )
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
                    label = "Hàng phím số",
                    description = "Luôn hiển thị hàng 1–0 phía trên Q–P",
                    checked = settings.showNumberRow
                ) { onChange(settings.copy(showNumberRow = !settings.showNumberRow)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.magenta,
                    label = "Viền phím",
                    description = "Phân tách rõ ranh giới từng phím",
                    checked = settings.showKeyBorders
                ) { onChange(settings.copy(showKeyBorders = !settings.showKeyBorders)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.yellow,
                    label = "Phóng to khi chạm",
                    description = "Hiện bóng ký tự nổi phía trên phím",
                    checked = settings.showKeyPopup
                ) { onChange(settings.copy(showKeyPopup = !settings.showKeyPopup)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.magenta,
                    label = "Vuốt để gõ",
                    description = "Lướt qua các chữ cái để điền từ",
                    checked = settings.glideTyping
                ) { onChange(settings.copy(glideTyping = !settings.glideTyping)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.cyan,
                    label = "Thanh gợi ý từ",
                    description = "Dự đoán từ ngay phía trên bàn phím",
                    checked = settings.showSuggestions
                ) { onChange(settings.copy(showSuggestions = !settings.showSuggestions)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.ink,
                    label = "Rung phản hồi",
                    description = "Rung nhẹ khi chạm phím trên Android",
                    checked = settings.vibrate
                ) { onChange(settings.copy(vibrate = !settings.vibrate)) }
                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                SettingToggleRow(
                    dotColor = OffsetPoppy.Colors.yellow,
                    label = "Hai dấu cách thành dấu chấm",
                    description = "Chạm đúp phím cách để kết thúc câu",
                    checked = settings.doubleSpacePeriod
                ) { onChange(settings.copy(doubleSpacePeriod = !settings.doubleSpacePeriod)) }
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
