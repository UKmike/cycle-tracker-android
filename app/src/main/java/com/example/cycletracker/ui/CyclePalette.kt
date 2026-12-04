package com.example.cycletracker.ui

import androidx.compose.ui.graphics.Color
import com.example.cycletracker.domain.CycleCalculator
import com.example.cycletracker.domain.CycleModel
import com.example.cycletracker.domain.DayClassification
import com.example.cycletracker.domain.FertilityStatus
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Shared hue-shifted AI-era color palette, perceptual "1 + 1 = 3" cycle ring blending,
 * tonal calendar wash tokens, and thread-safe date formatters used by both the Compose UI
 * and [com.example.cycletracker.widget.CycleWidgetProvider].
 */
object CyclePalette {

    // Core phase ARGB ints (compile-time constants — zero Color.parseColor() overhead)
    // Hue-shifted high-luminance counterparts avoid chalky tints and muddy blends while
    // preserving >= 4.5:1 WCAG AA contrast for primary text on phase surfaces.
    const val ARGB_GREEN_FERTILE: Int = 0xFF047857.toInt()
    const val ARGB_GREEN_BRIGHT: Int = 0xFF10B981.toInt()
    const val ARGB_GREEN_LUMINOUS: Int = 0xFF34D399.toInt()
    const val ARGB_GREEN_MINT_GLOW: Int = 0xFF5EEAD4.toInt()
    const val ARGB_GREEN_DARK: Int = 0xFF065F46.toInt()

    const val ARGB_YELLOW_COULD_BE: Int = 0xFFF59E0B.toInt()
    const val ARGB_YELLOW_LUMINOUS: Int = 0xFFFDE047.toInt()
    const val ARGB_YELLOW_DEEP: Int = 0xFFD97706.toInt()

    const val ARGB_BLUE_NOT_FERTILE: Int = 0xFF38BDF8.toInt()
    const val ARGB_BLUE_LUMINOUS: Int = 0xFF67E8F9.toInt()
    const val ARGB_BLUE_DEEP: Int = 0xFF2563EB.toInt()
    const val ARGB_BLUE_PERIWINKLE: Int = 0xFF818CF8.toInt()

    const val ARGB_RED_PERIOD: Int = 0xFFE11D48.toInt()
    const val ARGB_RED_LUMINOUS: Int = 0xFFFF6B8B.toInt()
    const val ARGB_RED_DEEP: Int = 0xFF9F1239.toInt()
    const val ARGB_RED_PREDICTED: Int = 0xFFFF8FA3.toInt()

    // Radical Simplicity obsidian backdrop gradient (shared by Hero Card dark & Home Widget)
    const val ARGB_WIDGET_BG_START: Int = 0xFF191D26.toInt()
    const val ARGB_WIDGET_BG_MID: Int = 0xFF10131A.toInt()
    const val ARGB_WIDGET_BG_END: Int = 0xFF090B10.toInt()

    // Luminous mist backdrop gradient (Hero Card light theme)
    const val ARGB_HERO_LIGHT_START: Int = 0xFFFFFFFF.toInt()
    const val ARGB_HERO_LIGHT_MID: Int = 0xFFF8FAFC.toInt()
    const val ARGB_HERO_LIGHT_END: Int = 0xFFF1F5F9.toInt()

    // Widget & Dark Hero text accents (all >= 6:1 contrast on #10131A obsidian)
    const val ARGB_WIDGET_TEXT_PERIOD: Int = 0xFFFF6B8B.toInt()
    const val ARGB_WIDGET_FOOTER_PERIOD: Int = 0xFFFDA4AF.toInt()
    const val ARGB_WIDGET_TEXT_LIKELY: Int = 0xFFFFA3B5.toInt()
    const val ARGB_WIDGET_FOOTER_LIKELY: Int = 0xFFFF8FA3.toInt()
    const val ARGB_WIDGET_FOOTER_FERTILE: Int = 0xFF6EE7B7.toInt()
    const val ARGB_WIDGET_FOOTER_COULD_BE: Int = 0xFFFDE68A.toInt()
    const val ARGB_WIDGET_FOOTER_NOT_FERTILE: Int = 0xFFA5F3FC.toInt()

    // Light Hero phase accents (all >= 4.6:1 contrast on #FFFFFF / #F8FAFC)
    const val ARGB_LIGHT_ACCENT_PERIOD: Int = 0xFFBE123C.toInt()
    const val ARGB_LIGHT_ACCENT_LIKELY: Int = 0xFFD41645.toInt()
    const val ARGB_LIGHT_ACCENT_FERTILE: Int = 0xFF047857.toInt()
    const val ARGB_LIGHT_ACCENT_COULD_BE: Int = 0xFFB45309.toInt()
    const val ARGB_LIGHT_ACCENT_NOT_FERTILE: Int = 0xFF0369A1.toInt()

    // Bioluminescent day-marker halo & dot pairs (hue-shifted luminous halos)
    const val ARGB_HALO_PERIOD: Int = 0xFFFF9EB5.toInt()
    const val ARGB_DOT_PERIOD: Int = 0xFFE11D48.toInt()
    const val ARGB_HALO_FERTILE: Int = 0xFF5EEAD4.toInt()
    const val ARGB_DOT_FERTILE: Int = 0xFF047857.toInt()
    const val ARGB_HALO_COULD_BE: Int = 0xFFFEF08A.toInt()
    const val ARGB_DOT_COULD_BE: Int = 0xFFD97706.toInt()
    const val ARGB_HALO_NOT_FERTILE: Int = 0xFFA5F3FC.toInt()
    const val ARGB_DOT_NOT_FERTILE: Int = 0xFF0284C7.toInt()

    // Compose Color counterparts
    val GreenFertile = Color(ARGB_GREEN_FERTILE)
    val GreenBright = Color(ARGB_GREEN_BRIGHT)
    val GreenLuminous = Color(ARGB_GREEN_LUMINOUS)
    val GreenMintGlow = Color(ARGB_GREEN_MINT_GLOW)
    val GreenDark = Color(ARGB_GREEN_DARK)

    val YellowCouldBe = Color(ARGB_YELLOW_COULD_BE)
    val YellowLuminous = Color(ARGB_YELLOW_LUMINOUS)
    val YellowDeep = Color(ARGB_YELLOW_DEEP)

    val BlueNotFertile = Color(ARGB_BLUE_NOT_FERTILE)
    val BlueLuminous = Color(ARGB_BLUE_LUMINOUS)
    val BlueDeep = Color(ARGB_BLUE_DEEP)
    val BluePeriwinkle = Color(ARGB_BLUE_PERIWINKLE)

    val RedPeriod = Color(ARGB_RED_PERIOD)
    val RedLuminous = Color(ARGB_RED_LUMINOUS)
    val RedDeep = Color(ARGB_RED_DEEP)
    val RedPredicted = Color(ARGB_RED_PREDICTED)

    // Hue-shifted trend magenta accent (History spline end-cap)
    val MagentaGlow = Color(0xFFE879F9)

    // Hero surfaces
    val ObsidianStart = Color(ARGB_WIDGET_BG_START)
    val ObsidianMid = Color(ARGB_WIDGET_BG_MID)
    val ObsidianEnd = Color(ARGB_WIDGET_BG_END)
    val HeroLightStart = Color(ARGB_HERO_LIGHT_START)
    val HeroLightMid = Color(ARGB_HERO_LIGHT_MID)
    val HeroLightEnd = Color(ARGB_HERO_LIGHT_END)

    // Bright, colourful hue-shifted calendar cell fills & high-contrast inks
    // (Dark & Light both stay vivid so dates pop against the muted Radical Simplicity canvas)
    val CalendarPeriodDark = Color(0xFFE11D48)
    val CalendarPeriodGlowDark = Color(0xFFFF4D73)
    val CalendarPeriodTextDark = Color(0xFFFFFFFF)
    val CalendarPredictedDark = Color(0xFFFF8FA3)
    val CalendarPredictedGlowDark = Color(0xFFFFB3C1)
    val CalendarPredictedBorderDark = Color(0xFFBE123C)
    val CalendarPredictedTextDark = Color(0xFF5C0B22)
    val CalendarFertileDark = Color(0xFF10B981)
    val CalendarFertileGlowDark = Color(0xFF34D399)
    val CalendarFertileTextDark = Color(0xFF022C22)
    val CalendarCouldBeDark = Color(0xFFF59E0B)
    val CalendarCouldBeGlowDark = Color(0xFFFDE047)
    val CalendarCouldBeTextDark = Color(0xFF451A03)
    val CalendarNotFertileDark = Color(0xFF38BDF8)
    val CalendarNotFertileGlowDark = Color(0xFF67E8F9)
    val CalendarNotFertileTextDark = Color(0xFF082F49)

    val CalendarPeriodLight = Color(0xFFE11D48)
    val CalendarPeriodGlowLight = Color(0xFFFF4D73)
    val CalendarPeriodTextLight = Color(0xFFFFFFFF)
    val CalendarPredictedLight = Color(0xFFFF99AC)
    val CalendarPredictedGlowLight = Color(0xFFFFB8C6)
    val CalendarPredictedBorderLight = Color(0xFFBE123C)
    val CalendarPredictedTextLight = Color(0xFF5C0B22)
    val CalendarFertileLight = Color(0xFF10B981)
    val CalendarFertileGlowLight = Color(0xFF34D399)
    val CalendarFertileTextLight = Color(0xFF022C22)
    val CalendarCouldBeLight = Color(0xFFF59E0B)
    val CalendarCouldBeGlowLight = Color(0xFFFDE047)
    val CalendarCouldBeTextLight = Color(0xFF451A03)
    val CalendarNotFertileLight = Color(0xFF38BDF8)
    val CalendarNotFertileGlowLight = Color(0xFF67E8F9)
    val CalendarNotFertileTextLight = Color(0xFF082F49)

    // Thread-safe shared formatters
    val SHORT_DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")
    val SELECTED_DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
    val MONTH_YEAR_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    val AXIS_DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM yy")
    val HISTORY_DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    fun computeCycleDayArgbColors(
        periodStarts: List<LocalDate>,
        model: CycleModel,
        periodLength: Int = CycleCalculator.DEFAULT_PERIOD_LENGTH
    ): IntArray {
        if (!model.hasData || periodStarts.isEmpty()) return IntArray(0)
        val cycleStart = periodStarts.last()
        val cycleLen = model.averageCycleLength.coerceAtLeast(1)
        val days = CycleCalculator.classifyRange(
            startDate = cycleStart,
            dayCount = cycleLen,
            periodStarts = periodStarts,
            model = model,
            periodLength = periodLength
        )
        return IntArray(days.size) { idx ->
            val dayInfo = days[idx]
            when {
                dayInfo.isLoggedPeriod -> ARGB_RED_PERIOD
                dayInfo.fertility == FertilityStatus.FERTILE -> ARGB_GREEN_BRIGHT
                dayInfo.fertility == FertilityStatus.COULD_BE_FERTILE -> ARGB_YELLOW_COULD_BE
                else -> ARGB_BLUE_NOT_FERTILE
            }
        }
    }

    enum class VisualStage {
        LOGGED_PERIOD,
        PREDICTED_PERIOD,
        FERTILE,
        COULD_BE_FERTILE,
        NOT_FERTILE
    }

    fun visualStage(info: DayClassification): VisualStage = when {
        info.isLoggedPeriod -> VisualStage.LOGGED_PERIOD
        info.isPredictedPeriod -> VisualStage.PREDICTED_PERIOD
        info.fertility == FertilityStatus.FERTILE -> VisualStage.FERTILE
        info.fertility == FertilityStatus.COULD_BE_FERTILE -> VisualStage.COULD_BE_FERTILE
        else -> VisualStage.NOT_FERTILE
    }

    data class MidStageTransition(
        val partnerInfo: DayClassification,
        /** -1 when blending with yesterday (00:00..11:59), +1 when blending with tomorrow (12:00..23:59). */
        val dayDirection: Int
    )

    /**
     * True when [dayBefore] transitions smoothly into a different visual stage on [dayAfter],
     * matching the faded calendar boundaries (skipping the sharp non-period -> period boundary).
     */
    fun hasSmoothStageTransition(
        dayBefore: DayClassification,
        dayAfter: DayClassification
    ): Boolean {
        if (visualStage(dayBefore) == visualStage(dayAfter)) return false
        if (!dayBefore.isAnyPeriod && dayAfter.isAnyPeriod) return false
        return true
    }

    /**
     * Resolves the active mid-stage transition for [todayInfo] at [nowTime]:
     * - 00:00..11:59 on the day after a smooth transition -> blends with [yesterdayInfo] (-1)
     * - 12:00..23:59 on the day before a smooth transition -> blends with [tomorrowInfo] (+1)
     */
    fun resolveMidStageTransition(
        yesterdayInfo: DayClassification,
        todayInfo: DayClassification,
        tomorrowInfo: DayClassification,
        hasData: Boolean,
        nowTime: LocalTime = LocalTime.now()
    ): MidStageTransition? {
        if (!hasData) return null
        val afterNoon = !nowTime.isBefore(LocalTime.NOON)
        return when {
            !afterNoon && hasSmoothStageTransition(yesterdayInfo, todayInfo) ->
                MidStageTransition(partnerInfo = yesterdayInfo, dayDirection = -1)
            afterNoon && hasSmoothStageTransition(todayInfo, tomorrowInfo) ->
                MidStageTransition(partnerInfo = tomorrowInfo, dayDirection = +1)
            else -> null
        }
    }

    /**
     * True when today requires a 12:00 PM refresh (either leaving an incoming morning mid-stage
     * or entering an outgoing afternoon mid-stage).
     */
    fun needsMiddayRefresh(
        yesterdayInfo: DayClassification,
        todayInfo: DayClassification,
        tomorrowInfo: DayClassification,
        hasData: Boolean
    ): Boolean {
        if (!hasData) return false
        return hasSmoothStageTransition(yesterdayInfo, todayInfo) ||
            hasSmoothStageTransition(todayInfo, tomorrowInfo)
    }

    /**
     * Computes the next refresh epoch millis: today at 12:00 PM if [needsMiddayRefreshToday] is true
     * and it is currently before midday; otherwise tomorrow at 00:00 AM.
     */
    fun computeNextRefreshMillis(
        needsMiddayRefreshToday: Boolean,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Long {
        val target = if (needsMiddayRefreshToday && now.toLocalTime().isBefore(LocalTime.NOON)) {
            now.toLocalDate().atTime(LocalTime.NOON).atZone(now.zone)
        } else {
            now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
        }
        return target.toInstant().toEpochMilli()
    }

    /**
     * Physically-accurate gamma-2.0 linear-light RGB blend.
     * Avoids both the dark dip of naive sRGB blending and the misleading hue-wheel detours
     * of HSV blending (e.g., Blue <-> Yellow never passes through Fertile Green, and
     * Red <-> Blue stays bright soft rose-lilac instead of dipping into dark blue).
     */
    fun blendArgb(a: Int, b: Int, t: Float = 0.5f): Int {
        val clampedT = t.coerceIn(0f, 1f)
        if (clampedT <= 0.001f || a == b) return a
        if (clampedT >= 0.999f) return b

        val inv = 1f - clampedT
        val alpha = (((a ushr 24) and 0xFF) * inv + ((b ushr 24) and 0xFF) * clampedT)
            .roundToInt().coerceIn(0, 255)

        val rA = ((a ushr 16) and 0xFF) / 255f
        val gA = ((a ushr 8) and 0xFF) / 255f
        val bA = (a and 0xFF) / 255f
        val rB = ((b ushr 16) and 0xFF) / 255f
        val gB = ((b ushr 8) and 0xFF) / 255f
        val bB = (b and 0xFF) / 255f

        val r = (kotlin.math.sqrt((rA * rA * inv + rB * rB * clampedT).coerceAtLeast(0f)) * 255f)
            .roundToInt().coerceIn(0, 255)
        val g = (kotlin.math.sqrt((gA * gA * inv + gB * gB * clampedT).coerceAtLeast(0f)) * 255f)
            .roundToInt().coerceIn(0, 255)
        val bl = (kotlin.math.sqrt((bA * bA * inv + bB * bB * clampedT).coerceAtLeast(0f)) * 255f)
            .roundToInt().coerceIn(0, 255)

        return (alpha shl 24) or (r shl 16) or (g shl 8) or bl
    }

    fun markerColorsArgb(phaseArgb: Int, nextPhaseArgb: Int? = null): Long {
        val base = singleMarkerColorsArgb(phaseArgb)
        if (nextPhaseArgb == null || nextPhaseArgb == phaseArgb) return base
        val next = singleMarkerColorsArgb(nextPhaseArgb)
        val halo = blendArgb(unpackHalo(base), unpackHalo(next), 0.5f)
        val dot = blendArgb(unpackDot(base), unpackDot(next), 0.5f)
        return (halo.toLong() shl 32) or (dot.toLong() and 0xFFFFFFFFL)
    }

    private fun singleMarkerColorsArgb(phaseArgb: Int): Long {
        val halo: Int
        val dot: Int
        when (phaseArgb) {
            ARGB_RED_PERIOD -> {
                halo = ARGB_HALO_PERIOD
                dot = ARGB_DOT_PERIOD
            }
            ARGB_GREEN_FERTILE, ARGB_GREEN_BRIGHT -> {
                halo = ARGB_HALO_FERTILE
                dot = ARGB_DOT_FERTILE
            }
            ARGB_YELLOW_COULD_BE -> {
                halo = ARGB_HALO_COULD_BE
                dot = ARGB_DOT_COULD_BE
            }
            else -> {
                halo = ARGB_HALO_NOT_FERTILE
                dot = ARGB_DOT_NOT_FERTILE
            }
        }
        return (halo.toLong() shl 32) or (dot.toLong() and 0xFFFFFFFFL)
    }

    fun unpackHalo(packed: Long): Int = (packed ushr 32).toInt()
    fun unpackDot(packed: Long): Int = packed.toInt()

    /**
     * Pure-Kotlin raised-cosine gamma-2.0 linear-light color blender over primitive [IntArray]
     * ARGB colors (works identically on Android and JVM unit tests with zero heap allocations).
     * Keeps each cycle phase vivid and transitions smoothly without introducing misleading
     * intermediate hues (such as green between blue and yellow, or dark blue between red and blue).
     */
    fun sampleSmoothCycleColorArgb(
        colors: IntArray,
        dayPos: Float,
        blendRadius: Float = 1.15f
    ): Int {
        val count = colors.size
        if (count == 0) return 0
        var wSum = 0f
        var r2Sum = 0f
        var g2Sum = 0f
        var b2Sum = 0f
        val startIdx = max(0, (dayPos - blendRadius).toInt())
        val endIdx = min(count - 1, (dayPos + blendRadius).toInt() + 1)
        for (i in startIdx..endIdx) {
            val center = i + 0.5f
            val dist = abs(dayPos - center)
            if (dist <= blendRadius) {
                val weight = 0.5f * (1f + cos((PI * dist / blendRadius).toFloat()))
                val c = colors[i]
                val r = ((c ushr 16) and 0xFF) / 255f
                val g = ((c ushr 8) and 0xFF) / 255f
                val b = (c and 0xFF) / 255f
                r2Sum += r * r * weight
                g2Sum += g * g * weight
                b2Sum += b * b * weight
                wSum += weight
            }
        }
        if (wSum <= 0f) return colors[dayPos.toInt().coerceIn(0, count - 1)]

        val r = (kotlin.math.sqrt((r2Sum / wSum).coerceAtLeast(0f)) * 255f).roundToInt().coerceIn(0, 255)
        val g = (kotlin.math.sqrt((g2Sum / wSum).coerceAtLeast(0f)) * 255f).roundToInt().coerceIn(0, 255)
        val bl = (kotlin.math.sqrt((b2Sum / wSum).coerceAtLeast(0f)) * 255f).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or bl
    }

    internal fun rgbToVal(argb: Int): Float {
        val r = ((argb ushr 16) and 0xFF) / 255f
        val g = ((argb ushr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        return max(r, max(g, b))
    }
}
