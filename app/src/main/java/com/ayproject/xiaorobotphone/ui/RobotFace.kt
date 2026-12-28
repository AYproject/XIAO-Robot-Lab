package com.ayproject.xiaorobotphone.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayproject.xiaorobotphone.agent.AppLanguage
import com.ayproject.xiaorobotphone.theme.RobotMood
import com.ayproject.xiaorobotphone.theme.XiaoColors
import com.ayproject.xiaorobotphone.theme.eyeColorFor
import com.ayproject.xiaorobotphone.theme.moodLabelFor
import com.ayproject.xiaorobotphone.theme.secondaryAuraFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Flagship Portrait OLED Companion Face inspired by LOOI, EMO, Loona & ChatGPT Voice Mode:
 * - Dual-tone breathing ambient aura matching emotional state
 * - Multi-layer sculptural glowing eyes (iris bloom + crescent glint + pinpoint sparkle)
 * - Rising sleep z-Z particles, orbiting thinking arc, 7-bar liquid speaking equalizer
 * - Interactive tap-to-pet haptic bounce + happy blink delight
 * - 100% text-free stage inside live voice call mode
 */
@Composable
fun RobotFace(
    mood: RobotMood,
    subtitle: String = "",
    replyText: String = "",
    voiceStage: Boolean = false,
    externalFaceActive: Boolean = false,
    externalGazeX: Double = 0.0,
    externalGazeY: Double = 0.0,
    isEn: Boolean = false,
    appLanguage: AppLanguage = if (isEn) AppLanguage.EN else AppLanguage.ZH,
    onPet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var blinkClosed by remember { mutableStateOf(false) }
    var petHappy by remember { mutableStateOf(false) }
    var petScale by remember { mutableFloatStateOf(1f) }
    var lookX by remember { mutableFloatStateOf(0f) }
    var lookY by remember { mutableFloatStateOf(0f) }
    var headTilt by remember { mutableFloatStateOf(0f) }

    val transition = rememberInfiniteTransition(label = "xiao_face_fx")
    val breathT by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val driftT by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )
    val sleepPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sleep"
    )
    val orbitDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    // Natural randomized blinking with occasional cute double-blink
    LaunchedEffect(mood) {
        while (true) {
            delay(2800L + Random.nextLong(2600L))
            if (mood == RobotMood.STOPPED || mood == RobotMood.WAVING ||
                mood == RobotMood.DONE || mood == RobotMood.DANCING ||
                mood == RobotMood.EXCITED || mood == RobotMood.OFFLINE
            ) continue
            blinkClosed = true
            delay(150)
            blinkClosed = false
            if (Random.nextFloat() < 0.24f) {
                delay(165)
                blinkClosed = true
                delay(130)
                blinkClosed = false
            }
        }
    }

    // Calm organic gaze wandering with real rests
    LaunchedEffect(mood) {
        var idx = 0
        while (true) {
            val nextDelay = when (mood) {
                RobotMood.IDLE -> {
                    val r = Random.nextFloat()
                    when {
                        r < 0.45f -> { lookX = 0f; lookY = 0f; headTilt = 0f }
                        r < 0.72f -> { lookX = 12f; lookY = -3f; headTilt = 2.2f }
                        else -> { lookX = -12f; lookY = 2f; headTilt = -2.2f }
                    }
                    2600L + Random.nextLong(1900L)
                }
                RobotMood.LISTENING -> {
                    lookX = if (lookX == 0f) 3.5f else if (lookX > 0f) -3.5f else 0f
                    lookY = -3f
                    headTilt = if (headTilt > 0f) -2f else 2f
                    2600L + Random.nextLong(1200L)
                }
                RobotMood.THINKING -> {
                    val ptsX = floatArrayOf(-11f, 0f, 12f, 9f, -7f)
                    val ptsY = floatArrayOf(-11f, -15f, -10f, -6f, -9f)
                    lookX = ptsX[idx % ptsX.size]
                    lookY = ptsY[idx % ptsY.size]
                    headTilt = if (idx % 2 == 0) -3.2f else 2.4f
                    idx++
                    1650L
                }
                RobotMood.SPEAKING -> {
                    lookX = 0f; lookY = -2f; headTilt = if (headTilt == 0f) 1.6f else 0f
                    1850L
                }
                RobotMood.DANCING -> {
                    lookX = if (lookX >= 0f) -10f else 10f
                    lookY = if (lookY >= 0f) -6f else 4f
                    headTilt = if (headTilt >= 0f) -5.5f else 5.5f
                    480L
                }
                RobotMood.MOVING -> {
                    lookX = 0f; lookY = -5f; headTilt = if (headTilt >= 0f) -2.4f else 2.4f
                    1150L
                }
                RobotMood.SHY -> {
                    lookX = -14f; lookY = 7f; headTilt = -5f
                    2600L
                }
                RobotMood.CURIOUS -> {
                    lookX = if (lookX >= 0f) -13f else 13f
                    lookY = -5f
                    headTilt = if (headTilt >= 0f) -7.5f else 7.5f
                    1750L
                }
                RobotMood.OOPS -> {
                    lookX = -6f; lookY = 4f; headTilt = -4f
                    2400L
                }
                else -> {
                    lookX = 0f; lookY = 0f; headTilt = 0f
                    2000L
                }
            }
            delay(nextDelay)
        }
    }

    val effectiveMood = if (petHappy && mood != RobotMood.STOPPED) RobotMood.EXCITED else mood
    val color = eyeColorFor(effectiveMood)
    val aura2 = secondaryAuraFor(effectiveMood)

    val breathY = when (effectiveMood) {
        RobotMood.OFFLINE -> 5f - breathT * 10f
        RobotMood.DANCING, RobotMood.EXCITED -> 5f - breathT * 13f
        else -> 3.5f - breathT * 8f
    }
    val breathScale = when (effectiveMood) {
        RobotMood.OFFLINE -> 0.95f + breathT * 0.08f
        RobotMood.DANCING, RobotMood.EXCITED -> 0.96f + breathT * 0.12f
        else -> 0.96f + breathT * 0.09f
    }

    val useExternal = externalFaceActive &&
        (effectiveMood == RobotMood.IDLE || effectiveMood == RobotMood.LISTENING || effectiveMood == RobotMood.SPEAKING)
    val targetX = if (useExternal) (externalGazeX * 28.0).toFloat() else lookX
    val targetY = if (useExternal) (externalGazeY * 18.0).toFloat() else lookY
    val targetTilt = if (externalFaceActive && (effectiveMood == RobotMood.IDLE || effectiveMood == RobotMood.LISTENING)) {
        (externalGazeX * 6.5).toFloat()
    } else headTilt

    val animX by animateFloatAsState(targetX, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow), label = "gx")
    val animY by animateFloatAsState(targetY, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow), label = "gy")
    val animTilt by animateFloatAsState(targetTilt, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow), label = "tilt")
    val animPetScale by animateFloatAsState(petScale, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "pet")
    val stageScale by animateFloatAsState(
        if (voiceStage) 1.16f else 1f,
        spring(Spring.DampingRatioNoBouncy, Spring.StiffnessLow),
        label = "scale"
    )

    val isHappyArc = effectiveMood == RobotMood.WAVING || effectiveMood == RobotMood.DONE ||
        effectiveMood == RobotMood.READY_PLAN || effectiveMood == RobotMood.DANCING || effectiveMood == RobotMood.EXCITED
    val showBlush = isHappyArc || effectiveMood == RobotMood.IDLE || effectiveMood == RobotMood.LISTENING ||
        effectiveMood == RobotMood.SPEAKING || effectiveMood == RobotMood.SHY

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (voiceStage) 300.dp else 258.dp)
                .scale(stageScale)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPet?.invoke()
                    scope.launch {
                        petScale = 1.09f
                        petHappy = true
                        delay(160)
                        petScale = 0.97f
                        delay(140)
                        petScale = 1f
                        delay(850)
                        petHappy = false
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Dual-tone atmospheric glow sphere (Apple Intelligence / ChatGPT inspired)
            Canvas(
                modifier = Modifier
                    .size(if (voiceStage) 370.dp else 330.dp)
                    .scale(breathScale)
            ) {
                val offset1 = Offset(center.x - size.width * (0.10f - driftT * 0.20f), center.y - 18f)
                val offset2 = Offset(center.x + size.width * (0.12f - driftT * 0.22f), center.y + 36f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = if (effectiveMood == RobotMood.OFFLINE) 0.16f else 0.24f), Color.Transparent),
                        center = offset1,
                        radius = size.minDimension * 0.44f
                    ),
                    center = offset1,
                    radius = size.minDimension * 0.44f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(aura2.copy(alpha = if (effectiveMood == RobotMood.OFFLINE) 0.10f else 0.18f), Color.Transparent),
                        center = offset2,
                        radius = size.minDimension * 0.42f
                    ),
                    center = offset2,
                    radius = size.minDimension * 0.42f
                )
                // Listening outer ripple ring
                if (effectiveMood == RobotMood.LISTENING) {
                    val r1 = size.minDimension * (0.34f + sleepPhase * 0.14f)
                    drawCircle(
                        color = XiaoColors.EyeAmber.copy(alpha = (1f - sleepPhase) * 0.26f),
                        radius = r1,
                        center = center,
                        style = Stroke(width = 2.5f)
                    )
                }
                // Thinking subtle orbital arc
                if (effectiveMood == RobotMood.THINKING) {
                    val arcSize = size.minDimension * 0.80f
                    drawArc(
                        brush = Brush.sweepGradient(
                            0f to Color.Transparent,
                            0.6f to XiaoColors.EyeThink.copy(alpha = 0.0f),
                            1f to XiaoColors.EyeThink.copy(alpha = 0.55f)
                        ),
                        startAngle = orbitDeg,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset((size.width - arcSize) * 0.5f, (size.height - arcSize) * 0.5f),
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )
                }
            }

            // Floating rising sleep Z particles
            if (effectiveMood == RobotMood.OFFLINE) {
                SleepParticle("z", 0f, sleepPhase, Modifier.offset(x = 112.dp, y = (-52).dp), 14.sp)
                SleepParticle("Z", 0.5f, sleepPhase, Modifier.offset(x = 132.dp, y = (-78).dp), 19.sp)
            }

            // Expressive sculptural face
            Column(
                modifier = Modifier
                    .scale(animPetScale)
                    .offset(x = animX.dp, y = (animY + breathY).dp)
                    .rotate(animTilt),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(38.dp)) {
                    SculptedEye(effectiveMood, color, isLeft = true, isHappyArc = isHappyArc, blinkClosed = blinkClosed)
                    SculptedEye(effectiveMood, color, isLeft = false, isHappyArc = isHappyArc, blinkClosed = blinkClosed)
                }

                Row(
                    modifier = Modifier
                        .width(268.dp)
                        .height(if (effectiveMood == RobotMood.LISTENING) 56.dp else 36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BlushGlow(visible = showBlush, dancing = effectiveMood == RobotMood.DANCING)
                    MouthVisualizer(mood = effectiveMood, color = color, breathT = breathT, wavePhase = wavePhase)
                    BlushGlow(visible = showBlush, dancing = effectiveMood == RobotMood.DANCING)
                }
            }
        }

        // Pure visual emotion in live voice call mode: ZERO text labels!
        if (!voiceStage) {
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedContent(
                targetState = Pair(replyText, moodLabelFor(effectiveMood, appLanguage)),
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))) togetherWith
                        fadeOut(tween(180))
                },
                label = "caption"
            ) { (reply, label) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (reply.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 28.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(XiaoColors.CardSurface)
                                .border(1.dp, XiaoColors.GlassRimTop, RoundedCornerShape(22.dp))
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = reply,
                                color = XiaoColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 22.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        if (label.isNotEmpty()) {
                            Text(
                                text = label,
                                color = XiaoColors.TextPrimary,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                        if (subtitle.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = subtitle,
                                color = XiaoColors.TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepParticle(
    text: String,
    phaseOffset: Float,
    rawPhase: Float,
    modifier: Modifier,
    size: androidx.compose.ui.unit.TextUnit
) {
    val p = (rawPhase + phaseOffset) % 1f
    val alpha = when {
        p < 0.2f -> (p / 0.2f) * 0.72f
        p > 0.75f -> ((1f - p) / 0.25f) * 0.72f
        else -> 0.72f
    }
    Text(
        text = text,
        color = XiaoColors.EyeSleep,
        fontSize = size,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .offset(y = (-(p * 34f)).dp, x = (sin(p * PI * 2).toFloat() * 5f).dp)
            .alpha(alpha)
    )
}

@Composable
private fun BlushGlow(visible: Boolean, dancing: Boolean) {
    if (visible) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (dancing) Color(0x66FF6B9E) else Color(0x3EFF82AE),
                            Color.Transparent
                        )
                    )
                )
        )
    } else {
        Spacer(modifier = Modifier.width(38.dp).height(14.dp))
    }
}

@Composable
private fun SculptedEye(
    mood: RobotMood,
    color: Color,
    isLeft: Boolean,
    isHappyArc: Boolean,
    blinkClosed: Boolean
) {
    if (isHappyArc) {
        Canvas(modifier = Modifier.width(114.dp).height(118.dp)) {
            drawArc(
                color = color.copy(alpha = 0.24f),
                startAngle = 194f,
                sweepAngle = 152f,
                useCenter = false,
                topLeft = Offset(10f, size.height * 0.28f),
                size = Size(size.width - 20f, size.height * 0.74f),
                style = Stroke(width = 40f, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = 194f,
                sweepAngle = 152f,
                useCenter = false,
                topLeft = Offset(10f, size.height * 0.28f),
                size = Size(size.width - 20f, size.height * 0.74f),
                style = Stroke(width = 24f, cap = StrokeCap.Round)
            )
            // Soft inner specular arc highlight
            drawArc(
                color = Color.White.copy(alpha = 0.55f),
                startAngle = 212f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(18f, size.height * 0.26f),
                size = Size(size.width - 36f, size.height * 0.68f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }
        return
    }

    val targetW = when (mood) {
        RobotMood.LISTENING -> 104.dp
        RobotMood.OFFLINE -> 94.dp
        RobotMood.THINKING -> if (isLeft) 92.dp else 102.dp
        RobotMood.CURIOUS -> if (isLeft) 92.dp else 106.dp
        RobotMood.SHY -> 92.dp
        RobotMood.OOPS -> if (isLeft) 98.dp else 90.dp
        else -> 100.dp
    }
    val targetH = if (blinkClosed) 12.dp else when (mood) {
        RobotMood.OFFLINE -> 20.dp
        RobotMood.STOPPED -> 24.dp
        RobotMood.ERROR -> 66.dp
        RobotMood.OOPS -> if (isLeft) 86.dp else 64.dp
        RobotMood.LISTENING -> 120.dp
        RobotMood.SPEAKING -> 114.dp
        RobotMood.THINKING -> if (isLeft) 84.dp else 106.dp
        RobotMood.CURIOUS -> if (isLeft) 88.dp else 116.dp
        RobotMood.SHY -> 78.dp
        RobotMood.MOVING -> 88.dp
        else -> 114.dp
    }
    val animW by animateDpAsState(targetW, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow), label = "ew")
    val animH by animateDpAsState(targetH, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow), label = "eh")
    val eyeRotate = when (mood) {
        RobotMood.STOPPED -> if (isLeft) 9f else -9f
        RobotMood.ERROR -> if (isLeft) -11f else 11f
        RobotMood.THINKING -> if (isLeft) -4f else 3f
        RobotMood.CURIOUS -> if (isLeft) 6f else -5f
        RobotMood.SHY -> if (isLeft) -8f else 8f
        RobotMood.OOPS -> if (isLeft) -6f else 7f
        RobotMood.MOVING -> if (isLeft) 3f else -3f
        else -> 0f
    }
    val radius = when (mood) {
        RobotMood.STOPPED, RobotMood.OFFLINE -> 14.dp
        RobotMood.SHY -> 32.dp
        else -> 38.dp
    }

    Box(
        modifier = Modifier
            .width(114.dp)
            .height(134.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer luminous bloom
        Box(
            modifier = Modifier
                .width(animW + 14.dp)
                .height(animH + 14.dp)
                .rotate(eyeRotate)
                .clip(RoundedCornerShape(radius + 6.dp))
                .background(color.copy(alpha = if (mood == RobotMood.OFFLINE) 0.14f else 0.22f))
        )
        // Main eye body with inner luminance gradient (NO black eyebrow mask!)
        Box(
            modifier = Modifier
                .width(animW)
                .height(animH)
                .rotate(eyeRotate)
                .clip(RoundedCornerShape(radius))
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.96f),
                        0.28f to color,
                        1f to color.copy(alpha = 0.88f)
                    )
                )
        )
        // Primary crescent glint & micro starlight sparkle
        if (!blinkClosed && mood != RobotMood.STOPPED && mood != RobotMood.OFFLINE) {
            Box(
                modifier = Modifier
                    .offset(x = (-20).dp, y = -(animH * 0.20f))
                    .rotate(-18f)
                    .width(17.dp)
                    .height(25.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.44f))
            )
            Box(
                modifier = Modifier
                    .offset(x = (-5).dp, y = -(animH * 0.06f))
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.58f))
            )
        }
    }
}

@Composable
private fun MouthVisualizer(mood: RobotMood, color: Color, breathT: Float, wavePhase: Float) {
    fun sinVal(offset: Float, minV: Float, maxV: Float): Float {
        val t = (sin((wavePhase + offset).toDouble()).toFloat() + 1f) * 0.5f
        return minV + t * (maxV - minV)
    }

    when (mood) {
        RobotMood.LISTENING -> {
            Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .scale(0.84f + breathT * 0.42f)
                        .alpha(0.88f - breathT * 0.54f)
                        .clip(CircleShape)
                        .background(XiaoColors.EyeAmber.copy(alpha = 0.18f))
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .scale(0.94f + breathT * 0.18f)
                        .clip(CircleShape)
                        .background(XiaoColors.EyeAmber.copy(alpha = 0.28f))
                )
                Icon(
                    imageVector = Icons.Rounded.Hearing,
                    contentDescription = "Listening",
                    tint = XiaoColors.EyeAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        RobotMood.THINKING -> {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(0f, 1.05f, 2.1f).forEach { ph ->
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .scale(0.82f + sinVal(ph, 0f, 0.36f))
                            .alpha(sinVal(ph, 0.30f, 1.0f))
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
        RobotMood.SPEAKING -> {
            // 7-bar Apple Siri / ChatGPT liquid voice equalizer
            Row(
                modifier = Modifier.height(36.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val mins = listOf(7f, 10f, 12f, 14f, 12f, 10f, 7f)
                val maxs = listOf(16f, 24f, 30f, 35f, 30f, 24f, 16f)
                mins.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .width(4.5.dp)
                            .height(sinVal(i * 0.72f, mins[i], maxs[i]).dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                    )
                }
            }
        }
        RobotMood.MOVING -> {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(14.dp to 0f, 20.dp to 1.0f, 14.dp to 2.0f).forEach { (w, ph) ->
                    Box(
                        modifier = Modifier
                            .width(w)
                            .height(5.dp)
                            .alpha(sinVal(ph, 0.25f, 0.96f))
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                    )
                }
            }
        }
        RobotMood.WAVING, RobotMood.DONE, RobotMood.READY_PLAN, RobotMood.DANCING, RobotMood.EXCITED -> {
            Canvas(modifier = Modifier.width(38.dp).height(18.dp)) {
                drawArc(
                    color = color.copy(alpha = 0.92f),
                    startAngle = 12f,
                    sweepAngle = 156f,
                    useCenter = false,
                    topLeft = Offset(2f, -6f),
                    size = Size(size.width - 4f, size.height + 4f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }
        }
        RobotMood.OFFLINE -> {
            Canvas(modifier = Modifier.width(26.dp).height(6.dp)) {
                drawRoundRect(
                    color = XiaoColors.EyeSleep.copy(alpha = 0.35f + breathT * 0.20f),
                    cornerRadius = CornerRadius(3f, 3f),
                    size = size
                )
            }
        }
        else -> {
            Canvas(modifier = Modifier.width(26.dp).height(6.dp)) {
                drawRoundRect(
                    color = color.copy(alpha = 0.36f),
                    cornerRadius = CornerRadius(3f, 3f),
                    size = size
                )
            }
        }
    }
}
