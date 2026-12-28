package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yjorimhdok.radekey.theme.OffsetPoppy

/**
 * 1:1 port of src/components/RadeKeyLogo.tsx
 */
@Composable
fun RadeKeyLogo(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val scale = this.size.width / 96f

        // Solid near-black ink squircle
        drawRoundRect(
            color = OffsetPoppy.Colors.ink,
            topLeft = Offset(4f * scale, 4f * scale),
            size = Size(88f * scale, 88f * scale),
            cornerRadius = CornerRadius(24f * scale, 24f * scale)
        )

        // Crisp white proof keycap
        drawRoundRect(
            color = OffsetPoppy.Colors.card,
            topLeft = Offset(16f * scale, 16f * scale),
            size = Size(64f * scale, 64f * scale),
            cornerRadius = CornerRadius(16f * scale, 16f * scale)
        )

        // Three tiny CMY process ink registration marks blended with multiply
        drawCircle(
            color = OffsetPoppy.Colors.cyan,
            radius = 5f * scale,
            center = Offset(38f * scale, 30f * scale),
            blendMode = BlendMode.Multiply
        )
        drawCircle(
            color = OffsetPoppy.Colors.magenta,
            radius = 5f * scale,
            center = Offset(48f * scale, 30f * scale),
            blendMode = BlendMode.Multiply
        )
        drawCircle(
            color = OffsetPoppy.Colors.yellow,
            radius = 5f * scale,
            center = Offset(58f * scale, 30f * scale),
            blendMode = BlendMode.Multiply
        )

        // Bold near-black Êđê Ƀ glyph
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                color = OffsetPoppy.Colors.ink.toArgb()
                textSize = 34f * scale
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
                typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.SANS_SERIF,
                    android.graphics.Typeface.BOLD
                )
            }
            canvas.nativeCanvas.drawText("Ƀ", 48f * scale, 65f * scale, paint)
        }
    }
}
