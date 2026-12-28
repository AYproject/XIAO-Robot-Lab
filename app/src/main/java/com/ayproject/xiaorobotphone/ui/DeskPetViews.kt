package com.ayproject.xiaorobotphone.ui

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayproject.xiaorobotphone.agent.AppLanguage
import com.ayproject.xiaorobotphone.agent.UiStrings
import com.ayproject.xiaorobotphone.theme.XiaoColors
import com.ayproject.xiaorobotphone.theme.ambientTintForHour
import kotlinx.coroutines.delay
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val POMO_FOCUS_SECONDS = 25 * 60
private const val POMO_BREAK_SECONDS = 5 * 60

/**
 * Minimalist OLED Nightstand Clock with subtle peeking eyes & time-of-day ambient tint.
 * Tap anywhere to wake back into Companion mode.
 */
@Composable
fun DeskClockScreen(
    lang: AppLanguage,
    strings: UiStrings,
    connected: Boolean,
    batteryMv: Int,
    onExit: () -> Unit
) {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(1000L)
        }
    }

    val fx = rememberInfiniteTransition(label = "clock_fx")
    val breath by fx.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(2400, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "clock_breath"
    )

    val tint = ambientTintForHour(now.hour)
    val accent = when (now.hour) {
        in 7..17 -> XiaoColors.EyeCyan
        in 18..22 -> XiaoColors.EyeAmber
        else -> XiaoColors.EyeSleep
    }
    val hourStr = String.format(Locale.US, "%02d", now.hour)
    val minStr = String.format(Locale.US, "%02d", now.minute)
    val dateFmt = remember(lang) {
        DateTimeFormatter.ofPattern("EEE · MMM d", Locale.forLanguageTag(lang.localeTag))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF010204))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onExit
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(center.x, center.y * 0.85f),
                    radius = size.maxDimension * 0.65f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle battery badge if connected
            Box(modifier = Modifier.height(28.dp), contentAlignment = Alignment.Center) {
                if (connected && batteryMv > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x16FFFFFF))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = accent.copy(alpha = 0.78f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            "${"%.1f".format(batteryMv / 1000.0)}V",
                            color = XiaoColors.TextSecondary.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Center sleepy Spark eyes + large OLED clock
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                    modifier = Modifier.alpha(breath * 0.65f)
                ) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(accent)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(34.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hourStr,
                        color = XiaoColors.TextPrimary.copy(alpha = 0.88f),
                        fontSize = 86.sp,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-2).sp
                    )
                    Text(
                        text = ":",
                        color = accent.copy(alpha = breath),
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                    Text(
                        text = minStr,
                        color = XiaoColors.TextPrimary.copy(alpha = 0.88f),
                        fontSize = 86.sp,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-2).sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = now.format(dateFmt),
                    color = XiaoColors.TextSecondary.copy(alpha = 0.72f),
                    fontSize = 15.sp,
                    letterSpacing = 1.2.sp
                )
            }

            Text(
                text = strings.tapToExit,
                color = XiaoColors.TextMuted.copy(alpha = 0.58f),
                fontSize = 12.sp,
                letterSpacing = 0.3.sp
            )
        }
    }
}

/**
 * 25/5 Pomodoro Focus Timer with circular progress arc & reactive Spark mood eyes.
 */
@Composable
fun DeskPomodoroScreen(
    strings: UiStrings,
    onPhaseComplete: (isBreakNext: Boolean) -> Unit,
    onExit: () -> Unit
) {
    var isFocus by remember { mutableStateOf(true) }
    var running by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(1) }
    var totalSeconds by remember { mutableIntStateOf(POMO_FOCUS_SECONDS) }
    var remaining by remember { mutableIntStateOf(POMO_FOCUS_SECONDS) }
    var justFinished by remember { mutableStateOf(false) }

    LaunchedEffect(running, isFocus) {
        if (!running) return@LaunchedEffect
        justFinished = false
        while (running && remaining > 0) {
            delay(1000L)
            remaining -= 1
        }
        if (running && remaining == 0) {
            running = false
            justFinished = true
            val wasFocus = isFocus
            onPhaseComplete(wasFocus)
            if (wasFocus) {
                isFocus = false
                totalSeconds = POMO_BREAK_SECONDS
                remaining = POMO_BREAK_SECONDS
            } else {
                isFocus = true
                round += 1
                totalSeconds = POMO_FOCUS_SECONDS
                remaining = POMO_FOCUS_SECONDS
            }
        }
    }

    val progress = if (totalSeconds > 0) remaining.toFloat() / totalSeconds.toFloat() else 0f
    val accent = when {
        justFinished -> XiaoColors.EyeAmber
        isFocus && remaining <= 10 && running -> XiaoColors.EyeAmber
        isFocus -> XiaoColors.EyeCyan
        else -> XiaoColors.AccentLive
    }
    val mm = remaining / 60
    val ss = remaining % 60
    val timeLabel = String.format(Locale.US, "%02d:%02d", mm, ss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(XiaoColors.BgDeep)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to accent.copy(alpha = 0.14f),
                    0.5f to Color.Transparent
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isFocus) strings.pomoFocus else strings.pomoBreak,
                        color = XiaoColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = String.format(strings.pomoRound, round),
                        color = XiaoColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(XiaoColors.CardSurface)
                        .border(1.dp, XiaoColors.GlassRimTop, CircleShape)
                        .clickable { onExit() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = XiaoColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
            }

            // Progress Ring + Spark Eyes + Countdown
            Box(
                modifier = Modifier.size(292.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 16.dp.toPx()
                    val pad = stroke / 2f + 6.dp.toPx()
                    val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                    drawArc(
                        color = Color(0x1EFFFFFF),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accent.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke + 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Compact expressive eyes reflecting focus / break / completion
                    if (!isFocus || justFinished) {
                        Canvas(modifier = Modifier.width(90.dp).height(30.dp)) {
                            drawArc(
                                color = accent,
                                startAngle = 195f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(4f, 6f),
                                size = Size(34f, 34f),
                                style = Stroke(width = 7f, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accent,
                                startAngle = 195f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(size.width - 38f, 6f),
                                size = Size(34f, 34f),
                                style = Stroke(width = 7f, cap = StrokeCap.Round)
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            repeat(2) {
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(if (running) 26.dp else 18.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent.copy(alpha = if (running) 0.95f else 0.65f))
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = timeLabel,
                        color = XiaoColors.TextPrimary,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Controls: Switch phase / Start-Pause / Reset
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(44.dp))
                    .background(XiaoColors.GlassDock)
                    .border(1.dp, XiaoColors.GlassRimTop, RoundedCornerShape(44.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(XiaoColors.CardElevated)
                        .border(1.dp, XiaoColors.GlassRimSoft, CircleShape)
                        .clickable {
                            running = false
                            justFinished = false
                            isFocus = !isFocus
                            totalSeconds = if (isFocus) POMO_FOCUS_SECONDS else POMO_BREAK_SECONDS
                            remaining = totalSeconds
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Switch phase", tint = XiaoColors.TextPrimary, modifier = Modifier.size(22.dp))
                }

                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable {
                            justFinished = false
                            running = !running
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (running) strings.pomoPause else strings.pomoStart,
                        tint = XiaoColors.TextOnLight,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(XiaoColors.CardElevated)
                        .border(1.dp, XiaoColors.GlassRimSoft, CircleShape)
                        .clickable {
                            running = false
                            justFinished = false
                            totalSeconds = if (isFocus) POMO_FOCUS_SECONDS else POMO_BREAK_SECONDS
                            remaining = totalSeconds
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = strings.pomoReset, tint = XiaoColors.TextPrimary, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
