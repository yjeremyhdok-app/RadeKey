package com.yjorimhdok.radekey.ui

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.yjorimhdok.radekey.theme.OffsetPoppy
import kotlinx.coroutines.delay

enum class OnboardingStep {
    SPLASH,
    WELCOME,
    ENABLE_SYSTEM,
    SET_DEFAULT
}

private data class SystemKeyboardItem(val id: String, val name: String, val subtitle: String)

private val SYSTEM_KEYBOARDS = listOf(
    SystemKeyboardItem("gboard", "Gboard", "Bàn phím Google"),
    SystemKeyboardItem("samsung", "Bàn phím Samsung", "Bàn phím hệ thống"),
    SystemKeyboardItem("radekey", "RadeKey", "Tiếng Êđê & Tiếng Việt Telex")
)

/**
 * 1:1 port of src/components/OnboardingFlow.tsx
 */
@Composable
fun OnboardingFlow(
    initialStep: OnboardingStep = OnboardingStep.SPLASH,
    systemEnabled: Boolean,
    isDefaultKeyboard: Boolean,
    onEnableSystem: (Boolean) -> Unit,
    onSetDefault: (Boolean) -> Unit,
    onComplete: () -> Unit
) {
    var step by remember(initialStep) { mutableStateOf(initialStep) }
    var confirmOpen by remember { mutableStateOf(false) }
    var selectedIme by remember(isDefaultKeyboard) {
        mutableStateOf(if (isDefaultKeyboard) "radekey" else "gboard")
    }

    LaunchedEffect(step) {
        if (step == OnboardingStep.SPLASH) {
            delay(1250)
            step = OnboardingStep.WELCOME
        }
    }

    if (step == OnboardingStep.SPLASH) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OffsetPoppy.Colors.canvas)
                .clickable { step = OnboardingStep.WELCOME }
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                RadeKeyLogo(size = 96.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "RadeKey",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffsetPoppy.Colors.ink
                    )
                    Text(
                        text = "Bàn phím tiếng Êđê & tiếng Việt Telex",
                        fontSize = 13.sp,
                        color = OffsetPoppy.Colors.secondary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                CmyTriDots(dotSize = 14.dp)
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OffsetPoppy.Colors.canvas),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (step) {
                OnboardingStep.WELCOME -> {
                    ProofCanvas(
                        glyph = "Ƀ",
                        height = 220.dp,
                        interactive = false,
                        labelLeft = "RadeKey",
                        labelRight = "Êđê · Telex · EN"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Xin chào bạn",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OffsetPoppy.Colors.ink
                            )
                            Text(
                                text = "Bàn phím Android gõ tiếng Êđê và tiếng Việt Telex, đầy đủ dấu, trình bày gọn như tờ in thử.",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = OffsetPoppy.Colors.secondary
                            )
                        }
                        Column {
                            val items = listOf(
                                OffsetPoppy.Colors.cyan to "Thiết đặt RadeKey làm bàn phím hệ thống",
                                OffsetPoppy.Colors.magenta to "Chọn RadeKey làm bàn phím cơ sở (mặc định)",
                                OffsetPoppy.Colors.yellow to "Tùy chỉnh giao diện và gõ thử văn bản"
                            )
                            items.forEachIndexed { idx, (color, text) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Text(
                                        text = text,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = OffsetPoppy.Colors.ink
                                    )
                                }
                                if (idx < items.lastIndex) {
                                    HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                                }
                            }
                        }
                    }

                    PrimaryCapsuleButton(text = "Bắt đầu thiết lập", enabled = true) {
                        step = OnboardingStep.ENABLE_SYSTEM
                    }
                }

                OnboardingStep.ENABLE_SYSTEM -> {
                    StepTopBar(
                        title = "Bước 1",
                        progress = "1 / 2",
                        onBack = { step = OnboardingStep.WELCOME }
                    )
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = "Thiết đặt hệ thống",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = "Gạt công tắc bên dưới để kích hoạt RadeKey trong danh sách bàn phím Android.",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = OffsetPoppy.Colors.secondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(0.55f)
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(OffsetPoppy.Colors.tickOff)
                                )
                                Column {
                                    Text("Gboard", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.ink)
                                    Text("Bàn phím Google", fontSize = 12.5.sp, color = OffsetPoppy.Colors.secondary)
                                }
                            }
                            OffsetSwitch(checked = true, trackColor = OffsetPoppy.Colors.tickOff)
                        }
                        HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (systemEnabled) {
                                        onEnableSystem(false)
                                        onSetDefault(false)
                                        selectedIme = "gboard"
                                    } else {
                                        confirmOpen = true
                                    }
                                }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (systemEnabled) OffsetPoppy.Colors.cyan
                                            else OffsetPoppy.Colors.hairline
                                        )
                                )
                                Column {
                                    Text("RadeKey", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                                    Text(
                                        text = if (systemEnabled) "Đã kích hoạt hệ thống" else "Chạm để kích hoạt",
                                        fontSize = 12.5.sp,
                                        color = OffsetPoppy.Colors.secondary
                                    )
                                }
                            }
                            OffsetSwitch(
                                checked = systemEnabled,
                                trackColor = if (systemEnabled) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.tickOff
                            )
                        }
                    }

                    PrimaryCapsuleButton(text = "Chọn bàn phím cơ sở", enabled = systemEnabled) {
                        step = OnboardingStep.SET_DEFAULT
                    }
                    Text(
                        text = "Bỏ qua và vào thẳng ứng dụng",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = OffsetPoppy.Colors.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onComplete() }
                            .padding(vertical = 8.dp)
                    )
                }

                OnboardingStep.SET_DEFAULT -> {
                    StepTopBar(
                        title = "Bước 2",
                        progress = "2 / 2",
                        onBack = { step = OnboardingStep.ENABLE_SYSTEM }
                    )
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = "Bàn phím cơ sở",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = "Chọn RadeKey làm phương thức nhập mặc định khi mở ô văn bản trên Android.",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = OffsetPoppy.Colors.secondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        SYSTEM_KEYBOARDS.forEachIndexed { idx, kb ->
                            val active = selectedIme == kb.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedIme = kb.id
                                        onSetDefault(kb.id == "radekey")
                                    }
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (kb.id == "radekey") {
                                        RadeKeyLogo(size = 32.dp)
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(OffsetPoppy.Colors.canvas),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Keyboard,
                                                contentDescription = null,
                                                tint = OffsetPoppy.Colors.secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(kb.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                                        Text(kb.subtitle, fontSize = 12.5.sp, color = OffsetPoppy.Colors.secondary)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (active) OffsetPoppy.Colors.ink else Color.Transparent)
                                        .border(
                                            2.dp,
                                            if (active) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.tickOff,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (active) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = OffsetPoppy.Colors.onInk,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < SYSTEM_KEYBOARDS.lastIndex) {
                                HorizontalDivider(color = OffsetPoppy.Colors.canvas)
                            }
                        }
                    }

                    PrimaryCapsuleButton(text = "Vào ứng dụng RadeKey", enabled = selectedIme == "radekey") {
                        onComplete()
                    }
                    Text(
                        text = "Để sau, vào app ngay",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = OffsetPoppy.Colors.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onComplete() }
                            .padding(vertical = 8.dp)
                    )
                }

                OnboardingStep.SPLASH -> Unit
            }
        }
    }

    if (confirmOpen) {
        Dialog(onDismissRequest = { confirmOpen = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                    .background(OffsetPoppy.Colors.card)
                    .padding(24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, null, tint = OffsetPoppy.Colors.ink, modifier = Modifier.size(20.dp))
                    Text("Bật RadeKey?", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                }
                Text(
                    text = "Mô phỏng hộp thoại hệ thống Android: cho phép RadeKey hoạt động làm bàn phím trên màn hình. Mọi dữ liệu gõ đều lưu cục bộ trên máy.",
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = OffsetPoppy.Colors.secondary,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.canvas)
                            .clickable { confirmOpen = false }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Hủy", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.ink)
                    }
                    Box(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.ink)
                            .clickable {
                                confirmOpen = false
                                onEnableSystem(true)
                            }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Kích hoạt", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.onInk)
                    }
                }
            }
        }
    }
}

@Composable
fun CmyTriDots(dotSize: androidx.compose.ui.unit.Dp) {
    androidx.compose.foundation.Canvas(
        modifier = Modifier
            .size(width = dotSize * 2.4f, height = dotSize)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        val r = dotSize.toPx() / 2f
        val step = dotSize.toPx() * 0.65f
        drawCircle(OffsetPoppy.Colors.cyan, radius = r, center = androidx.compose.ui.geometry.Offset(r, r), blendMode = BlendMode.Multiply)
        drawCircle(OffsetPoppy.Colors.magenta, radius = r, center = androidx.compose.ui.geometry.Offset(r + step, r), blendMode = BlendMode.Multiply)
        drawCircle(OffsetPoppy.Colors.yellow, radius = r, center = androidx.compose.ui.geometry.Offset(r + step * 2, r), blendMode = BlendMode.Multiply)
    }
}

@Composable
private fun StepTopBar(title: String, progress: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(OffsetPoppy.Colors.glassBg)
                .border(1.dp, OffsetPoppy.Colors.glassBorder, CircleShape)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Quay lại", tint = OffsetPoppy.Colors.ink)
        }
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = OffsetPoppy.Colors.ink)
        Text(progress, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = OffsetPoppy.Colors.secondary)
    }
}

@Composable
private fun PrimaryCapsuleButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(OffsetPoppy.Spacing.ctaHeight)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .background(OffsetPoppy.Colors.ink)
            .clickable(enabled = enabled) { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = OffsetPoppy.Colors.onInk)
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = OffsetPoppy.Colors.onInk,
            modifier = Modifier
                .padding(start = 8.dp)
                .size(18.dp)
        )
    }
}

@Composable
fun OffsetSwitch(checked: Boolean, trackColor: Color) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 24.dp)
            .clip(CircleShape)
            .background(trackColor)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = if (checked) 20.dp else 0.dp)
                .size(16.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else OffsetPoppy.Colors.tickOff)
        )
    }
}
