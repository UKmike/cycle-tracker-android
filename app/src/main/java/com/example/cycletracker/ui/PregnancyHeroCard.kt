package com.example.cycletracker.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.cycletracker.R
import com.example.cycletracker.domain.FetusArt
import com.example.cycletracker.domain.FruitArt
import com.example.cycletracker.domain.HalfWeekMilestone
import com.example.cycletracker.domain.PregnancyCalculator
import com.example.cycletracker.domain.PregnancyProgress
import com.example.cycletracker.domain.PregnancyVisualStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val PregnancyCardShape = RoundedCornerShape(24.dp)
private val PregnancyPillShape = RoundedCornerShape(50)

private val PregnancyDarkBgBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF1F1729), CyclePalette.ObsidianMid, Color(0xFF120E1A))
)
private val PregnancyLightBgBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFFFF7FA), Color(0xFFFFF1F6), Color(0xFFFDF2F8))
)
private val PregnancyDarkSheen = Brush.verticalGradient(
    colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent)
)
private val PregnancyLightSheen = Brush.verticalGradient(
    colors = listOf(Color.White.copy(alpha = 0.72f), Color.Transparent)
)
private val PregnancyDarkBorder = Brush.linearGradient(
    colors = listOf(
        CyclePalette.PregnancyPeach.copy(alpha = 0.35f),
        CyclePalette.PregnancyLavender.copy(alpha = 0.14f)
    )
)
private val PregnancyLightBorder = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.92f),
        CyclePalette.PregnancyRose.copy(alpha = 0.30f)
    )
)

private val PregnancyWeekStyle = TextStyle(
    fontFamily = MayaFontFamily,
    fontSize = 34.sp,
    fontWeight = FontWeight.ExtraBold,
    lineHeight = 36.sp,
    letterSpacing = (-0.035).em,
    fontFeatureSettings = "tnum"
)

private val PregnancyMetaStyle = TextStyle(
    fontFamily = MayaFontFamily,
    fontSize = 11.5.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)

@DrawableRes
internal fun drawableForFruitArt(art: FruitArt): Int = when (art) {
    FruitArt.POPPY_SEED -> R.drawable.baby_stage_01_poppy
    FruitArt.SESAME_SEED -> R.drawable.baby_stage_sesame
    FruitArt.LENTIL -> R.drawable.baby_stage_lentil
    FruitArt.BLUEBERRY -> R.drawable.baby_stage_02_blueberry
    FruitArt.RASPBERRY -> R.drawable.baby_stage_03_raspberry
    FruitArt.GRAPE -> R.drawable.baby_stage_grape
    FruitArt.CHERRY -> R.drawable.baby_stage_cherry
    FruitArt.STRAWBERRY -> R.drawable.baby_stage_04_strawberry
    FruitArt.FIG -> R.drawable.baby_stage_fig
    FruitArt.LIME -> R.drawable.baby_stage_05_lime
    FruitArt.PEACH -> R.drawable.baby_stage_peach
    FruitArt.APPLE -> R.drawable.baby_stage_apple
    FruitArt.AVOCADO -> R.drawable.baby_stage_06_avocado
    FruitArt.PEAR -> R.drawable.baby_stage_pear
    FruitArt.BELL_PEPPER -> R.drawable.baby_stage_bell_pepper
    FruitArt.MANGO -> R.drawable.baby_stage_mango
    FruitArt.BANANA -> R.drawable.baby_stage_07_banana
    FruitArt.PAPAYA -> R.drawable.baby_stage_papaya
    FruitArt.CORN_COB -> R.drawable.baby_stage_08_corn
    FruitArt.POMEGRANATE -> R.drawable.baby_stage_pomegranate
    FruitArt.EGGPLANT -> R.drawable.baby_stage_09_eggplant
    FruitArt.SQUASH -> R.drawable.baby_stage_10_squash
    FruitArt.CABBAGE -> R.drawable.baby_stage_cabbage
    FruitArt.COCONUT -> R.drawable.baby_stage_coconut
    FruitArt.PINEAPPLE -> R.drawable.baby_stage_11_pineapple
    FruitArt.CANTALOUPE -> R.drawable.baby_stage_cantaloupe
    FruitArt.PUMPKIN -> R.drawable.baby_stage_pumpkin
    FruitArt.WATERMELON -> R.drawable.baby_stage_12_watermelon
}

@DrawableRes
internal fun drawableForFetusArt(art: FetusArt): Int = when (art) {
    // 1. Blastocyst & early embryos
    FetusArt.STAGE_01 -> R.drawable.fetus_stage_01
    FetusArt.STAGE_02 -> R.drawable.fetus_mid_01
    FetusArt.STAGE_03 -> R.drawable.fetus_stage_02
    FetusArt.STAGE_04 -> R.drawable.fetus_mid_02
    FetusArt.STAGE_05 -> R.drawable.fetus_stage_03
    FetusArt.STAGE_06 -> R.drawable.fetus_mid_03
    // 2. Slender bald fetuses
    FetusArt.STAGE_07 -> R.drawable.fetus_stage_04
    FetusArt.STAGE_08 -> R.drawable.fetus_mid_04
    FetusArt.STAGE_09 -> R.drawable.fetus_stage_05
    FetusArt.STAGE_10 -> R.drawable.fetus_stage_06
    FetusArt.STAGE_11 -> R.drawable.fetus_pose_02
    FetusArt.STAGE_12 -> R.drawable.fetus_mid_05
    // 3. Fuller & active bald fetuses
    FetusArt.STAGE_13 -> R.drawable.fetus_mid_06
    FetusArt.STAGE_14 -> R.drawable.fetus_stage_07
    FetusArt.STAGE_15 -> R.drawable.fetus_pose_01
    FetusArt.STAGE_16 -> R.drawable.fetus_mid_07
    FetusArt.STAGE_17 -> R.drawable.fetus_stage_08
    FetusArt.STAGE_18 -> R.drawable.fetus_pose_03
    FetusArt.STAGE_19 -> R.drawable.fetus_pose_04
    // 4. First faint wisps -> soft fine hair
    FetusArt.STAGE_20 -> R.drawable.fetus_mid_08
    FetusArt.STAGE_21 -> R.drawable.fetus_stage_09
    FetusArt.STAGE_22 -> R.drawable.fetus_pose_05
    FetusArt.STAGE_23 -> R.drawable.fetus_mid_09
    FetusArt.STAGE_24 -> R.drawable.fetus_pose_06
    FetusArt.STAGE_25 -> R.drawable.fetus_stage_10
    FetusArt.STAGE_26 -> R.drawable.fetus_stage_11
    FetusArt.STAGE_27 -> R.drawable.fetus_stage_12
    // 5. Head-down & full-term chubby newborn with lush hair
    FetusArt.STAGE_28 -> R.drawable.fetus_pose_08
    FetusArt.STAGE_29 -> R.drawable.fetus_mid_11
    FetusArt.STAGE_30 -> R.drawable.fetus_pose_07
    FetusArt.STAGE_31 -> R.drawable.fetus_mid_10
    FetusArt.STAGE_32 -> R.drawable.fetus_mid_12
}

@Composable
internal fun PregnancyHeroCard(
    progress: PregnancyProgress,
    visualStyle: PregnancyVisualStyle = PregnancyVisualStyle.FRUIT,
    onToggleVisualStyle: () -> Unit = {},
    pauseAnimations: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var showHalfWeekExplorer by remember { mutableStateOf(false) }
    val animationsPaused = rememberPauseAnimations(isObscured = pauseAnimations || showHalfWeekExplorer)

    val primaryTextColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryTextColor = if (isDark) Color(0xFFE2D9EC) else Color(0xFF3B2A42)
    val footerTextColor = if (isDark) Color(0xFFB5A7C6) else Color(0xFF6B5577)

    val isInDueRange = !progress.asOfDate.isBefore(progress.info.dueDateRangeStart) &&
        !progress.asOfDate.isAfter(progress.info.dueDateRangeEnd)
    val progressFrac = progress.progressFraction.coerceIn(0.01f, 1f)
    val activeBandColor = if (isInDueRange) {
        CyclePalette.DueRange
    } else {
        Color(CyclePalette.pregnancyRingColorArgb(progressFrac))
    }
    val activeBandDarkColor = if (isInDueRange) {
        CyclePalette.DueRangeDark
    } else {
        Color(CyclePalette.pregnancyRingCoreColorArgb(progressFrac))
    }
    val pillAccent = if (isDark) activeBandColor else activeBandDarkColor
    val pillBgColor = if (isDark) pillAccent.copy(alpha = 0.20f) else pillAccent.copy(alpha = 0.13f)
    val ringBackingColor = MaterialTheme.colorScheme.background

    val wavePhase: Float
    val pulseProgress: Float
    if (animationsPaused) {
        wavePhase = 0f
        pulseProgress = 1f
    } else {
        val infinite = rememberInfiniteTransition(label = "pregnancyHero")
        val wave by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pregnancyWave"
        )
        val pulse by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pregnancyPulse"
        )
        wavePhase = wave
        pulseProgress = pulse
    }

    val tapScope = rememberCoroutineScope()
    val tapBounce = remember { Animatable(0f) }
    var bounceJob by remember { mutableStateOf<Job?>(null) }

    val hw = progress.halfWeekMilestone
    val dueDateStr = remember(progress.info.estimatedDueDate) {
        progress.info.estimatedDueDate.format(CyclePalette.HISTORY_DATE_FMT)
    }
    val rangeStr = remember(progress.info.dueDateRangeStart, progress.info.dueDateRangeEnd) {
        "${progress.info.dueDateRangeStart.format(CyclePalette.SHORT_DATE_FMT)} – ${
            progress.info.dueDateRangeEnd.format(CyclePalette.SHORT_DATE_FMT)
        }"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (animationsPaused) return@clickable
                bounceJob?.cancel()
                bounceJob = tapScope.launch {
                    tapBounce.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                    )
                    tapBounce.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }
    ) {
        // Inner glassmorphic pregnancy card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .clip(PregnancyCardShape)
                .background(if (isDark) PregnancyDarkBgBrush else PregnancyLightBgBrush)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val auraCenter = Offset(w * 0.80f, h * 0.50f)
                    val auraRadius = (w * 0.55f).coerceAtLeast(1f)
                    val auraBrush = Brush.radialGradient(
                        colors = listOf(
                            activeBandColor.copy(alpha = if (isDark) 0.26f else 0.16f),
                            activeBandColor.copy(alpha = if (isDark) 0.10f else 0.06f),
                            Color.Transparent
                        ),
                        center = auraCenter,
                        radius = auraRadius
                    )
                    val wavePath = Path()
                    val waveBrush = Brush.verticalGradient(
                        colors = listOf(
                            activeBandColor.copy(alpha = if (isDark) 0.20f else 0.14f),
                            activeBandColor.copy(alpha = if (isDark) 0.04f else 0.02f)
                        ),
                        startY = h * 0.60f,
                        endY = h
                    )
                    val steps = 28
                    val ampPx = 6.dp.toPx()

                    onDrawBehind {
                        drawRect(brush = auraBrush)

                        wavePath.reset()
                        val baseY = h * 0.82f
                        wavePath.moveTo(0f, h)
                        for (i in 0..steps) {
                            val x = w * i / steps
                            val t = (i.toFloat() / steps) * (2.0 * PI).toFloat()
                            val y = baseY +
                                sin((t + wavePhase).toDouble()).toFloat() * ampPx +
                                cos((t * 0.6f - wavePhase * 0.7f).toDouble()).toFloat() * (ampPx * 0.45f)
                            wavePath.lineTo(x, y)
                        }
                        wavePath.lineTo(w, h)
                        wavePath.close()
                        drawPath(path = wavePath, brush = waveBrush)
                    }
                }
                .background(if (isDark) PregnancyDarkSheen else PregnancyLightSheen)
                .border(
                    width = 1.dp,
                    brush = if (isDark) PregnancyDarkBorder else PregnancyLightBorder,
                    shape = PregnancyCardShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    Surface(
                        color = pillBgColor,
                        shape = PregnancyPillShape
                    ) {
                        Text(
                            text = "Trimester ${progress.trimester}  •  ${progress.weeks}w ${progress.extraDays}d",
                            color = pillAccent,
                            fontFamily = MayaFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.02.em,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = hw.weekLabel,
                        color = primaryTextColor,
                        style = PregnancyWeekStyle,
                        maxLines = 1
                    )

                    Spacer(Modifier.height(2.dp))

                    val subtitleLine = if (visualStyle == PregnancyVisualStyle.FRUIT) {
                        "Size of ${hw.articlePrefix} ${hw.fruitName} (${hw.sizeMetric})"
                    } else {
                        "${hw.milestone} (${hw.sizeMetric})"
                    }
                    Text(
                        text = subtitleLine,
                        color = secondaryTextColor,
                        fontFamily = MayaFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(5.dp))

                    val countdownSuffix = when {
                        progress.daysUntilDue > 0 -> "  •  ${progress.daysUntilDue}d left"
                        progress.daysUntilDue == 0 -> "  •  Today!"
                        else -> "  •  ${-progress.daysUntilDue}d past"
                    }
                    Text(
                        text = "Due $dueDateStr$countdownSuffix",
                        color = footerTextColor,
                        style = PregnancyMetaStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Range: $rangeStr",
                        color = footerTextColor,
                        style = PregnancyMetaStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Animated half-week illustration (tap to explore all half-weeks) + Fruit/Baby switcher
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showHalfWeekExplorer = true }
                    ) {
                        AnimatedHalfWeekStageVisual(
                            milestone = hw,
                            visualStyle = visualStyle,
                            isDark = isDark,
                            animationsPaused = animationsPaused,
                            containerSize = 90.dp,
                            artSize = 72.dp,
                            tapBounceValue = tapBounce.value
                        )
                    }

                    // Compact Fruit / Baby mode switcher pill
                    Surface(
                        onClick = onToggleVisualStyle,
                        shape = PregnancyPillShape,
                        color = if (isDark) Color.White.copy(alpha = 0.10f) else activeBandColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            StyleSwitchChip(
                                label = "Fruit",
                                selected = visualStyle == PregnancyVisualStyle.FRUIT,
                                accentColor = pillAccent,
                                isDark = isDark
                            )
                            StyleSwitchChip(
                                label = "Baby",
                                selected = visualStyle == PregnancyVisualStyle.FETUS,
                                accentColor = pillAccent,
                                isDark = isDark
                            )
                        }
                    }
                }
            }
        }

        // Perimeter 40-week pregnancy progress ring with smoothly blurred Trimester 1 / 2 / 3 & Due Range bands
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
                    val cornerRadius = 28.dp.toPx().coerceAtMost((size.minDimension - strokeWidth) / 2f)
                    val perimeter = Path()
                    populateWidgetPerimeterPath(
                        path = perimeter,
                        width = w,
                        height = h,
                        strokeWidth = strokeWidth,
                        cornerRadius = cornerRadius
                    )
                    val pm = PathMeasure()
                    pm.setPath(perimeter, false)
                    val totalLen = pm.length
                    val filledLen = totalLen * progressFrac
                    val markerPos = pm.getPosition(filledLen)

                    val totalSteps = 120
                    val segments = Array(totalSteps) { step ->
                        val d0 = totalLen * step / totalSteps
                        val d1 = (totalLen * (step + 1) / totalSteps + 0.8f).coerceAtMost(totalLen)
                        Path().also { seg -> pm.getSegment(d0, d1, seg, true) }
                    }
                    val upcomingAlpha = if (isDark) 0.30f else 0.28f
                    val segmentColors = Array(totalSteps) { step ->
                        val u = (step + 0.5f) / totalSteps
                        val base = Color(CyclePalette.pregnancyRingColorArgb(u))
                        if (u <= progressFrac) base else base.copy(alpha = upcomingAlpha)
                    }

                    val backingStroke = Stroke(width = strokeWidth + backingExtra, cap = StrokeCap.Butt)
                    val segStroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    val tickColor = if (isDark) Color.White else Color(0xFF0F172A)
                    val tickStrokePx = 2.dp.toPx()
                    val midX = w / 2f
                    val topY = strokeWidth / 2f
                    val haloColor = Color(CyclePalette.pregnancyRingColorArgb(progressFrac))
                    val dotColor = Color(CyclePalette.pregnancyRingCoreColorArgb(progressFrac))
                    val haloRadius = 7.dp.toPx()
                    val dotRadius = 4.2.dp.toPx()
                    val rippleBase = 6.dp.toPx()
                    val rippleSpan = 10.dp.toPx()

                    onDrawBehind {
                        drawPath(path = perimeter, color = ringBackingColor, style = backingStroke)
                        for (step in 0 until totalSteps) {
                            drawPath(path = segments[step], color = segmentColors[step], style = segStroke)
                        }
                        drawLine(
                            color = tickColor,
                            start = Offset(midX, topY - strokeWidth * 0.55f),
                            end = Offset(midX, topY + strokeWidth * 0.55f),
                            strokeWidth = tickStrokePx,
                            cap = StrokeCap.Round
                        )

                        if (!animationsPaused && pulseProgress < 0.99f) {
                            val rippleAlpha = (1f - pulseProgress) * 0.55f
                            drawCircle(
                                color = haloColor.copy(alpha = rippleAlpha),
                                radius = rippleBase + rippleSpan * pulseProgress,
                                center = markerPos
                            )
                        }
                        drawCircle(
                            color = haloColor,
                            radius = haloRadius,
                            center = markerPos
                        )
                        drawCircle(
                            color = dotColor,
                            radius = dotRadius,
                            center = markerPos
                        )
                    }
                }
        )
    }

    if (showHalfWeekExplorer) {
        HalfWeekTimelineDialog(
            initialHalfWeek = progress.halfWeek,
            visualStyle = visualStyle,
            isDark = isDark,
            onToggleVisualStyle = onToggleVisualStyle,
            onDismiss = { showHalfWeekExplorer = false }
        )
    }
}

/**
 * Renders the animated image for a specific half-week milestone in either Fruit or Baby (Fetus)
 * mode: smooth progressive scaling per half-week, continuous cross-morph between adjacent fetus
 * stages, warm golden heartbeat pulse (Weeks 5.5+), floating bob, breathing scale, and gentle sway.
 */
@Composable
internal fun AnimatedHalfWeekStageVisual(
    milestone: HalfWeekMilestone,
    visualStyle: PregnancyVisualStyle,
    isDark: Boolean,
    animationsPaused: Boolean,
    containerSize: Dp,
    artSize: Dp,
    tapBounceValue: Float = 0f
) {
    val bobPhase: Float
    val breathScale: Float
    val swayDegrees: Float
    val heartbeatPulse: Float

    if (animationsPaused) {
        bobPhase = 0f
        breathScale = 1f
        swayDegrees = 0f
        heartbeatPulse = 0f
    } else {
        val infinite = rememberInfiniteTransition(label = "halfWeekStageArt")
        val bob by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "stageBob"
        )
        val breath by infinite.animateFloat(
            initialValue = 0.965f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "stageBreath"
        )
        val maxSway = if (visualStyle == PregnancyVisualStyle.FETUS && milestone.hasGentleKick) 4.8f else 3.0f
        val sway by infinite.animateFloat(
            initialValue = -maxSway,
            targetValue = maxSway,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (milestone.hasGentleKick) 2200 else 2700,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "stageSway"
        )
        val beat by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 920, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "stageHeartbeat"
        )
        bobPhase = bob
        breathScale = breath
        swayDegrees = sway
        heartbeatPulse = beat
    }

    val stageFrac = ((milestone.halfWeek - 1f) / 39f).coerceIn(0f, 1f)
    val ringAccent = Color(CyclePalette.pregnancyRingColorArgb(stageFrac))

    Box(
        modifier = Modifier.size(containerSize),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.50f
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(
                            ringAccent.copy(alpha = if (isDark) 0.34f else 0.26f),
                            CyclePalette.PregnancyLavender.copy(alpha = if (isDark) 0.14f else 0.10f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = r
                    )
                    val ringBrush = Brush.sweepGradient(
                        colors = listOf(
                            ringAccent.copy(alpha = 0.65f),
                            CyclePalette.PregnancyPeach.copy(alpha = 0.45f),
                            ringAccent.copy(alpha = 0.65f)
                        ),
                        center = c
                    )
                    val ringStroke = Stroke(width = 1.4.dp.toPx())
                    val arcStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    val arcRadius = r * 0.88f
                    val arcTopLeft = Offset(c.x - arcRadius, c.y - arcRadius)
                    val arcSize = androidx.compose.ui.geometry.Size(arcRadius * 2f, arcRadius * 2f)
                    val sweepDeg = 360f * stageFrac.coerceIn(0.03f, 1f)
                    val sparkleR = 2.6.dp.toPx()
                    onDrawBehind {
                        drawCircle(brush = haloBrush, radius = r, center = c)
                        if (visualStyle == PregnancyVisualStyle.FETUS && milestone.hasHeartbeatGlow) {
                            drawCircle(
                                color = Color(0xFFFDE68A).copy(alpha = 0.10f + heartbeatPulse * 0.20f),
                                radius = r * (0.48f + heartbeatPulse * 0.16f),
                                center = c
                            )
                        }
                        drawCircle(
                            color = ringAccent.copy(alpha = 0.22f),
                            radius = arcRadius,
                            center = c,
                            style = ringStroke
                        )
                        drawArc(
                            brush = ringBrush,
                            startAngle = -90f,
                            sweepAngle = sweepDeg,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = arcStroke
                        )
                        if (milestone.isHalfStep) {
                            val angleRad = ((-90f + sweepDeg) * PI / 180.0)
                            val sx = c.x + cos(angleRad).toFloat() * arcRadius
                            val sy = c.y + sin(angleRad).toFloat() * arcRadius
                            drawCircle(
                                color = Color.White.copy(alpha = 0.90f),
                                radius = sparkleR,
                                center = Offset(sx, sy)
                            )
                        }
                    }
                }
        )

        val floatOffsetDp = if (animationsPaused) 0f else sin(bobPhase.toDouble()).toFloat() * 4.5f
        val bounceScale = 1f + tapBounceValue * 0.14f
        val bounceLiftPx = -tapBounceValue * 14f

        val targetDrawable = if (visualStyle == PregnancyVisualStyle.FRUIT) {
            drawableForFruitArt(milestone.fruitArt)
        } else {
            drawableForFetusArt(milestone.fetusArt)
        }
        val targetScale = if (visualStyle == PregnancyVisualStyle.FRUIT) {
            milestone.fruitRelativeScale
        } else {
            milestone.fetusRelativeScale
        }
        val contentDesc = if (visualStyle == PregnancyVisualStyle.FRUIT) {
            "Baby is the size of ${milestone.articlePrefix} ${milestone.fruitName}"
        } else {
            "Fetus at ${milestone.weekLabel}"
        }

        val halfStepTilt = if (milestone.isHalfStep) 6.5f else -3.0f
        val mirrorHalfStepFetus = visualStyle == PregnancyVisualStyle.FETUS && milestone.isHalfStep

        AnimatedContent(
            targetState = Triple(visualStyle, milestone.halfWeek, targetDrawable),
            transitionSpec = {
                (fadeIn(tween(200)) + scaleIn(initialScale = 0.84f, animationSpec = tween(220))) togetherWith
                    (fadeOut(tween(150)) + scaleOut(targetScale = 0.84f, animationSpec = tween(150)))
            },
            label = "pregnancyVisualStyleSwitch"
        ) { (_, _, drawableId) ->
            val totalScale = targetScale * breathScale * bounceScale
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = contentDesc,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(artSize)
                    .graphicsLayer {
                        translationY = floatOffsetDp.dp.toPx() + bounceLiftPx
                        scaleX = if (mirrorHalfStepFetus) -totalScale else totalScale
                        scaleY = totalScale
                        rotationZ = swayDegrees + halfStepTilt
                    }
            )
        }
    }
}

@Composable
private fun HalfWeekTimelineDialog(
    initialHalfWeek: Float,
    visualStyle: PregnancyVisualStyle,
    isDark: Boolean,
    onToggleVisualStyle: () -> Unit,
    onDismiss: () -> Unit
) {
    var sliderHalfWeek by remember(initialHalfWeek) {
        mutableFloatStateOf(initialHalfWeek.coerceIn(4.0f, 40.5f))
    }
    val snappedHalfWeek = ((sliderHalfWeek * 2f).roundToInt() / 2f).coerceIn(4.0f, 40.5f)
    val milestone = remember(snappedHalfWeek) {
        PregnancyCalculator.milestoneForHalfWeek(snappedHalfWeek)
    }
    val stageFrac = ((snappedHalfWeek - 1f) / 39f).coerceIn(0f, 1f)
    val accent = Color(CyclePalette.pregnancyRingColorArgb(stageFrac))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = milestone.weekLabel,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    onClick = onToggleVisualStyle,
                    shape = PregnancyPillShape,
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StyleSwitchChip(
                            label = "Fruit",
                            selected = visualStyle == PregnancyVisualStyle.FRUIT,
                            accentColor = accent,
                            isDark = isDark
                        )
                        StyleSwitchChip(
                            label = "Baby",
                            selected = visualStyle == PregnancyVisualStyle.FETUS,
                            accentColor = accent,
                            isDark = isDark
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedHalfWeekStageVisual(
                    milestone = milestone,
                    visualStyle = visualStyle,
                    isDark = isDark,
                    animationsPaused = false,
                    containerSize = 136.dp,
                    artSize = 108.dp
                )

                Text(
                    text = "${milestone.fruitName}  •  ${milestone.sizeMetric}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = milestone.milestone,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                Slider(
                    value = snappedHalfWeek,
                    onValueChange = { sliderHalfWeek = ((it * 2f).roundToInt() / 2f).coerceIn(4.0f, 40.5f) },
                    valueRange = 4.0f..40.5f,
                    steps = 72,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { sliderHalfWeek = (snappedHalfWeek - 0.5f).coerceAtLeast(4.0f) },
                        enabled = snappedHalfWeek > 4.0f
                    ) {
                        Text("−0.5w", fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Every ½ week (4.0 – 40.5)",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { sliderHalfWeek = (snappedHalfWeek + 0.5f).coerceAtMost(40.5f) },
                        enabled = snappedHalfWeek < 40.5f
                    ) {
                        Text("+0.5w", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun StyleSwitchChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean
) {
    val bg = when {
        selected && isDark -> accentColor.copy(alpha = 0.28f)
        selected && !isDark -> accentColor.copy(alpha = 0.20f)
        else -> Color.Transparent
    }
    val fg = when {
        selected -> accentColor
        isDark -> Color(0xFFB5A7C6)
        else -> Color(0xFF6B5577)
    }
    Box(
        modifier = Modifier
            .clip(PregnancyPillShape)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontFamily = MayaFontFamily,
            fontSize = 9.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
