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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.cycletracker.R
import com.example.cycletracker.domain.BabyStage
import com.example.cycletracker.domain.PregnancyProgress
import com.example.cycletracker.domain.PregnancyVisualStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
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
    fontSize = 36.sp,
    fontWeight = FontWeight.ExtraBold,
    lineHeight = 38.sp,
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
internal fun drawableForBabyStage(
    stage: BabyStage,
    visualStyle: PregnancyVisualStyle = PregnancyVisualStyle.FRUIT
): Int = when (visualStyle) {
    PregnancyVisualStyle.FRUIT -> when (stage) {
        BabyStage.POPPY_SEED -> R.drawable.baby_stage_01_poppy
        BabyStage.BLUEBERRY -> R.drawable.baby_stage_02_blueberry
        BabyStage.RASPBERRY -> R.drawable.baby_stage_03_raspberry
        BabyStage.STRAWBERRY -> R.drawable.baby_stage_04_strawberry
        BabyStage.LIME -> R.drawable.baby_stage_05_lime
        BabyStage.AVOCADO -> R.drawable.baby_stage_06_avocado
        BabyStage.BANANA -> R.drawable.baby_stage_07_banana
        BabyStage.CORN_COB -> R.drawable.baby_stage_08_corn
        BabyStage.EGGPLANT -> R.drawable.baby_stage_09_eggplant
        BabyStage.BUTTERNUT_SQUASH -> R.drawable.baby_stage_10_squash
        BabyStage.PINEAPPLE -> R.drawable.baby_stage_11_pineapple
        BabyStage.WATERMELON -> R.drawable.baby_stage_12_watermelon
    }
    PregnancyVisualStyle.FETUS -> when (stage) {
        BabyStage.POPPY_SEED -> R.drawable.fetus_stage_01
        BabyStage.BLUEBERRY -> R.drawable.fetus_stage_02
        BabyStage.RASPBERRY -> R.drawable.fetus_stage_03
        BabyStage.STRAWBERRY -> R.drawable.fetus_stage_04
        BabyStage.LIME -> R.drawable.fetus_stage_05
        BabyStage.AVOCADO -> R.drawable.fetus_stage_06
        BabyStage.BANANA -> R.drawable.fetus_stage_07
        BabyStage.CORN_COB -> R.drawable.fetus_stage_08
        BabyStage.EGGPLANT -> R.drawable.fetus_stage_09
        BabyStage.BUTTERNUT_SQUASH -> R.drawable.fetus_stage_10
        BabyStage.PINEAPPLE -> R.drawable.fetus_stage_11
        BabyStage.WATERMELON -> R.drawable.fetus_stage_12
    }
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
    val animationsPaused = rememberPauseAnimations(isObscured = pauseAnimations)

    val primaryTextColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryTextColor = if (isDark) Color(0xFFE2D9EC) else Color(0xFF3B2A42)
    val footerTextColor = if (isDark) Color(0xFFB5A7C6) else Color(0xFF6B5577)

    val isInDueRange = !progress.asOfDate.isBefore(progress.info.dueDateRangeStart) &&
        !progress.asOfDate.isAfter(progress.info.dueDateRangeEnd)
    val activeBandColor = when {
        isInDueRange -> CyclePalette.DueRange
        progress.trimester == 1 -> CyclePalette.Trimester1
        progress.trimester == 2 -> CyclePalette.Trimester2
        else -> CyclePalette.Trimester3
    }
    val activeBandDarkColor = when {
        isInDueRange -> CyclePalette.DueRangeDark
        progress.trimester == 1 -> CyclePalette.Trimester1Dark
        progress.trimester == 2 -> CyclePalette.Trimester2Dark
        else -> CyclePalette.Trimester3Dark
    }
    val pillAccent = if (isDark) activeBandColor else activeBandDarkColor
    val pillBgColor = if (isDark) pillAccent.copy(alpha = 0.20f) else pillAccent.copy(alpha = 0.13f)
    val ringBackingColor = MaterialTheme.colorScheme.background

    val bobPhase: Float
    val breathScale: Float
    val swayDegrees: Float
    val wavePhase: Float
    val pulseProgress: Float

    if (animationsPaused) {
        bobPhase = 0f
        breathScale = 1f
        swayDegrees = 0f
        wavePhase = 0f
        pulseProgress = 1f
    } else {
        val infinite = rememberInfiniteTransition(label = "pregnancyHero")
        val bob by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "babyBob"
        )
        val breath by infinite.animateFloat(
            initialValue = 0.965f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "babyBreath"
        )
        val sway by infinite.animateFloat(
            initialValue = -3.2f,
            targetValue = 3.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "babySway"
        )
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
        bobPhase = bob
        breathScale = breath
        swayDegrees = sway
        wavePhase = wave
        pulseProgress = pulse
    }

    val tapScope = rememberCoroutineScope()
    val tapBounce = remember { Animatable(0f) }
    var bounceJob by remember { mutableStateOf<Job?>(null) }

    val stage = progress.stage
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

                        // Soft gentle luminous tide along bottom edge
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

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Week ${progress.displayWeek}",
                            color = primaryTextColor,
                            style = PregnancyWeekStyle,
                            maxLines = 1
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    val subtitleLine = if (visualStyle == PregnancyVisualStyle.FRUIT) {
                        "Size of ${stage.articlePrefix} ${stage.sizeName} (${stage.sizeMetric})"
                    } else {
                        "${stage.milestone} (${stage.sizeMetric})"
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

                // Animated baby-size / fetus illustration in a soft luminous halo + style switcher
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier.size(90.dp),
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
                                            CyclePalette.PregnancyPeach.copy(alpha = if (isDark) 0.34f else 0.28f),
                                            CyclePalette.PregnancyLavender.copy(alpha = if (isDark) 0.16f else 0.12f),
                                            Color.Transparent
                                        ),
                                        center = c,
                                        radius = r
                                    )
                                    val ringBrush = Brush.sweepGradient(
                                        colors = listOf(
                                            CyclePalette.PregnancyPeach.copy(alpha = 0.55f),
                                            CyclePalette.PregnancyRose.copy(alpha = 0.45f),
                                            CyclePalette.PregnancyLavender.copy(alpha = 0.55f),
                                            CyclePalette.PregnancyPeach.copy(alpha = 0.55f)
                                        ),
                                        center = c
                                    )
                                    val ringStroke = Stroke(width = 1.4.dp.toPx())
                                    onDrawBehind {
                                        drawCircle(brush = haloBrush, radius = r, center = c)
                                        drawCircle(
                                            brush = ringBrush,
                                            radius = r * 0.88f,
                                            center = c,
                                            style = ringStroke
                                        )
                                    }
                                }
                        )

                        val floatOffsetDp = if (animationsPaused) 0f else sin(bobPhase.toDouble()).toFloat() * 4.5f
                        val bounceScale = 1f + tapBounce.value * 0.14f
                        val bounceLiftPx = -tapBounce.value * 14f

                        AnimatedContent(
                            targetState = visualStyle,
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.86f, animationSpec = tween(220))) togetherWith
                                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.86f, animationSpec = tween(180)))
                            },
                            label = "pregnancyVisualStyleSwitch"
                        ) { style ->
                            Image(
                                painter = painterResource(id = drawableForBabyStage(stage, style)),
                                contentDescription = if (style == PregnancyVisualStyle.FRUIT) {
                                    "Baby is the size of ${stage.articlePrefix} ${stage.sizeName}"
                                } else {
                                    "Fetus development stage at week ${progress.displayWeek}"
                                },
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(72.dp)
                                    .graphicsLayer {
                                        translationY = floatOffsetDp.dp.toPx() + bounceLiftPx
                                        scaleX = breathScale * bounceScale
                                        scaleY = breathScale * bounceScale
                                        rotationZ = swayDegrees
                                    }
                            )
                        }
                    }

                    // Compact Fruit / Baby mode switcher pill
                    Surface(
                        onClick = onToggleVisualStyle,
                        shape = PregnancyPillShape,
                        color = if (isDark) Color.White.copy(alpha = 0.10f) else CyclePalette.PregnancyRose.copy(alpha = 0.12f)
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

        // Perimeter 40-week pregnancy progress ring with distinct Trimester 1 / 2 / 3 & Due Range bands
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
                    val progressFrac = progress.progressFraction.coerceIn(0.01f, 1f)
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
