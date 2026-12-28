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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.yjorimhdok.radekey.ime.ImeSystemHelper
import com.yjorimhdok.radekey.theme.OffsetPoppy
import kotlinx.coroutines.delay

enum class OnboardingStep {
    SPLASH,
    WELCOME,
    ENABLE_SYSTEM,
    SET_DEFAULT
}

/**
 * Real Android onboarding flow:
 * - Step 1 launches Settings.ACTION_INPUT_METHOD_SETTINGS so the user actually enables RadeKey.
 * - Step 2 launches InputMethodManager.showInputMethodPicker() so the user actually selects RadeKey.
 * - Both steps automatically refresh live Android system state on resume and while visible.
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
    val context = LocalContext.current
    var step by remember(initialStep) { mutableStateOf(initialStep) }

    fun refreshSystemState() {
        val enabled = ImeSystemHelper.isRadeKeyEnabled(context)
        val isDefault = ImeSystemHelper.isRadeKeyDefault(context)
        if (enabled != systemEnabled) onEnableSystem(enabled)
        if (isDefault != isDefaultKeyboard) onSetDefault(isDefault)
    }

    // Refresh immediately whenever user returns from Android Settings
    DisposableEffect(context) {
        val owner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshSystemState()
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }

    // Poll lightly while on setup steps because showInputMethodPicker() is a system dialog
    // that doesn't always trigger Activity ON_RESUME after switching keyboard.
    LaunchedEffect(step) {
        if (step == OnboardingStep.SPLASH) {
            delay(1250)
            refreshSystemState()
            step = OnboardingStep.WELCOME
        } else if (step == OnboardingStep.ENABLE_SYSTEM || step == OnboardingStep.SET_DEFAULT) {
            while (true) {
                refreshSystemState()
                delay(400)
            }
        }
    }

    if (step == OnboardingStep.SPLASH) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OffsetPoppy.Colors.canvas)
                .clickable {
                    refreshSystemState()
                    step = OnboardingStep.WELCOME
                }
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
                                text = "Bàn phím Android gõ tiếng Êđê và tiếng Việt Telex, gọn nhẹ và dễ dùng.",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = OffsetPoppy.Colors.secondary
                            )
                        }
                        Column {
                            val items = listOf(
                                OffsetPoppy.Colors.cyan to "Bật RadeKey trong Cài đặt bàn phím Android",
                                OffsetPoppy.Colors.magenta to "Chọn RadeKey làm bàn phím mặc định",
                                OffsetPoppy.Colors.yellow to "Tùy chỉnh giao diện và gõ thử"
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
                        refreshSystemState()
                        step = if (ImeSystemHelper.isRadeKeyEnabled(context)) {
                            OnboardingStep.SET_DEFAULT
                        } else {
                            OnboardingStep.ENABLE_SYSTEM
                        }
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
                            text = "Nhấn nút bên dưới để mở Cài đặt Android và gạt bật RadeKey trong mục Bàn phím trên màn hình.",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = OffsetPoppy.Colors.secondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .clickable { ImeSystemHelper.openInputMethodSettings(context) }
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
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
                                Text(
                                    text = "RadeKey",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OffsetPoppy.Colors.ink
                                )
                                Text(
                                    text = if (systemEnabled) "Đã bật trong cài đặt Android" else "Chạm để mở Cài đặt Android",
                                    fontSize = 12.5.sp,
                                    color = OffsetPoppy.Colors.secondary
                                )
                            }
                        }
                        if (systemEnabled) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Đã bật",
                                tint = OffsetPoppy.Colors.ink,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Mở cài đặt",
                                tint = OffsetPoppy.Colors.secondary
                            )
                        }
                    }

                    if (systemEnabled) {
                        PrimaryCapsuleButton(text = "Chọn bàn phím mặc định", enabled = true) {
                            step = OnboardingStep.SET_DEFAULT
                        }
                    } else {
                        PrimaryCapsuleButton(text = "Mở cài đặt bàn phím", enabled = true) {
                            ImeSystemHelper.openInputMethodSettings(context)
                        }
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
                            text = "Nhấn nút bên dưới để mở hộp thoại chọn bàn phím của Android và chọn RadeKey.",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = OffsetPoppy.Colors.secondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .clickable {
                                if (ImeSystemHelper.isRadeKeyEnabled(context)) {
                                    ImeSystemHelper.showInputMethodPicker(context)
                                } else {
                                    ImeSystemHelper.openInputMethodSettings(context)
                                }
                            }
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            RadeKeyLogo(size = 32.dp)
                            Column {
                                Text(
                                    text = "RadeKey",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OffsetPoppy.Colors.ink
                                )
                                Text(
                                    text = when {
                                        !systemEnabled -> "Cần bật RadeKey ở Bước 1 trước"
                                        isDefaultKeyboard -> "Đang là bàn phím mặc định"
                                        else -> "Chạm để mở bộ chọn bàn phím"
                                    },
                                    fontSize = 12.5.sp,
                                    color = OffsetPoppy.Colors.secondary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isDefaultKeyboard) OffsetPoppy.Colors.ink else Color.Transparent)
                                .border(
                                    2.dp,
                                    if (isDefaultKeyboard) OffsetPoppy.Colors.ink else OffsetPoppy.Colors.tickOff,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDefaultKeyboard) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = OffsetPoppy.Colors.onInk,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (isDefaultKeyboard) {
                        PrimaryCapsuleButton(text = "Vào ứng dụng RadeKey", enabled = true) {
                            onComplete()
                        }
                    } else {
                        PrimaryCapsuleButton(text = "Chọn RadeKey làm mặc định", enabled = systemEnabled) {
                            ImeSystemHelper.showInputMethodPicker(context)
                        }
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
