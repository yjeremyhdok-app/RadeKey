package com.yjorimhdok.radekey.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.AppTab
import com.yjorimhdok.radekey.theme.OffsetPoppy

/**
 * Horizontal top frosted-glass Quartz Rail tab bar.
 * Width-capped (440.dp) and centered so tabs never stretch on tablets/landscape,
 * and uses compact stacked layout on narrow phone widths so labels never wrap or clip.
 */
@Composable
fun QuartzRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    testLabel: String,
    settingsLabel: String,
    themesLabel: String,
    shortcutsLabel: String,
    modifier: Modifier = Modifier
) {
    val config = LocalConfiguration.current
    val isWide = config.screenWidthDp >= 600

    val railShape = RoundedCornerShape(24.dp)
    val glassFill = Brush.linearGradient(
        colors = listOf(
            Color(0xB8FFFFFF),
            Color(0x88FFFFFF),
            Color(0x9CF6F8FC)
        )
    )
    val specularRim = Brush.linearGradient(
        colors = listOf(
            Color(0xF2FFFFFF),
            Color(0x90FFFFFF),
            Color(0xE0FFFFFF)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = railShape,
                    ambientColor = Color(0x2214141A),
                    spotColor = Color(0x2214141A)
                )
                .clip(railShape)
                .background(glassFill)
                .border(1.dp, specularRim, railShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs: List<Triple<AppTab, String, ImageVector>> = listOf(
                Triple(AppTab.TEST, testLabel, Icons.Default.Keyboard),
                Triple(AppTab.SETTINGS, settingsLabel, Icons.Default.Settings),
                Triple(AppTab.THEMES, themesLabel, Icons.Default.Palette),
                Triple(AppTab.SHORTCUTS, shortcutsLabel, Icons.Default.Bolt)
            )

            tabs.forEach { (id, label, icon) ->
                QuartzRailTabButton(
                    icon = icon,
                    label = label,
                    active = activeTab == id,
                    horizontalLayout = isWide,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTab(id) }
                )
            }
        }
    }
}

@Composable
private fun QuartzRailTabButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    horizontalLayout: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "quartzTabScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) Color(0xEA14141A) else Color.Transparent,
        animationSpec = tween(durationMillis = 190),
        label = "quartzTabBg"
    )
    val tintColor by animateColorAsState(
        targetValue = if (active) Color.White else OffsetPoppy.Colors.ink.copy(alpha = 0.82f),
        animationSpec = tween(durationMillis = 190),
        label = "quartzTabTint"
    )

    val itemShape = RoundedCornerShape(20.dp)
    val baseMod = modifier
        .height(if (horizontalLayout) 44.dp else 48.dp)
        .scale(scale)
        .clip(itemShape)
        .background(bgColor)
        .then(
            if (active) Modifier.border(0.75.dp, Color(0x3DFFFFFF), itemShape)
            else Modifier
        )
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
        .padding(horizontal = if (horizontalLayout) 10.dp else 4.dp)

    if (horizontalLayout) {
        Row(
            modifier = baseMod,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tintColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tintColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Column(
            modifier = baseMod,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tintColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tintColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
