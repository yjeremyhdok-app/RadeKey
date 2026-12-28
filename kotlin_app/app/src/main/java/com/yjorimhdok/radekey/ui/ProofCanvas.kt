package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.theme.OffsetPoppy
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 1:1 port of src/components/ProofCanvas.tsx
 */
@Composable
fun ProofCanvas(
    modifier: Modifier = Modifier,
    glyph: String = "Ƀ",
    height: Dp = 240.dp,
    interactive: Boolean = true,
    labelLeft: String = "Chữ cái Êđê",
    labelRight: String = "Kéo 3 chấm mực"
) {
    var cyan by remember { mutableStateOf(Offset(-12f, -4f)) }
    var magenta by remember { mutableStateOf(Offset(10f, 6f)) }
    var yellow by remember { mutableStateOf(Offset(-2f, 12f)) }
    val density = LocalDensity.current

    fun resetOffsets() {
        cyan = Offset(-12f, -4f)
        magenta = Offset(10f, 6f)
        yellow = Offset(-2f, 12f)
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(OffsetPoppy.Radii.heroImage))
                .background(OffsetPoppy.Colors.card)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                val width = size.width
                val h = size.height

                // Proof paper white fill
                drawRect(color = OffsetPoppy.Colors.card)

                // Subtle halftone background dot screen
                val step = 12f * density.density
                var y = 6f * density.density
                while (y < h) {
                    var x = 6f * density.density
                    while (x < width) {
                        val dist = hypot(x - width * 0.42f, y - h * 0.5f)
                        val radius = max(0.4f, 2.2f - dist / (width * 0.45f)) * density.density
                        drawCircle(
                            color = Color(0x40B4B8C4),
                            radius = radius,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }

                val cx = if (interactive) width * 0.36f else width * 0.5f
                val cy = h * 0.56f
                val fontSize = min(width * 0.42f, h * 0.68f)

                fun drawChannel(color: Color, ox: Float, oy: Float, angleDeg: Float) {
                    drawIntoCanvas { canvas ->
                        canvas.save()
                        canvas.translate(cx + ox * density.density, cy + oy * density.density)
                        canvas.rotate(angleDeg)
                        val paint = android.graphics.Paint().apply {
                            this.color = color.toArgb()
                            textSize = fontSize
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                            typeface = android.graphics.Typeface.create(
                                android.graphics.Typeface.SANS_SERIF,
                                android.graphics.Typeface.BOLD
                            )
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                                blendMode = android.graphics.BlendMode.MULTIPLY
                            } else {
                                xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.MULTIPLY)
                            }
                        }
                        val fm = paint.fontMetrics
                        val baseline = -(fm.ascent + fm.descent) / 2f
                        canvas.nativeCanvas.drawText(glyph, 0f, baseline, paint)
                        canvas.restore()
                    }
                }

                drawChannel(OffsetPoppy.Colors.screenCyan, cyan.x * 0.9f, cyan.y * 0.9f, -1.15f)
                drawChannel(OffsetPoppy.Colors.screenMagenta, magenta.x * 0.9f, magenta.y * 0.9f, 0.86f)
                drawChannel(OffsetPoppy.Colors.screenYellow, yellow.x * 0.9f, yellow.y * 0.9f, -0.57f)

                // Registration crop marks in corners
                val m = 14f * density.density
                val len = 8f * density.density
                val stroke = 1f * density.density
                val corners = listOf(
                    floatArrayOf(m, m, 1f, 1f),
                    floatArrayOf(width - m, m, -1f, 1f),
                    floatArrayOf(m, h - m, 1f, -1f),
                    floatArrayOf(width - m, h - m, -1f, -1f)
                )
                for (c in corners) {
                    drawLine(
                        color = OffsetPoppy.Colors.hairline,
                        start = Offset(c[0], c[1] + c[3] * len),
                        end = Offset(c[0], c[1]),
                        strokeWidth = stroke
                    )
                    drawLine(
                        color = OffsetPoppy.Colors.hairline,
                        start = Offset(c[0], c[1]),
                        end = Offset(c[0] + c[2] * len, c[1]),
                        strokeWidth = stroke
                    )
                }

                // Metadata captions
                drawIntoCanvas { canvas ->
                    val paint = android.graphics.Paint().apply {
                        color = OffsetPoppy.Colors.secondary.toArgb()
                        textSize = 11f * density.density
                        isAntiAlias = true
                        typeface = android.graphics.Typeface.MONOSPACE
                    }
                    canvas.nativeCanvas.drawText("C ${cyan.x.roundToInt()},${cyan.y.roundToInt()}", 18f * density.density, 26f * density.density, paint)
                    canvas.nativeCanvas.drawText("M ${magenta.x.roundToInt()},${magenta.y.roundToInt()}", 18f * density.density, 40f * density.density, paint)
                    canvas.nativeCanvas.drawText("Y ${yellow.x.roundToInt()},${yellow.y.roundToInt()}", 18f * density.density, 54f * density.density, paint)
                }
            }

            // Signature 116dp Registration Pad
            if (interactive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .size(OffsetPoppy.Spacing.registerPad)
                        .shadow(5.dp, CircleShape)
                        .clip(CircleShape)
                        .background(OffsetPoppy.Colors.pad)
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = { resetOffsets() })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // 1dp hairline crosshair
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .height(1.dp)
                            .background(OffsetPoppy.Colors.hairline)
                    )
                    Box(
                        Modifier
                            .size(width = 1.dp, height = 92.dp)
                            .background(OffsetPoppy.Colors.hairline)
                    )

                    InkDisc(OffsetPoppy.Colors.cyan, cyan) { delta ->
                        cyan = Offset(
                            (cyan.x + delta.x / density.density).coerceIn(-32f, 32f),
                            (cyan.y + delta.y / density.density).coerceIn(-32f, 32f)
                        )
                    }
                    InkDisc(OffsetPoppy.Colors.magenta, magenta) { delta ->
                        magenta = Offset(
                            (magenta.x + delta.x / density.density).coerceIn(-32f, 32f),
                            (magenta.y + delta.y / density.density).coerceIn(-32f, 32f)
                        )
                    }
                    InkDisc(OffsetPoppy.Colors.yellow, yellow) { delta ->
                        yellow = Offset(
                            (yellow.x + delta.x / density.density).coerceIn(-32f, 32f),
                            (yellow.y + delta.y / density.density).coerceIn(-32f, 32f)
                        )
                    }
                }
            }
        }

        // Unboxed quiet caption row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = labelLeft,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = OffsetPoppy.Colors.secondary
            )
            if (interactive) {
                Text(
                    text = "$labelRight · Đặt lại",
                    fontSize = 12.sp,
                    color = OffsetPoppy.Colors.secondary,
                    modifier = Modifier.clickable { resetOffsets() }
                )
            } else {
                Text(
                    text = labelRight,
                    fontSize = 12.sp,
                    color = OffsetPoppy.Colors.secondary
                )
            }
        }
    }
}

@Composable
private fun InkDisc(
    color: Color,
    offsetDp: Offset,
    onDrag: (Offset) -> Unit
) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (offsetDp.x * density.density).roundToInt(),
                    (offsetDp.y * density.density).roundToInt()
                )
            }
            .size(OffsetPoppy.Spacing.inkDisc)
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = color, blendMode = BlendMode.Multiply)
        }
    }
}
