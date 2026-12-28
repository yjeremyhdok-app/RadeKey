package com.yjorimhdok.radekey.ui

import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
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
import com.yjorimhdok.radekey.MainActivity
import com.yjorimhdok.radekey.i18n.getAppStrings
import com.yjorimhdok.radekey.ime.ImeSystemHelper
import com.yjorimhdok.radekey.model.AppLanguage
import com.yjorimhdok.radekey.theme.OffsetPoppy
import kotlinx.coroutines.delay

enum class OnboardingStep {
    SPLASH,
    WELCOME,
    ENABLE_SYSTEM,
    SET_DEFAULT
}

private fun bringAppToFront(context: Context) {
    try {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NEW_TASK
            )
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // Android 14+ may restrict background activity launches; ON_RESUME handles instant return.
    }
}

/**
 * Real Android onboarding flow:
 * - Premium minimalist Splash screen (logo + RadeKey + "Bộ gõ tiếng Êđê", zero extra text).
 * - Clean Welcome screen with RadeKeyLogo.
 * - Step 1 ("Đặt RadeKey làm ứng dụng cơ sở") -> opens Android Input Method Settings.
 * - Step 2 ("Đặt RadeKey làm bàn phím hệ thống") -> opens Android Input Method Picker,
 *   and once selected goes straight into the app with NO separate success intermediate screen.
 */
@Composable
fun OnboardingFlow(
    initialStep: OnboardingStep = OnboardingStep.SPLASH,
    appLanguage: AppLanguage = AppLanguage.VI,
    systemEnabled: Boolean,
    isDefaultKeyboard: Boolean,
    onEnableSystem: (Boolean) -> Unit,
    onSetDefault: (Boolean) -> Unit,
    onComplete: () -> Unit
) {
    val s = getAppStrings(appLanguage)
    val context = LocalContext.current
    var step by remember(initialStep) { mutableStateOf(initialStep) }
    var allowAutoAdvanceStep1 by remember(initialStep) { mutableStateOf(true) }
    var awaitingEnableReturn by remember { mutableStateOf(false) }
    var awaitingDefaultReturn by remember { mutableStateOf(false) }
    var initialDefaultOnStep2 by remember { mutableStateOf(false) }
    var didCompleteStep2 by remember { mutableStateOf(false) }

    val latestEnabled by rememberUpdatedState(systemEnabled)
    val latestDefault by rememberUpdatedState(isDefaultKeyboard)
    val latestOnEnable by rememberUpdatedState(onEnableSystem)
    val latestOnDefault by rememberUpdatedState(onSetDefault)
    val latestOnComplete by rememberUpdatedState(onComplete)

    fun refreshSystemState(): Pair<Boolean, Boolean> {
        val enabled = ImeSystemHelper.isRadeKeyEnabled(context)
        val isDefault = ImeSystemHelper.isRadeKeyDefault(context)
        if (enabled != latestEnabled) latestOnEnable(enabled)
        if (isDefault != latestDefault) latestOnDefault(isDefault)
        return enabled to isDefault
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

    // Observe Android Settings.Secure changes for best-effort instant return from Settings
    DisposableEffect(context, step) {
        if (step != OnboardingStep.ENABLE_SYSTEM && step != OnboardingStep.SET_DEFAULT) {
            return@DisposableEffect onDispose {}
        }
        val resolver = context.contentResolver
        val handler = Handler(Looper.getMainLooper())
        val contentObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                val (enabled, isDefault) = refreshSystemState()
                if (step == OnboardingStep.ENABLE_SYSTEM && awaitingEnableReturn && enabled) {
                    awaitingEnableReturn = false
                    bringAppToFront(context)
                } else if (step == OnboardingStep.SET_DEFAULT && awaitingDefaultReturn && isDefault) {
                    awaitingDefaultReturn = false
                    bringAppToFront(context)
                }
            }
        }
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.ENABLED_INPUT_METHODS),
            false,
            contentObserver
        )
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD),
            false,
            contentObserver
        )
        onDispose {
            resolver.unregisterContentObserver(contentObserver)
        }
    }

    // Track initial default state when entering Step 2
    LaunchedEffect(step) {
        if (step == OnboardingStep.SPLASH) {
            delay(1350)
            refreshSystemState()
            step = OnboardingStep.WELCOME
        } else if (step == OnboardingStep.ENABLE_SYSTEM || step == OnboardingStep.SET_DEFAULT) {
            if (step == OnboardingStep.SET_DEFAULT) {
                val (_, isDefaultNow) = refreshSystemState()
                initialDefaultOnStep2 = isDefaultNow
                didCompleteStep2 = false
            }
            while (true) {
                refreshSystemState()
                delay(400)
            }
        }
    }

    // Auto-advance Step 1 -> Step 2 once RadeKey is enabled in Android Settings
    LaunchedEffect(step, systemEnabled, allowAutoAdvanceStep1) {
        if (step == OnboardingStep.ENABLE_SYSTEM && systemEnabled && allowAutoAdvanceStep1) {
            awaitingEnableReturn = false
            delay(250)
            step = OnboardingStep.SET_DEFAULT
        }
    }

    // Immediately enter app once RadeKey becomes the default system keyboard (no success card)
    LaunchedEffect(step, isDefaultKeyboard, awaitingDefaultReturn, initialDefaultOnStep2) {
        val shouldAutoComplete = step == OnboardingStep.SET_DEFAULT &&
            isDefaultKeyboard &&
            (awaitingDefaultReturn || !initialDefaultOnStep2)
        if (shouldAutoComplete && !didCompleteStep2) {
            didCompleteStep2 = true
            awaitingDefaultReturn = false
            latestOnComplete()
        }
    }

    if (step == OnboardingStep.SPLASH) {
        PremiumSplashScreen(
            subtitle = s.splashSubtitle,
            onTap = {
                refreshSystemState()
                step = OnboardingStep.WELCOME
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OffsetPoppy.Colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (step) {
                OnboardingStep.WELCOME -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(OffsetPoppy.Colors.canvas)
                                .padding(8.dp)
                        ) {
                            RadeKeyLogo(size = 104.dp)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.welcomeTitle,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OffsetPoppy.Colors.ink,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = s.welcomeSubtitle,
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp,
                                color = OffsetPoppy.Colors.secondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    PrimaryCapsuleButton(text = s.startSetup, enabled = true) {
                        val (enabled, _) = refreshSystemState()
                        allowAutoAdvanceStep1 = true
                        step = if (enabled) {
                            OnboardingStep.SET_DEFAULT
                        } else {
                            OnboardingStep.ENABLE_SYSTEM
                        }
                    }
                }

                OnboardingStep.ENABLE_SYSTEM -> {
                    StepTopBar(
                        title = s.step1Title,
                        progress = "1 / 2",
                        backCd = s.back,
                        onBack = { step = OnboardingStep.WELCOME }
                    )
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = s.step1Header,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = s.step1Subtitle,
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
                                allowAutoAdvanceStep1 = true
                                awaitingEnableReturn = true
                                ImeSystemHelper.openInputMethodSettings(context)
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
                                    text = if (systemEnabled) s.step1Enabled else s.step1Disabled,
                                    fontSize = 12.5.sp,
                                    color = OffsetPoppy.Colors.secondary
                                )
                            }
                        }
                        if (systemEnabled) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = s.step1Enabled,
                                tint = OffsetPoppy.Colors.ink,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = s.step1Cta,
                                tint = OffsetPoppy.Colors.secondary
                            )
                        }
                    }

                    PrimaryCapsuleButton(
                        text = if (systemEnabled) s.step1Continue else s.step1Cta,
                        enabled = true
                    ) {
                        if (systemEnabled) {
                            step = OnboardingStep.SET_DEFAULT
                        } else {
                            allowAutoAdvanceStep1 = true
                            awaitingEnableReturn = true
                            ImeSystemHelper.openInputMethodSettings(context)
                        }
                    }

                    Text(
                        text = s.step1Skip,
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
                        title = s.step2Title,
                        progress = "2 / 2",
                        backCd = s.back,
                        onBack = {
                            allowAutoAdvanceStep1 = false
                            step = OnboardingStep.ENABLE_SYSTEM
                        }
                    )
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = s.step2Header,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffsetPoppy.Colors.ink
                        )
                        Text(
                            text = s.step2Subtitle,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = OffsetPoppy.Colors.secondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    // Status-only card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadeKeyLogo(size = 36.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RadeKey",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OffsetPoppy.Colors.ink
                            )
                            Text(
                                text = if (isDefaultKeyboard) s.setupBaseOn else s.step2NotDefault,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = OffsetPoppy.Colors.secondary
                            )
                        }
                    }

                    PrimaryCapsuleButton(text = s.step2Cta, enabled = true) {
                        if (isDefaultKeyboard) {
                            onComplete()
                        } else if (ImeSystemHelper.isRadeKeyEnabled(context)) {
                            awaitingDefaultReturn = true
                            ImeSystemHelper.showInputMethodPicker(context)
                        } else {
                            allowAutoAdvanceStep1 = true
                            awaitingEnableReturn = true
                            ImeSystemHelper.openInputMethodSettings(context)
                        }
                    }

                    Text(
                        text = s.step2Skip,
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
fun PremiumSplashScreen(
    subtitle: String,
    onTap: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "splashPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), OffsetPoppy.Colors.canvas)
                )
            )
            .clickable { onTap() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 22.dp,
                        shape = RoundedCornerShape(34.dp),
                        ambientColor = Color(0x2214141A),
                        spotColor = Color(0x2414141A)
                    )
                    .clip(RoundedCornerShape(34.dp))
                    .background(OffsetPoppy.Colors.card)
                    .padding(10.dp)
            ) {
                RadeKeyLogo(size = 108.dp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "RadeKey",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp,
                    color = OffsetPoppy.Colors.ink
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = OffsetPoppy.Colors.secondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            CmyTriDots(dotSize = 10.dp, modifier = Modifier.alpha(pulse))
        }
    }
}

@Composable
fun CmyTriDots(
    dotSize: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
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
private fun StepTopBar(
    title: String,
    progress: String,
    backCd: String = "Quay lại",
    onBack: () -> Unit
) {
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
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, backCd, tint = OffsetPoppy.Colors.ink)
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
