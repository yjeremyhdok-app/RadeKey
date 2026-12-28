package com.yjorimhdok.radekey.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Centralized Design Tokens — Offset Poppy
 * 1:1 port of src/theme/offsetPoppy.ts
 */
object OffsetPoppy {
    object Colors {
        val primary = Color(0xFF14141A)
        val accent = Color(0xFFFF2D8A)
        val canvas = Color(0xFFEDEFF3)
        val card = Color(0xFFFFFFFF)
        val ink = Color(0xFF14141A)
        val secondary = Color(0xFF636572)
        val hairline = Color(0xFFD5D8E0)
        val tickOff = Color(0xFFB4B8C4)
        val onInk = Color(0xFFFFFFFF)

        // Process inks — never use for text or primary buttons
        val cyan = Color(0xFF00B4EA)
        val magenta = Color(0xFFFF2D8A)
        val yellow = Color(0xFFFFD60A)

        // Screen / canvas proof inks
        val screenCyan = Color(0xFF00B2EA)
        val screenMagenta = Color(0xFFFF2684)
        val screenYellow = Color(0xFFFFDE14)
        val ditherDark = Color(0xFF261CBE)
        val ditherLight = Color(0xFFFFD6E2)

        // Interactive pad & glass
        val pad = Color(0xEBFFFFFF)
        val glassBg = Color(0xC7FFFFFF)
        val glassBorder = Color(0xA6FFFFFF)
    }

    object Radii {
        val thumb = 14.dp
        val thumbRing = 17.dp
        val galleryImage = 22.dp
        val summaryImage = 24.dp
        val card = 28.dp
        val heroImage = 30.dp
        val pill = 9999.dp
    }

    object Spacing {
        val screenMargin = 16.dp
        val detailMargin = 20.dp
        val controlMargin = 24.dp
        val galleryGap = 14.dp
        val cardPadding = 18.dp
        val thumbGap = 9.dp
        val roundButton = 44.dp
        val registerPad = 116.dp
        val inkDisc = 40.dp
        val rulerHeight = 30.dp
        val settingRow = 54.dp
        val ctaHeight = 56.dp
        val tabItemWidth = 78.dp
        val tabItemHeight = 52.dp
    }
}
