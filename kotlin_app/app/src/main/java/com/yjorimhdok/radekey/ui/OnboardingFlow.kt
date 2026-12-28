package com.yjorimhdok.radekey.ui

import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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

    if (step == OnboardingStep.WELCOME) {
        WelcomeHeroScreen(
            title = s.welcomeTitle,
            subtitle = s.welcomeSubtitle,
            ctaText = s.startSetup,
            onStart = {
                val (enabled, _) = refreshSystemState()
                allowAutoAdvanceStep1 = true
                step = if (enabled) {
                    OnboardingStep.SET_DEFAULT
                } else {
                    OnboardingStep.ENABLE_SYSTEM
                }
            }
        )
        return
    }

    val stepEntrance = remember(step) { Animatable(0f) }
    LaunchedEffect(step) {
        stepEntrance.snapTo(0f)
        stepEntrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
        )
    }
    val sp = stepEntrance.value

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        AtmosphericBackdrop()

        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .graphicsLayer {
                    alpha = sp
                    translationY = (1f - sp) * 20f
                },
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            when (step) {
                OnboardingStep.WELCOME -> Unit

                OnboardingStep.ENABLE_SYSTEM -> {
                    StepTopBar(
                        title = s.step1Title,
                        progress = "1 / 2",
                        backCd = s.back,
                        onBack = { step = OnboardingStep.WELCOME }
                    )
                    Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                        Text(
                            text = s.step1Header,
                            fontSize = 28.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.7).sp,
                            color = OffsetPoppy.Colors.ink
                        )
                        // Precision CMY hairline registration rule
                        Row(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 10.dp)
                                .width(40.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                        ) {
                            Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.cyan))
                            Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.magenta))
                            Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.yellow))
                        }
                        Text(
                            text = s.step1Subtitle,
                            fontSize = 15.5.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium,
                            color = OffsetPoppy.Colors.secondary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(OffsetPoppy.Radii.card),
                                ambientColor = Color(0x2214141A),
                                spotColor = Color(0x2814141A)
                            )
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .border(
                                1.dp,
                                Color(0xF0FFFFFF),
                                RoundedCornerShape(OffsetPoppy.Radii.card)
                            )
                            .clickable {
                                allowAutoAdvanceStep1 = true
                                awaitingEnableReturn = true
                                ImeSystemHelper.openInputMethodSettings(context)
                            }
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (systemEnabled) OffsetPoppy.Colors.cyan.copy(alpha = 0.16f)
                                        else OffsetPoppy.Colors.canvas
                                    )
                                    .border(
                                        1.dp,
                                        if (systemEnabled) OffsetPoppy.Colors.cyan.copy(alpha = 0.30f)
                                        else OffsetPoppy.Colors.ink.copy(alpha = 0.06f),
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (systemEnabled) OffsetPoppy.Colors.cyan
                                            else OffsetPoppy.Colors.hairline
                                        )
                                )
                            }
                            Column {
                                Text(
                                    text = "RadeKey",
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp,
                                    color = OffsetPoppy.Colors.ink
                                )
                                Text(
                                    text = if (systemEnabled) s.step1Enabled else s.step1Disabled,
                                    fontSize = 13.sp,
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

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 18.dp,
                                shape = CircleShape,
                                ambientColor = Color(0x3614141A),
                                spotColor = Color(0x4014141A)
                            )
                            .clip(CircleShape)
                    ) {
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
                    }

                    Text(
                        text = s.step1Skip,
                        fontSize = 13.5.sp,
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
                    Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                        Text(
                            text = s.step2Header,
                            fontSize = 28.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.7).sp,
                            color = OffsetPoppy.Colors.ink
                        )
                        // Precision CMY hairline registration rule
                        Row(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 10.dp)
                                .width(40.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                        ) {
                            Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.cyan))
                            Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.magenta))
                            Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.yellow))
                        }
                        Text(
                            text = s.step2Subtitle,
                            fontSize = 15.5.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium,
                            color = OffsetPoppy.Colors.secondary
                        )
                    }

                    // Elevated status-only card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(OffsetPoppy.Radii.card),
                                ambientColor = Color(0x2214141A),
                                spotColor = Color(0x2814141A)
                            )
                            .clip(RoundedCornerShape(OffsetPoppy.Radii.card))
                            .background(OffsetPoppy.Colors.card)
                            .border(
                                1.dp,
                                Color(0xF0FFFFFF),
                                RoundedCornerShape(OffsetPoppy.Radii.card)
                            )
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    ambientColor = Color(0x1E14141A),
                                    spotColor = Color(0x2414141A)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .background(OffsetPoppy.Colors.card)
                                .border(1.dp, OffsetPoppy.Colors.ink.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
                                .padding(4.dp)
                        ) {
                            RadeKeyLogo(size = 38.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RadeKey",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.2).sp,
                                color = OffsetPoppy.Colors.ink
                            )
                            Text(
                                text = if (isDefaultKeyboard) s.setupBaseOn else s.step2NotDefault,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = OffsetPoppy.Colors.secondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 18.dp,
                                shape = CircleShape,
                                ambientColor = Color(0x3614141A),
                                spotColor = Color(0x4014141A)
                            )
                            .clip(CircleShape)
                    ) {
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
                    }

                    Text(
                        text = s.step2Skip,
                        fontSize = 13.5.sp,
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
fun AtmosphericBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6F7FA), Color(0xFFECEFF4), Color(0xFFE6E9F0))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.36f
            val maxR = minOf(w, h) * 0.76f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.cyan.copy(alpha = 0.21f), Color.Transparent),
                    center = Offset(cx - w * 0.30f, cy - h * 0.16f),
                    radius = maxR * 0.92f
                ),
                center = Offset(cx - w * 0.30f, cy - h * 0.16f),
                radius = maxR * 0.92f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.magenta.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx + w * 0.30f, cy + h * 0.26f),
                    radius = maxR * 0.86f
                ),
                center = Offset(cx + w * 0.30f, cy + h * 0.26f),
                radius = maxR * 0.86f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.yellow.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx + w * 0.24f, cy - h * 0.10f),
                    radius = maxR * 0.66f
                ),
                center = Offset(cx + w * 0.24f, cy - h * 0.10f),
                radius = maxR * 0.66f
            )

            val dotStep = 20.dp.toPx()
            val dotR = 1.1.dp.toPx()
            var y = dotStep / 2f
            while (y < h) {
                var x = dotStep / 2f
                while (x < w) {
                    val dx = x - cx
                    val dy = y - cy
                    val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                    val falloff = (1f - (dist / (maxR * 0.96f))).coerceIn(0f, 1f)
                    if (falloff > 0.04f) {
                        drawCircle(
                            color = OffsetPoppy.Colors.ink.copy(alpha = 0.075f * falloff * falloff),
                            radius = dotR,
                            center = Offset(x, y)
                        )
                    }
                    x += dotStep
                }
                y += dotStep
            }
        }
    }
}

@Composable
fun WelcomeHeroScreen(
    title: String,
    subtitle: String,
    ctaText: String,
    onStart: () -> Unit
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing)
        )
    }

    val p = entrance.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6F7FA), Color(0xFFECEFF4), Color(0xFFE6E9F0))
                )
            )
    ) {
        // Precision dot-matrix grid + diffused CMY ambient light blooms
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.42f
            val maxR = minOf(w, h) * 0.74f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.cyan.copy(alpha = 0.21f), Color.Transparent),
                    center = Offset(cx - w * 0.29f, cy - h * 0.14f),
                    radius = maxR * 0.92f
                ),
                center = Offset(cx - w * 0.29f, cy - h * 0.14f),
                radius = maxR * 0.92f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.magenta.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx + w * 0.29f, cy + h * 0.20f),
                    radius = maxR * 0.86f
                ),
                center = Offset(cx + w * 0.29f, cy + h * 0.20f),
                radius = maxR * 0.86f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.yellow.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx + w * 0.22f, cy - h * 0.12f),
                    radius = maxR * 0.66f
                ),
                center = Offset(cx + w * 0.22f, cy - h * 0.12f),
                radius = maxR * 0.66f
            )

            val step = 20.dp.toPx()
            val dotR = 1.1.dp.toPx()
            var y = step / 2f
            while (y < h) {
                var x = step / 2f
                while (x < w) {
                    val dx = x - cx
                    val dy = y - cy
                    val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                    val falloff = (1f - (dist / (maxR * 0.94f))).coerceIn(0f, 1f)
                    if (falloff > 0.04f) {
                        drawCircle(
                            color = OffsetPoppy.Colors.ink.copy(alpha = 0.075f * falloff * falloff),
                            radius = dotR,
                            center = Offset(x, y)
                        )
                    }
                    x += step
                }
                y += step
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
        val minContentH = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minContentH)
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(8.dp))

            // Central architectural hero lockup
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = p
                        translationY = (1f - p) * 26f
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .scale(0.94f + 0.06f * p),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer concentric hairline ring
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xADFFFFFF), Color(0x22FFFFFF), Color.Transparent)
                                )
                            )
                            .border(1.dp, OffsetPoppy.Colors.ink.copy(alpha = 0.08f), CircleShape)
                    )

                    // Tiny CMY registration micro-dots on ring perimeter
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 42.dp, top = 18.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.cyan.copy(alpha = 0.80f))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 26.dp, top = 36.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.yellow.copy(alpha = 0.75f))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 46.dp, bottom = 22.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(OffsetPoppy.Colors.magenta.copy(alpha = 0.70f))
                    )

                    // Offset Cyan registration back plate
                    Box(
                        modifier = Modifier
                            .size(142.dp)
                            .offset(x = (-11 * p).dp, y = (7 * p).dp)
                            .rotate(-6f * p)
                            .clip(RoundedCornerShape(38.dp))
                            .background(OffsetPoppy.Colors.cyan.copy(alpha = 0.21f * p))
                            .border(1.dp, OffsetPoppy.Colors.cyan.copy(alpha = 0.28f * p), RoundedCornerShape(38.dp))
                    )

                    // Offset Magenta registration back plate
                    Box(
                        modifier = Modifier
                            .size(142.dp)
                            .offset(x = (11 * p).dp, y = (-6 * p).dp)
                            .rotate(5.5f * p)
                            .clip(RoundedCornerShape(38.dp))
                            .background(OffsetPoppy.Colors.magenta.copy(alpha = 0.16f * p))
                            .border(1.dp, OffsetPoppy.Colors.magenta.copy(alpha = 0.22f * p), RoundedCornerShape(38.dp))
                    )

                    // Primary elevated ceramic white pedestal for the hyper-shadow Ƀ Č Ê logo
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 30.dp,
                                shape = RoundedCornerShape(40.dp),
                                ambientColor = Color(0x2B14141A),
                                spotColor = Color(0x3614141A)
                            )
                            .clip(RoundedCornerShape(40.dp))
                            .background(OffsetPoppy.Colors.card)
                            .border(1.dp, Color(0xF0FFFFFF), RoundedCornerShape(40.dp))
                            .padding(10.dp)
                    ) {
                        RadeKeyLogo(size = 126.dp)
                    }
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = title,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.9).sp,
                    color = OffsetPoppy.Colors.ink,
                    textAlign = TextAlign.Center
                )

                // Precision CMY hairline registration rule
                Row(
                    modifier = Modifier
                        .padding(top = 16.dp, bottom = 14.dp)
                        .width(44.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                ) {
                    Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.cyan))
                    Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.magenta))
                    Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.yellow))
                }

                Text(
                    text = subtitle,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = OffsetPoppy.Colors.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            // Grounded bottom thumb-zone capsule CTA
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = p
                        translationY = (1f - p) * 20f
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x3614141A),
                        spotColor = Color(0x4014141A)
                    )
                    .clip(CircleShape)
            ) {
                PrimaryCapsuleButton(text = ctaText, enabled = true, onClick = onStart)
            }
        }
        }
    }
}

@Composable
fun PremiumSplashScreen(
    subtitle: String,
    onTap: () -> Unit
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
        )
    }

    val transition = rememberInfiniteTransition(label = "splashSweep")
    val sweep by transition.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "barSweep"
    )

    val p = entrance.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6F7FA), Color(0xFFECEFF4), Color(0xFFE6E9F0))
                )
            )
            .clickable { onTap() }
    ) {
        // Precision dot-matrix grid + diffused CMY ambient light blooms
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.45f
            val maxR = minOf(w, h) * 0.72f

            // Diffused Cyan bloom (top-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.cyan.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(cx - w * 0.28f, cy - h * 0.14f),
                    radius = maxR * 0.9f
                ),
                center = Offset(cx - w * 0.28f, cy - h * 0.14f),
                radius = maxR * 0.9f
            )
            // Diffused Magenta bloom (bottom-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.magenta.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx + w * 0.28f, cy + h * 0.18f),
                    radius = maxR * 0.85f
                ),
                center = Offset(cx + w * 0.28f, cy + h * 0.18f),
                radius = maxR * 0.85f
            )
            // Diffused Yellow bloom (top-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OffsetPoppy.Colors.yellow.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx + w * 0.22f, cy - h * 0.12f),
                    radius = maxR * 0.65f
                ),
                center = Offset(cx + w * 0.22f, cy - h * 0.12f),
                radius = maxR * 0.65f
            )

            // Subtle radial-masked dot-matrix grid
            val step = 20.dp.toPx()
            val dotR = 1.1.dp.toPx()
            var y = step / 2f
            while (y < h) {
                var x = step / 2f
                while (x < w) {
                    val dx = x - cx
                    val dy = y - cy
                    val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                    val falloff = (1f - (dist / (maxR * 0.92f))).coerceIn(0f, 1f)
                    if (falloff > 0.04f) {
                        drawCircle(
                            color = OffsetPoppy.Colors.ink.copy(alpha = 0.08f * falloff * falloff),
                            radius = dotR,
                            center = Offset(x, y)
                        )
                    }
                    x += step
                }
                y += step
            }
        }

        // Central architectural lockup (ONLY RadeKey + subtitle, zero extra text)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    alpha = p
                    translationY = (1f - p) * 28f
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(212.dp)
                    .scale(0.94f + 0.06f * p),
                contentAlignment = Alignment.Center
            ) {
                // Concentric hairline halo ring
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x9EFFFFFF), Color(0x18FFFFFF), Color.Transparent)
                            )
                        )
                        .border(1.dp, OffsetPoppy.Colors.ink.copy(alpha = 0.08f), CircleShape)
                )

                // Offset Cyan registration back plate
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .offset(x = (-10 * p).dp, y = (6 * p).dp)
                        .rotate(-6f * p)
                        .clip(RoundedCornerShape(36.dp))
                        .background(OffsetPoppy.Colors.cyan.copy(alpha = 0.22f * p))
                        .border(1.dp, OffsetPoppy.Colors.cyan.copy(alpha = 0.28f * p), RoundedCornerShape(36.dp))
                )

                // Offset Magenta registration back plate
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .offset(x = (10 * p).dp, y = (-5 * p).dp)
                        .rotate(5.5f * p)
                        .clip(RoundedCornerShape(36.dp))
                        .background(OffsetPoppy.Colors.magenta.copy(alpha = 0.16f * p))
                        .border(1.dp, OffsetPoppy.Colors.magenta.copy(alpha = 0.22f * p), RoundedCornerShape(36.dp))
                )

                // Primary elevated white squircle pedestal
                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = 28.dp,
                            shape = RoundedCornerShape(38.dp),
                            ambientColor = Color(0x2814141A),
                            spotColor = Color(0x3214141A)
                        )
                        .clip(RoundedCornerShape(38.dp))
                        .background(OffsetPoppy.Colors.card)
                        .border(1.dp, Color(0xEBFFFFFF), RoundedCornerShape(38.dp))
                        .padding(10.dp)
                ) {
                    RadeKeyLogo(size = 118.dp)
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "RadeKey",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.1).sp,
                color = OffsetPoppy.Colors.ink
            )

            // Precision CMY hairline registration rule
            Row(
                modifier = Modifier
                    .padding(top = 13.dp, bottom = 11.dp)
                    .width(44.dp)
                    .height(3.dp)
                    .clip(CircleShape)
            ) {
                Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.cyan))
                Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.magenta))
                Box(Modifier.weight(1f).fillMaxHeight().background(OffsetPoppy.Colors.yellow))
            }

            Text(
                text = subtitle,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
                color = OffsetPoppy.Colors.secondary
            )
        }

        // Minimal gliding bottom progress indicator
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 52.dp)
                .width(92.dp)
                .height(3.5.dp)
                .clip(CircleShape)
                .background(OffsetPoppy.Colors.ink.copy(alpha = 0.09f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(42.dp)
                    .offset(x = (92f * sweep).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                OffsetPoppy.Colors.ink,
                                OffsetPoppy.Colors.cyan,
                                OffsetPoppy.Colors.magenta
                            )
                        )
                    )
            )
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
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x1E14141A),
                    spotColor = Color(0x2614141A)
                )
                .clip(CircleShape)
                .background(Color(0xD1FFFFFF))
                .border(1.dp, Color(0xF5FFFFFF), CircleShape)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, backCd, tint = OffsetPoppy.Colors.ink)
        }
        Text(
            title,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.4).sp,
            color = OffsetPoppy.Colors.ink
        )
        Text(
            progress,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = OffsetPoppy.Colors.secondary
        )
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
