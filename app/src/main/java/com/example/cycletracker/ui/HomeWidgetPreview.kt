package com.example.cycletracker.ui

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.PathMeasure as AndroidPathMeasure
import android.graphics.RectF
import android.graphics.SweepGradient
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.cycletracker.domain.CycleModel
import com.example.cycletracker.domain.DayClassification
import com.example.cycletracker.domain.FertilityStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val CardCornerShape = RoundedCornerShape(24.dp)
private val PillShape = RoundedCornerShape(50)

private val DarkCardBgBrush = Brush.linearGradient(
    colors = listOf(CyclePalette.ObsidianStart, CyclePalette.ObsidianMid, CyclePalette.ObsidianEnd)
)
private val LightCardBgBrush = Brush.linearGradient(
    colors = listOf(CyclePalette.HeroLightStart, CyclePalette.HeroLightMid, CyclePalette.HeroLightEnd)
)
private val DarkCardSheenBrush = Brush.verticalGradient(
    colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent)
)
private val LightCardSheenBrush = Brush.verticalGradient(
    colors = listOf(Color.White.copy(alpha = 0.70f), Color.Transparent)
)
private val DarkCardBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.16f),
        Color.White.copy(alpha = 0.04f)
    )
)
private val LightCardBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.90f),
        Color(0xFFCBD5E1).copy(alpha = 0.35f)
    )
)
private val GravityDescentEasing = CubicBezierEasing(0.32f, 0f, 0.85f, 0.36f)
private val ZeroFloatProvider: () -> Float = { 0f }

private val HeroCountStyle = TextStyle(
    fontFamily = MayaFontFamily,
    fontSize = 46.sp,
    fontWeight = FontWeight.ExtraBold,
    lineHeight = 46.sp,
    letterSpacing = (-0.04).em,
    fontFeatureSettings = "tnum"
)
private val HeroFooterStyle = TextStyle(
    fontFamily = MayaFontFamily,
    fontSize = 11.5.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)

private data class HeroPhaseTokens(
    val statusText: String,
    val wavePrimary: Color,
    val waveSecondary: Color,
    val pillAccentDark: Color,
    val pillAccentLight: Color
)

/**
 * Dominant crimson-rose overlapping twin-petal heart brand mark with a "1 + 1 = 3"
 * luminous center intersection bloom, matching the adaptive launcher icon.
 */
@Composable
internal fun MayaLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.52f)

            val auraBrush = Brush.radialGradient(
                colors = listOf(
                    Color(0x55FF7597),
                    Color(0x22E879F9),
                    Color.Transparent
                ),
                center = center,
                radius = size.minDimension * 0.55f
            )

            // Scaled cleanly from the 108x108 icon viewport into [0..w] x [0..h]
            val sx = w / 68f
            val sy = h / 68f
            fun px(v: Float) = (v - 20f) * sx
            fun py(v: Float) = (v - 20f) * sy

            val leftPetal = Path().apply {
                moveTo(px(54f), py(79f))
                cubicTo(px(41f), py(72f), px(28f), py(60f), px(28f), py(46.5f))
                cubicTo(px(28f), py(36f), px(36f), py(29.5f), px(45f), py(30.5f))
                cubicTo(px(55f), py(31.6f), px(62f), py(40.5f), px(62f), py(53.5f))
                cubicTo(px(62f), py(64.5f), px(58.5f), py(73.5f), px(54f), py(79f))
                close()
            }
            val rightPetal = Path().apply {
                moveTo(px(54f), py(79f))
                cubicTo(px(67f), py(72f), px(80f), py(60f), px(80f), py(46.5f))
                cubicTo(px(80f), py(36f), px(72f), py(29.5f), px(63f), py(30.5f))
                cubicTo(px(53f), py(31.6f), px(46f), py(40.5f), px(46f), py(53.5f))
                cubicTo(px(46f), py(64.5f), px(49.5f), py(73.5f), px(54f), py(79f))
                close()
            }
            val centerLens = Path().apply {
                moveTo(px(54f), py(37.8f))
                cubicTo(px(59.2f), py(42.5f), px(62f), py(48.2f), px(62f), py(53.8f))
                cubicTo(px(62f), py(64.2f), px(58.5f), py(73.2f), px(54f), py(79f))
                cubicTo(px(49.5f), py(73.2f), px(46f), py(64.2f), px(46f), py(53.8f))
                cubicTo(px(46f), py(48.2f), px(48.8f), py(42.5f), px(54f), py(37.8f))
                close()
            }

            val leftBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7597), Color(0xFFFF4D6D), CyclePalette.RedPeriod),
                start = Offset(px(30f), py(30f)),
                end = Offset(px(60f), py(78f))
            )
            val rightBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF8FA3), Color(0xFFF43F5E), Color(0xFFBE123C)),
                start = Offset(px(78f), py(30f)),
                end = Offset(px(48f), py(78f))
            )
            val lensBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFBEA8), Color(0xFFFF85B3), Color(0xFFD946EF)),
                startY = py(38f),
                endY = py(79f)
            )

            onDrawBehind {
                drawCircle(brush = auraBrush, radius = size.minDimension * 0.55f, center = center)
                drawPath(path = leftPetal, brush = leftBrush, alpha = 0.92f)
                drawPath(path = rightPetal, brush = rightBrush, alpha = 0.88f)
                drawPath(path = centerLens, brush = lensBrush)
            }
        }
    )
}

private fun heroPhaseFor(info: DayClassification): HeroPhaseTokens = when {
    info.isLoggedPeriod -> HeroPhaseTokens(
        statusText = "Period",
        wavePrimary = CyclePalette.RedPeriod,
        waveSecondary = CyclePalette.RedLuminous,
        pillAccentDark = Color(CyclePalette.ARGB_WIDGET_TEXT_PERIOD),
        pillAccentLight = Color(CyclePalette.ARGB_LIGHT_ACCENT_PERIOD)
    )
    info.isPredictedPeriod -> HeroPhaseTokens(
        statusText = "Likely Period",
        wavePrimary = CyclePalette.RedLuminous,
        waveSecondary = CyclePalette.MagentaGlow,
        pillAccentDark = Color(CyclePalette.ARGB_WIDGET_TEXT_LIKELY),
        pillAccentLight = Color(CyclePalette.ARGB_LIGHT_ACCENT_LIKELY)
    )
    info.fertility == FertilityStatus.FERTILE -> HeroPhaseTokens(
        statusText = "Fertile",
        wavePrimary = CyclePalette.GreenBright,
        waveSecondary = CyclePalette.GreenMintGlow,
        pillAccentDark = CyclePalette.GreenLuminous,
        pillAccentLight = Color(CyclePalette.ARGB_LIGHT_ACCENT_FERTILE)
    )
    info.fertility == FertilityStatus.COULD_BE_FERTILE -> HeroPhaseTokens(
        statusText = "Could Be Fertile",
        wavePrimary = CyclePalette.YellowCouldBe,
        waveSecondary = CyclePalette.YellowLuminous,
        pillAccentDark = Color(0xFFFCD34D),
        pillAccentLight = Color(CyclePalette.ARGB_LIGHT_ACCENT_COULD_BE)
    )
    else -> HeroPhaseTokens(
        statusText = "Not Fertile",
        wavePrimary = CyclePalette.BlueNotFertile,
        waveSecondary = CyclePalette.BlueLuminous,
        pillAccentDark = CyclePalette.BlueLuminous,
        pillAccentLight = Color(CyclePalette.ARGB_LIGHT_ACCENT_NOT_FERTILE)
    )
}

@Composable
internal fun HomeWidgetPreviewCard(
    todayInfo: DayClassification,
    midStageTransition: CyclePalette.MidStageTransition?,
    hasData: Boolean,
    periodStarts: List<LocalDate>,
    model: CycleModel,
    periodLength: Int,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val todayPhase = heroPhaseFor(todayInfo)

    val wavePrimary: Color
    val waveSecondary: Color
    val pillAccent: Color
    if (midStageTransition != null) {
        val partnerPhase = heroPhaseFor(midStageTransition.partnerInfo)
        wavePrimary = remember(todayPhase, partnerPhase) {
            Color(CyclePalette.blendArgb(todayPhase.wavePrimary.toArgb(), partnerPhase.wavePrimary.toArgb(), 0.5f))
        }
        waveSecondary = remember(todayPhase, partnerPhase) {
            Color(CyclePalette.blendArgb(todayPhase.waveSecondary.toArgb(), partnerPhase.waveSecondary.toArgb(), 0.5f))
        }
        pillAccent = remember(todayPhase, partnerPhase, isDark) {
            val a = if (isDark) todayPhase.pillAccentDark else todayPhase.pillAccentLight
            val b = if (isDark) partnerPhase.pillAccentDark else partnerPhase.pillAccentLight
            Color(CyclePalette.blendArgb(a.toArgb(), b.toArgb(), 0.5f))
        }
    } else {
        wavePrimary = todayPhase.wavePrimary
        waveSecondary = todayPhase.waveSecondary
        pillAccent = if (isDark) todayPhase.pillAccentDark else todayPhase.pillAccentLight
    }

    val primaryTextColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryTextColor = if (isDark) Color(0xFFD1D9E6) else Color(0xFF334155)
    val footerTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val pillBgColor = if (isDark) pillAccent.copy(alpha = 0.18f) else pillAccent.copy(alpha = 0.13f)

    val cardBgBrush = if (isDark) DarkCardBgBrush else LightCardBgBrush
    val cardSheenBrush = if (isDark) DarkCardSheenBrush else LightCardSheenBrush
    val cardBorderBrush = if (isDark) DarkCardBorderBrush else LightCardBorderBrush

    val cycleColors = remember(hasData, periodStarts, model, periodLength) {
        if (hasData && periodStarts.isNotEmpty()) {
            CyclePalette.computeCycleDayArgbColors(periodStarts, model, periodLength)
        } else {
            IntArray(0)
        }
    }

    val ringBackingColor = MaterialTheme.colorScheme.background
    val reducedMotion = rememberReducedMotion()

    // Adaptive prediction "thinking -> settled" perimeter sweep whenever logged history updates
    val recalculationSweep = remember { Animatable(0f) }
    var lastObservedStarts by remember { mutableStateOf(periodStarts) }
    LaunchedEffect(periodStarts, reducedMotion) {
        if (periodStarts != lastObservedStarts) {
            lastObservedStarts = periodStarts
            if (!reducedMotion && periodStarts.isNotEmpty()) {
                recalculationSweep.snapTo(0.01f)
                recalculationSweep.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
                )
                recalculationSweep.snapTo(0f)
            }
        }
    }

    val isPeriodWave = todayInfo.isAnyPeriod
    val isFertileWave = !isPeriodWave && todayInfo.fertility == FertilityStatus.FERTILE
    val isNotFertileWave = !isPeriodWave && todayInfo.fertility == FertilityStatus.NOT_FERTILE
    val primaryDurationMs = when {
        isNotFertileWave -> 6200
        isFertileWave -> 3800
        else -> 4600
    }
    val secondaryDurationMs = (primaryDurationMs * 1.9f).toInt()
    val waveAmpDp = when {
        isFertileWave -> 14.dp
        isNotFertileWave -> 7.dp
        else -> 10.dp
    }

    val primaryPhaseProvider: () -> Float
    val secondaryPhaseProvider: () -> Float
    if (reducedMotion) {
        primaryPhaseProvider = ZeroFloatProvider
        secondaryPhaseProvider = ZeroFloatProvider
    } else {
        val waveTransition = rememberInfiniteTransition(label = "cycleTide")
        val primaryPhaseState = waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = primaryDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "primaryWavePhase"
        )
        val secondaryPhaseState = waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = secondaryDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "secondaryWavePhase"
        )
        primaryPhaseProvider = remember(primaryPhaseState) { { primaryPhaseState.value } }
        secondaryPhaseProvider = remember(secondaryPhaseState) { { secondaryPhaseState.value } }
    }

    val jumpScope = rememberCoroutineScope()
    val jumpOffsetFraction = remember { Animatable(0f) }
    val landingSplash = remember { Animatable(0f) }
    var jumpJob by remember { mutableStateOf<Job?>(null) }

    // Normalized height [0f..1f] of the floating wave crest dot at x = 0.78 * width.
    // Read only inside draw lambdas so animation frames don't trigger recomposition.
    val dotGlowLevel: () -> Float = remember(
        reducedMotion,
        primaryPhaseProvider,
        secondaryPhaseProvider,
        jumpOffsetFraction
    ) {
        val dotAngle1 = (2.0 * PI * (0.78 / 0.72)).toFloat()
        val dotAngle2 = (2.0 * PI * (0.78 / 1.44)).toFloat()
        val provider: () -> Float = if (reducedMotion) {
            { 0.4f }
        } else {
            {
                val s = sin((dotAngle1 + primaryPhaseProvider()).toDouble()).toFloat()
                val c = cos((dotAngle2 - secondaryPhaseProvider()).toDouble()).toFloat()
                val rawNorm = (s + 0.45f * c) / 1.45f
                val waveHeight = ((1f - rawNorm) * 0.5f).coerceIn(0f, 1f)
                (waveHeight + jumpOffsetFraction.value * 0.65f).coerceIn(0f, 1f)
            }
        }
        provider
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (reducedMotion) return@clickable
                jumpJob?.cancel()
                jumpJob = jumpScope.launch {
                    landingSplash.snapTo(0f)
                    // Launch or boost smoothly from current airborne height
                    jumpOffsetFraction.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 320,
                            easing = FastOutSlowInEasing
                        )
                    )
                    jumpOffsetFraction.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = 340,
                            easing = GravityDescentEasing
                        )
                    )
                    landingSplash.snapTo(0.01f)
                    landingSplash.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 420,
                            easing = FastOutSlowInEasing
                        )
                    )
                    landingSplash.snapTo(0f)
                }
            }
    ) {
        val glowBlur = (maxWidth * 0.042f).coerceAtMost(15.dp)

        // 1. Pre-rendered hue-shifted ambient glow behind the card — computed ONCE per
        //    (size, cycleColors) into a padded offscreen Bitmap for 60-120 fps GPU quad blits.
        if (cycleColors.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        if (w <= 0f || h <= 0f) {
                            return@drawWithCache onDrawBehind {}
                        }
                        val blurPx = glowBlur.toPx().coerceAtLeast(1f)
                        val r = 28.dp.toPx().coerceAtMost(size.minDimension / 2f)
                        val bitmapScale = if (blurPx >= 12f) 0.5f else 1f
                        val padPx = ceil(blurPx * 2.5f + 4f)
                        val bmpW = max(1, ceil((w + padPx * 2f) * bitmapScale).toInt())
                        val bmpH = max(1, ceil((h + padPx * 2f) * bitmapScale).toInt())
                        val glowBitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                        val offCanvas = AndroidCanvas(glowBitmap)
                        offCanvas.scale(bitmapScale, bitmapScale)
                        offCanvas.translate(padPx, padPx)
                        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.FILL
                            shader = cycleRingSweepShader(size, cycleColors)
                            maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                        }
                        offCanvas.drawRoundRect(0f, 0f, w, h, r, r, glowPaint)

                        val dstRect = RectF(-padPx, -padPx, w + padPx, h + padPx)
                        val blitPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                        val minAlpha = if (isDark) 0.18f else 0.10f
                        val maxAlpha = if (isDark) 0.78f else 0.42f

                        onDrawBehind {
                            val b = dotGlowLevel()
                            val sx = lerpFloat(0.975f, 1.022f, b)
                            val sy = lerpFloat(0.975f, 1.072f, b)
                            val a = lerpFloat(minAlpha, maxAlpha, b)
                            blitPaint.alpha = (a * 255f).toInt().coerceIn(0, 255)
                            scale(scaleX = sx, scaleY = sy, pivot = center) {
                                drawIntoCanvas { canvas ->
                                    canvas.nativeCanvas.drawBitmap(glowBitmap, null, dstRect, blitPaint)
                                }
                            }
                        }
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .clip(CardCornerShape)
                .background(cardBgBrush)
                .drawWithCache {
                    // Subtle phase-tinted internal energy aura anchored near the bottom-right tide
                    val auraCenter = Offset(size.width * 0.78f, size.height * 0.72f)
                    val auraRadius = size.width * 0.72f
                    val auraBrush = Brush.radialGradient(
                        colors = listOf(
                            waveSecondary.copy(alpha = if (isDark) 0.22f else 0.14f),
                            wavePrimary.copy(alpha = if (isDark) 0.10f else 0.06f),
                            Color.Transparent
                        ),
                        center = auraCenter,
                        radius = auraRadius.coerceAtLeast(1f)
                    )
                    onDrawBehind {
                        drawRect(brush = auraBrush)
                    }
                }
                .background(cardSheenBrush)
                .border(
                    width = 1.dp,
                    brush = cardBorderBrush,
                    shape = CardCornerShape
                )
        ) {
            FlowingCycleTideOverlay(
                ampDp = waveAmpDp,
                wavePrimary = wavePrimary,
                waveSecondary = waveSecondary,
                isDark = isDark,
                primaryPhase = primaryPhaseProvider,
                secondaryPhase = secondaryPhaseProvider,
                jumpHeightFraction = { jumpOffsetFraction.value },
                landingSplash = { landingSplash.value },
                modifier = Modifier.matchParentSize()
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                val displayStatus = if (hasData && todayInfo.daysLate > 0) "Period Late" else todayPhase.statusText
                Surface(
                    color = pillBgColor,
                    shape = PillShape
                ) {
                    Text(
                        text = displayStatus,
                        color = pillAccent,
                        fontFamily = MayaFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.02.em,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.5.dp)
                    )
                }

                Spacer(Modifier.height(7.dp))

                val displayCount = when {
                    !hasData -> null
                    todayInfo.daysLate > 0 -> todayInfo.daysLate
                    else -> todayInfo.daysToNextPeriod
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = displayCount?.toString() ?: "--",
                        color = primaryTextColor,
                        style = HeroCountStyle
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (displayCount == 1) "day" else "days",
                        color = secondaryTextColor,
                        fontFamily = MayaFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.015).em,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                Text(
                    text = when {
                        !hasData -> "Log your last period start to begin"
                        todayInfo.daysLate > 0 -> "late"
                        todayInfo.daysToNextPeriod == 0 -> "Period expected today"
                        else -> "to next period"
                    },
                    color = secondaryTextColor,
                    fontFamily = MayaFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.01).em
                )

                if (hasData && todayInfo.nextPeriodDate != null) {
                    Spacer(Modifier.height(6.dp))
                    val footerText = if (todayInfo.daysLate > 0 && todayInfo.expectedPeriodDate != null) {
                        "Cycle Day ${model.averageCycleLength + todayInfo.daysLate}  •  Expected: ${
                            todayInfo.expectedPeriodDate.format(CyclePalette.SHORT_DATE_FMT)
                        }"
                    } else {
                        "Cycle Day ${todayInfo.cycleDay}  •  Next period: ${
                            todayInfo.nextPeriodDate.format(CyclePalette.SHORT_DATE_FMT)
                        }"
                    }
                    Text(
                        text = footerText,
                        color = footerTextColor,
                        style = HeroFooterStyle
                    )
                }
            }
        }

        if (cycleColors.isNotEmpty()) {
            // 2. Pre-rendered static cycle perimeter ring (backing track + 224 smooth
            //    perceptual hue-shifted segments + top-center tick) cached into a native-1x Bitmap.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        if (w <= 0f || h <= 0f) {
                            return@drawWithCache onDrawBehind {}
                        }
                        val strokeWidth = 5.5.dp.toPx()
                        val backingExtra = 3.dp.toPx()
                        val tickStroke = 2.dp.toPx()
                        val pad = ceil(strokeWidth + 4.dp.toPx()).toInt()
                        val bmpW = max(1, ceil(w).toInt() + pad * 2)
                        val bmpH = max(1, ceil(h).toInt() + pad * 2)
                        val ringBitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                        val offCanvas = AndroidCanvas(ringBitmap)
                        offCanvas.translate(pad.toFloat(), pad.toFloat())

                        val inset = strokeWidth / 2f
                        val cornerRadius = 28.dp.toPx().coerceAtMost(
                            (size.minDimension - strokeWidth) / 2f
                        )
                        val top = inset
                        val midX = w / 2f

                        val perimeter = buildAndroidPerimeterPath(
                            width = w,
                            height = h,
                            strokeWidth = strokeWidth,
                            cornerRadius = cornerRadius
                        )

                        // Backing track matches theme canvas for clean floating halo separation
                        val backingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            this.strokeWidth = strokeWidth + backingExtra
                            strokeCap = Paint.Cap.BUTT
                            color = ringBackingColor.toArgb()
                        }
                        offCanvas.drawPath(perimeter, backingPaint)

                        // Smooth arc-length-accurate hue-shifted "1 + 1 = 3" color segments
                        val pm = AndroidPathMeasure(perimeter, false)
                        val totalLength = pm.length
                        val segPath = AndroidPath()
                        val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            this.strokeWidth = strokeWidth
                            strokeCap = Paint.Cap.BUTT
                        }
                        val count = cycleColors.size
                        val totalSteps = count * 8
                        for (step in 0 until totalSteps) {
                            val d0 = totalLength * step / totalSteps
                            val d1 = min(totalLength, totalLength * (step + 1) / totalSteps + 0.6f)
                            val dayPos = count * (step + 0.5f) / totalSteps
                            segPath.reset()
                            pm.getSegment(d0, d1, segPath, true)
                            segPaint.color = CyclePalette.sampleSmoothCycleColorArgb(cycleColors, dayPos)
                            offCanvas.drawPath(segPath, segPaint)
                        }

                        // Top-center tick marking Cycle Day 1 (period start)
                        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            this.strokeWidth = tickStroke
                            strokeCap = Paint.Cap.ROUND
                            color = if (isDark) android.graphics.Color.WHITE else 0xFF0F172A.toInt()
                        }
                        offCanvas.drawLine(
                            midX, top - strokeWidth * 0.58f,
                            midX, top + strokeWidth * 0.58f,
                            tickPaint
                        )

                        val padF = pad.toFloat()
                        onDrawBehind {
                            drawIntoCanvas { canvas ->
                                canvas.nativeCanvas.drawBitmap(ringBitmap, -padF, -padF, null)
                            }
                        }
                    }
            )

            // 3. Bioluminescent ring boost synced to the floating wave dot + adaptive
            //    recalculation light sweep when the cycle model adapts to a new log entry.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithCache {
                        val strokeWidth = 5.5.dp.toPx()
                        val cornerRadius = 28.dp.toPx().coerceAtMost(
                            (size.minDimension - strokeWidth) / 2f
                        )
                        val perimeter = Path()
                        populateWidgetPerimeterPath(
                            path = perimeter,
                            width = size.width,
                            height = size.height,
                            strokeWidth = strokeWidth,
                            cornerRadius = cornerRadius
                        )
                        val pm = PathMeasure().apply { setPath(perimeter, forceClosed = false) }
                        val totalLen = pm.length
                        val sweepSeg = Path()
                        val brush = cycleRingSweepBrush(size, cycleColors)
                        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        val sweepStroke = Stroke(width = strokeWidth * 1.15f, cap = StrokeCap.Round)

                        onDrawBehind {
                            val b = dotGlowLevel()
                            val boostAlpha = lerpFloat(0f, if (isDark) 0.30f else 0.16f, b)
                            if (boostAlpha > 0.005f) {
                                drawPath(
                                    path = perimeter,
                                    brush = brush,
                                    alpha = boostAlpha,
                                    style = stroke,
                                    blendMode = if (isDark) BlendMode.Plus else BlendMode.SrcOver
                                )
                            }

                            val sweep = recalculationSweep.value
                            if (sweep > 0.005f && sweep < 0.995f && totalLen > 0f) {
                                val segLen = totalLen * 0.22f
                                val head = totalLen * sweep
                                val tail = (head - segLen).coerceAtLeast(0f)
                                val fade = sin(sweep * PI).toFloat().coerceIn(0f, 1f)
                                sweepSeg.reset()
                                pm.getSegment(tail, head, sweepSeg, startWithMoveTo = true)
                                drawPath(
                                    path = sweepSeg,
                                    color = Color.White.copy(alpha = fade * (if (isDark) 0.85f else 0.72f)),
                                    style = sweepStroke
                                )
                            }
                        }
                    }
            )

            // 4. Current cycle day marker with quiet bioluminescent pulsing ripple.
            //    During a midday-to-midday transition, move halfway between the two days and blend colors.
            val currentDay = todayInfo.cycleDay
            if (currentDay != null) {
                val count = cycleColors.size
                val clampedIndex = ((currentDay - 1) % count + count) % count
                val daySlot = when (midStageTransition?.dayDirection) {
                    -1 -> clampedIndex.toFloat()
                    +1 -> ((clampedIndex + 1f) % count)
                    else -> clampedIndex + 0.5f
                }
                val partnerIndex = when (midStageTransition?.dayDirection) {
                    -1 -> (clampedIndex - 1 + count) % count
                    +1 -> (clampedIndex + 1) % count
                    else -> null
                }
                PulsingDayMarkerOverlay(
                    dayFraction = daySlot / count,
                    phaseArgb = cycleColors[clampedIndex],
                    partnerPhaseArgb = partnerIndex?.let { cycleColors[it] },
                    reducedMotion = reducedMotion,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

private fun buildAndroidPerimeterPath(
    width: Float,
    height: Float,
    strokeWidth: Float,
    cornerRadius: Float
): AndroidPath {
    val inset = strokeWidth / 2f
    val left = inset
    val top = inset
    val right = width - inset
    val bottom = height - inset
    val midX = width / 2f
    val arcRect = RectF()
    return AndroidPath().apply {
        moveTo(midX, top)
        lineTo(right - cornerRadius, top)
        arcRect.set(right - 2 * cornerRadius, top, right, top + 2 * cornerRadius)
        arcTo(arcRect, -90f, 90f, false)
        lineTo(right, bottom - cornerRadius)
        arcRect.set(right - 2 * cornerRadius, bottom - 2 * cornerRadius, right, bottom)
        arcTo(arcRect, 0f, 90f, false)
        lineTo(left + cornerRadius, bottom)
        arcRect.set(left, bottom - 2 * cornerRadius, left + 2 * cornerRadius, bottom)
        arcTo(arcRect, 90f, 90f, false)
        lineTo(left, top + cornerRadius)
        arcRect.set(left, top, left + 2 * cornerRadius, top + 2 * cornerRadius)
        arcTo(arcRect, 180f, 90f, false)
        lineTo(midX, top)
    }
}

private fun populateWidgetPerimeterPath(
    path: Path,
    width: Float,
    height: Float,
    strokeWidth: Float,
    cornerRadius: Float
) {
    val inset = strokeWidth / 2f
    val left = inset
    val top = inset
    val right = width - inset
    val bottom = height - inset
    val midX = width / 2f

    path.reset()
    path.moveTo(midX, top)
    path.lineTo(right - cornerRadius, top)
    path.arcTo(
        rect = Rect(right - 2 * cornerRadius, top, right, top + 2 * cornerRadius),
        startAngleDegrees = -90f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    path.lineTo(right, bottom - cornerRadius)
    path.arcTo(
        rect = Rect(right - 2 * cornerRadius, bottom - 2 * cornerRadius, right, bottom),
        startAngleDegrees = 0f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    path.lineTo(left + cornerRadius, bottom)
    path.arcTo(
        rect = Rect(left, bottom - 2 * cornerRadius, left + 2 * cornerRadius, bottom),
        startAngleDegrees = 90f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    path.lineTo(left, top + cornerRadius)
    path.arcTo(
        rect = Rect(left, top, left + 2 * cornerRadius, top + 2 * cornerRadius),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    path.lineTo(midX, top)
}

@Composable
private fun PulsingDayMarkerOverlay(
    dayFraction: Float,
    phaseArgb: Int,
    partnerPhaseArgb: Int?,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val packed = CyclePalette.markerColorsArgb(phaseArgb, partnerPhaseArgb)
    val haloColor = Color(CyclePalette.unpackHalo(packed))
    val dotColor = Color(CyclePalette.unpackDot(packed))

    val pulseProvider: () -> Float = if (reducedMotion) {
        { 1f }
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "markerPulse")
        val pulseState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulseProgress"
        )
        remember(pulseState) { { pulseState.value } }
    }

    Box(
        modifier = modifier.drawWithCache {
            val strokeWidth = 5.5.dp.toPx()
            val cornerRadius = 28.dp.toPx().coerceAtMost(
                (size.minDimension - strokeWidth) / 2f
            )
            val perimeterPath = Path()
            populateWidgetPerimeterPath(
                path = perimeterPath,
                width = size.width,
                height = size.height,
                strokeWidth = strokeWidth,
                cornerRadius = cornerRadius
            )
            val pathMeasure = PathMeasure()
            pathMeasure.setPath(perimeterPath, forceClosed = false)
            val markerPos = pathMeasure.getPosition(pathMeasure.length * dayFraction)
            val haloRadius = 9.5.dp.toPx()
            val dotRadius = 5.8.dp.toPx()
            val maxRippleExpand = 13.5.dp.toPx()
            val baseRippleStroke = 2.dp.toPx()
            val softBloomBrush = Brush.radialGradient(
                colors = listOf(haloColor.copy(alpha = 0.65f), Color.Transparent),
                center = markerPos,
                radius = haloRadius * 1.9f
            )

            onDrawBehind {
                val pulseProgress = pulseProvider()
                drawCircle(brush = softBloomBrush, radius = haloRadius * 1.9f, center = markerPos)

                if (pulseProgress < 0.72f) {
                    val prog = pulseProgress / 0.72f
                    val inv = 1f - prog
                    val eased = 1f - inv * inv * inv
                    val rippleRadius = haloRadius + eased * maxRippleExpand
                    val rippleAlpha = inv * 0.78f
                    val rippleStroke = baseRippleStroke * (1f - prog * 0.4f)
                    drawCircle(
                        color = haloColor.copy(alpha = rippleAlpha),
                        radius = rippleRadius,
                        center = markerPos,
                        style = Stroke(width = rippleStroke)
                    )
                }

                drawCircle(color = haloColor, radius = haloRadius, center = markerPos)
                drawCircle(color = dotColor, radius = dotRadius, center = markerPos)
            }
        }
    )
}

@Composable
private fun FlowingCycleTideOverlay(
    ampDp: Dp,
    wavePrimary: Color,
    waveSecondary: Color,
    isDark: Boolean,
    primaryPhase: () -> Float,
    secondaryPhase: () -> Float,
    jumpHeightFraction: () -> Float,
    landingSplash: () -> Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) {
                return@drawWithCache onDrawBehind {}
            }

            val amp = ampDp.toPx()
            val amp2 = amp * 0.45f
            val freq1 = (2.0 * PI / (w * 0.72f)).toFloat()
            val freq2 = (2.0 * PI / (w * 1.44f)).toFloat()
            val stepPx = 6.dp.toPx().coerceAtLeast(4f)
            val baseY1 = h * 0.66f
            val baseY2 = h * 0.77f

            val waveBrush1 = Brush.verticalGradient(
                colors = listOf(
                    waveSecondary.copy(alpha = if (isDark) 0.24f else 0.18f),
                    wavePrimary.copy(alpha = if (isDark) 0.08f else 0.06f)
                ),
                startY = baseY1 - amp * 1.5f,
                endY = h
            )
            val waveBrush2 = Brush.verticalGradient(
                colors = listOf(
                    wavePrimary.copy(alpha = if (isDark) 0.18f else 0.13f),
                    Color.Transparent
                ),
                startY = baseY2 - amp * 1.5f,
                endY = h
            )
            val crestStrokeBrush = Brush.horizontalGradient(
                colors = listOf(
                    wavePrimary.copy(alpha = if (isDark) 0.18f else 0.14f),
                    waveSecondary.copy(alpha = if (isDark) 0.55f else 0.38f),
                    wavePrimary.copy(alpha = if (isDark) 0.25f else 0.18f)
                )
            )
            val crestStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            val dotTint = if (isDark) waveSecondary else wavePrimary

            val dotX = w * 0.78f
            val topMarginPx = 14.dp.toPx()
            val minJumpPx = 24.dp.toPx()
            val maxJumpCapPx = 54.dp.toPx()
            val dp1 = 1.dp.toPx()
            val dotCoreRadius = 4.dp.toPx()
            val dxStepPx = 6.0f * dp1

            val wavePath1 = Path()
            val waveCrest1 = Path()
            val wavePath2 = Path()

            // Zero-allocation circular buffer of recent airborne (timestampNs, jumpHeight) samples
            // so the trail follows the true trajectory across 60/90/120 Hz and mid-air boosts.
            val histCap = 32
            val histTimeNs = LongArray(histCap)
            val histHeight = FloatArray(histCap)
            var histHead = 0
            var histCount = 0

            onDrawBehind {
                val p1 = primaryPhase()
                val p2 = secondaryPhase()
                val p1Layer2 = p1 + 1.8f

                wavePath1.reset()
                waveCrest1.reset()
                wavePath2.reset()
                wavePath1.moveTo(0f, h)
                wavePath2.moveTo(0f, h)

                // Single pass evaluates the shared secondary cos() term once per x with zero heap allocs
                var x = 0f
                var first = true
                while (x < w) {
                    val xf1 = x * freq1
                    val sec = cos(x * freq2 - p2) * amp2
                    val y1 = baseY1 + sin(xf1 + p1) * amp + sec
                    val y2 = baseY2 + sin(xf1 + p1Layer2) * amp + sec
                    wavePath1.lineTo(x, y1)
                    if (first) {
                        waveCrest1.moveTo(x, y1)
                        first = false
                    } else {
                        waveCrest1.lineTo(x, y1)
                    }
                    wavePath2.lineTo(x, y2)
                    x += stepPx
                }
                val endSec = cos(w * freq2 - p2) * amp2
                val wf1 = w * freq1
                val endY1 = baseY1 + sin(wf1 + p1) * amp + endSec
                wavePath1.lineTo(w, endY1)
                waveCrest1.lineTo(w, endY1)
                wavePath1.lineTo(w, h)
                wavePath1.close()
                wavePath2.lineTo(w, baseY2 + sin(wf1 + p1Layer2) * amp + endSec)
                wavePath2.lineTo(w, h)
                wavePath2.close()

                drawPath(path = wavePath1, brush = waveBrush1)
                drawPath(path = wavePath2, brush = waveBrush2)
                drawPath(path = waveCrest1, brush = crestStrokeBrush, style = crestStroke)

                // Glowing crest dot riding the top wave (launches or boosts smoothly when tapped)
                val waveSurfaceY = baseY1 +
                    sin(dotX * freq1 + p1) * amp +
                    cos(dotX * freq2 - p2) * amp2
                val maxJumpPx = (waveSurfaceY - topMarginPx).coerceIn(minJumpPx, maxJumpCapPx)
                val j = jumpHeightFraction().coerceIn(0f, 1f)
                val dotY = waveSurfaceY - j * maxJumpPx

                val splash = landingSplash()
                if (splash > 0.01f && splash < 0.99f) {
                    drawCircle(
                        color = dotTint.copy(alpha = (1f - splash) * 0.65f),
                        radius = (6f + splash * 14f) * dp1,
                        center = Offset(dotX, waveSurfaceY),
                        style = Stroke(width = (1.8f * (1f - splash * 0.5f)) * dp1)
                    )
                }

                // True-trajectory comet trail: bottom-left on takeoff -> horizontal-left at peak ->
                // top-left on descent, and curves naturally through mid-air boost re-launches.
                if (j > 0.005f) {
                    val nowNs = System.nanoTime()
                    val lastIdx = (histHead - 1 + histCap) % histCap
                    if (histCount == 0 || nowNs - histTimeNs[lastIdx] >= 2_000_000L) {
                        histTimeNs[histHead] = nowNs
                        histHeight[histHead] = j
                        histHead = (histHead + 1) % histCap
                        if (histCount < histCap) histCount++
                    }

                    if (histCount >= 2) {
                        val oldestIdx = (histHead - histCount + histCap) % histCap
                        val oldestNs = histTimeNs[oldestIdx]
                        val edgeFade = (j / 0.14f).coerceIn(0f, 1f)
                        val dtStepNs = 34_000_000L

                        for (i in 1..3) {
                            val targetNs = nowNs - i * dtStepNs
                            if (targetNs < oldestNs) continue

                            var jTrail = histHeight[oldestIdx]
                            for (k in 1 until histCount) {
                                val idxB = (histHead - k + histCap) % histCap
                                val idxA = (histHead - k - 1 + histCap) % histCap
                                val tB = histTimeNs[idxB]
                                val tA = histTimeNs[idxA]
                                if (targetNs in tA..tB) {
                                    val span = (tB - tA).coerceAtLeast(1L)
                                    val fracT = (targetNs - tA).toFloat() / span.toFloat()
                                    jTrail = lerpFloat(histHeight[idxA], histHeight[idxB], fracT)
                                    break
                                }
                            }

                            val trailX = dotX - i * dxStepPx
                            val trailY = waveSurfaceY - jTrail * maxJumpPx
                            val frac = i / 3f
                            val entryFade = ((targetNs - oldestNs) / 28_000_000f).coerceIn(0f, 1f)
                            val alpha = 0.45f * (1f - frac * 0.65f) * entryFade * edgeFade
                            drawCircle(
                                color = dotTint.copy(alpha = alpha),
                                radius = (3.4f - i * 0.7f) * dp1,
                                center = Offset(trailX, trailY)
                            )
                        }
                    }
                } else {
                    histCount = 0
                }

                drawCircle(
                    color = dotTint.copy(alpha = lerpFloat(0.28f, 0.48f, j)),
                    radius = lerpFloat(9.5f, 12f, j) * dp1,
                    center = Offset(dotX, dotY)
                )
                drawCircle(
                    color = if (isDark) Color.White.copy(alpha = lerpFloat(0.82f, 0.98f, j)) else dotTint,
                    radius = dotCoreRadius,
                    center = Offset(dotX, dotY)
                )
            }
        }
    )
}

internal fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun cycleRingSweepShader(size: Size, cycleColors: IntArray): Shader {
    val count = cycleColors.size
    val samples = (count * 4).coerceAtLeast(32)
    val colors = IntArray(samples + 1)
    val stops = FloatArray(samples + 1)
    for (i in 0..samples) {
        val frac = i.toFloat() / samples
        val dayPos = (frac * count).coerceIn(0.01f, count - 0.01f)
        colors[i] = CyclePalette.sampleSmoothCycleColorArgb(cycleColors, dayPos)
        stops[i] = frac
    }
    val cx = size.width / 2f
    val cy = size.height / 2f
    return SweepGradient(cx, cy, colors, stops).apply {
        setLocalMatrix(Matrix().apply { setRotate(-90f, cx, cy) })
    }
}

private fun cycleRingSweepBrush(size: Size, cycleColors: IntArray): ShaderBrush {
    val shader = cycleRingSweepShader(size, cycleColors)
    return object : ShaderBrush() {
        override fun createShader(size: Size): Shader = shader
    }
}

@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}
