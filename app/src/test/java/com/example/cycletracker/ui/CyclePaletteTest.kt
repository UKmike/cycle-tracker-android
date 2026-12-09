package com.example.cycletracker.ui

import com.example.cycletracker.domain.CycleCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class CyclePaletteTest {

    @Test
    fun linearLightBlendAvoidsMisleadingGreenAndDarkBlueDetours() {
        // Not Fertile Blue (#38BDF8) <-> Could Be Yellow (#F59E0B) must NOT turn green
        val blueToAmber = CyclePalette.blendArgb(
            CyclePalette.ARGB_BLUE_NOT_FERTILE,
            CyclePalette.ARGB_YELLOW_COULD_BE,
            0.5f
        )
        val rBA = (blueToAmber ushr 16) and 0xFF
        val gBA = (blueToAmber ushr 8) and 0xFF
        val bBA = blueToAmber and 0xFF
        assertTrue(
            "Blue<->Yellow midpoint should not be green-dominant (R=$rBA, G=$gBA, B=$bBA)",
            gBA <= max(rBA, bBA)
        )
        assertTrue("Blue<->Yellow midpoint should stay bright (V=${CyclePalette.rgbToVal(blueToAmber)})",
            CyclePalette.rgbToVal(blueToAmber) >= 0.65f)

        // Period Red (#E11D48) <-> Not Fertile Blue (#38BDF8) must stay bright without dipping into dark blue
        val redToBlue = CyclePalette.blendArgb(
            CyclePalette.ARGB_RED_PERIOD,
            CyclePalette.ARGB_BLUE_NOT_FERTILE,
            0.5f
        )
        val rRB = (redToBlue ushr 16) and 0xFF
        assertTrue("Red<->Blue midpoint should keep warm red presence (R=$rRB)", rRB >= 140)
        assertTrue("Red<->Blue midpoint should stay bright (V=${CyclePalette.rgbToVal(redToBlue)})",
            CyclePalette.rgbToVal(redToBlue) >= 0.68f)
    }

    @Test
    fun smoothCycleRingSamplingStaysBrightAcrossFullCycle() {
        val starts = listOf(
            LocalDate.of(2026, 9, 1),
            LocalDate.of(2026, 9, 29),
            LocalDate.of(2026, 10, 27)
        )
        val model = CycleCalculator.computeModel(starts)
        val colors = CyclePalette.computeCycleDayArgbColors(starts, model)
        assertEquals(28, colors.size)

        // Sample 224 points around the perimeter ring (matching Hero Card & Widget resolution)
        for (step in 0 until colors.size * 8) {
            val dayPos = colors.size * (step + 0.5f) / (colors.size * 8)
            val sampled = CyclePalette.sampleSmoothCycleColorArgb(colors, dayPos)
            val value = CyclePalette.rgbToVal(sampled)
            assertTrue("Step $step darkened unexpectedly (V=$value)", value >= 0.65f)
        }
    }

    @Test
    fun wcagContrastMeetsAaAcrossHeroAndCalendarTokens() {
        val darkHeroBg = CyclePalette.ARGB_WIDGET_BG_MID
        val darkAccents = listOf(
            CyclePalette.ARGB_WIDGET_TEXT_PERIOD,
            CyclePalette.ARGB_WIDGET_TEXT_LIKELY,
            CyclePalette.ARGB_GREEN_LUMINOUS,
            CyclePalette.ARGB_YELLOW_LUMINOUS,
            CyclePalette.ARGB_BLUE_LUMINOUS
        )
        for (accent in darkAccents) {
            val ratio = contrastRatio(accent, darkHeroBg)
            assertTrue("Dark hero accent 0x${accent.toUInt().toString(16)} contrast $ratio < 4.5", ratio >= 4.5)
        }

        val lightHeroBg = CyclePalette.ARGB_HERO_LIGHT_MID
        val lightAccents = listOf(
            CyclePalette.ARGB_LIGHT_ACCENT_PERIOD,
            CyclePalette.ARGB_LIGHT_ACCENT_LIKELY,
            CyclePalette.ARGB_LIGHT_ACCENT_FERTILE,
            CyclePalette.ARGB_LIGHT_ACCENT_COULD_BE,
            CyclePalette.ARGB_LIGHT_ACCENT_NOT_FERTILE
        )
        for (accent in lightAccents) {
            val ratio = contrastRatio(accent, lightHeroBg)
            assertTrue("Light hero accent 0x${accent.toUInt().toString(16)} contrast $ratio < 4.5", ratio >= 4.5)
        }

        // Verify tonal calendar cell text/background pairs meet >= 4.5:1 WCAG AA in both themes
        val calendarPairs = listOf(
            CyclePalette.CalendarPeriodText.value.shr(32).toInt() to CyclePalette.CalendarPeriod.value.shr(32).toInt(),
            CyclePalette.CalendarPredictedText.value.shr(32).toInt() to CyclePalette.CalendarPredictedDark.value.shr(32).toInt(),
            CyclePalette.CalendarPredictedText.value.shr(32).toInt() to CyclePalette.CalendarPredictedLight.value.shr(32).toInt(),
            CyclePalette.CalendarFertileText.value.shr(32).toInt() to CyclePalette.CalendarFertile.value.shr(32).toInt(),
            CyclePalette.CalendarCouldBeText.value.shr(32).toInt() to CyclePalette.CalendarCouldBe.value.shr(32).toInt(),
            CyclePalette.CalendarNotFertileText.value.shr(32).toInt() to CyclePalette.CalendarNotFertile.value.shr(32).toInt()
        )
        for ((fg, bg) in calendarPairs) {
            val ratio = contrastRatio(fg, bg)
            assertTrue("Calendar pair contrast $ratio < 4.5", ratio >= 4.5)
        }
    }

    @Test
    fun middayStageTransitionRulesPreserved() {
        val start = LocalDate.of(2026, 11, 1)
        val starts = listOf(start)
        val model = CycleCalculator.computeModel(starts)
        // Day 5 (Nov 5) is last day of 5-day period, Day 6 (Nov 6) is Not Fertile -> smooth boundary
        val day5 = CycleCalculator.classifyDate(start.plusDays(4), starts, model)
        val day6 = CycleCalculator.classifyDate(start.plusDays(5), starts, model)
        val day7 = CycleCalculator.classifyDate(start.plusDays(6), starts, model)

        assertTrue(CyclePalette.hasSmoothStageTransition(day5, day6))
        assertFalse(CyclePalette.hasSmoothStageTransition(day6, day7))
        assertNotNull(CyclePalette.resolveMidStageTransition(day5, day6, day7, hasData = true, nowTime = LocalTime.of(9, 0)))
        assertNull(CyclePalette.resolveMidStageTransition(day5, day6, day7, hasData = true, nowTime = LocalTime.of(15, 0)))
    }

    @Test
    fun circularMarkerDeltaFollowsShortestArcAcrossCycleBoundary() {
        // Early period start: Day 24/28 (~0.84) -> Day 1/28 (~0.02) travels clockwise (+0.18) across Day 1 tick
        assertEquals(0.18f, CyclePalette.shortestCircularDelta(0.84f, 0.02f), 1e-4f)
        // Undo early period start: Day 1/28 (~0.02) -> Day 24/28 (~0.84) travels counter-clockwise (-0.18)
        assertEquals(-0.18f, CyclePalette.shortestCircularDelta(0.02f, 0.84f), 1e-4f)
        // Normal forward step: 0.20 -> 0.45 travels clockwise (+0.25)
        assertEquals(0.25f, CyclePalette.shortestCircularDelta(0.20f, 0.45f), 1e-4f)
        // Unwrapped spring overshoot input normalizes cleanly
        assertEquals(0.0f, CyclePalette.shortestCircularDelta(1.02f, 0.02f), 1e-4f)
    }

    @Test
    fun ringLayoutExtractsAndMorphsPhaseBoundariesSmoothly() {
        val start = LocalDate.of(2026, 9, 1)
        val colors28 = CyclePalette.computeCycleDayArgbColors(listOf(start), CycleCalculator.computeModel(listOf(start)))
        val layout28 = CyclePalette.extractRingLayout(colors28)
        assertEquals(5f / 28f, layout28.periodEnd, 1e-4f)
        assertEquals(11f / 28f, layout28.fertileStart, 1e-4f)
        assertEquals(15f / 28f, layout28.fertileEnd, 1e-4f)

        val shortStarts = listOf(start, start.plusDays(24))
        val colors24 = CyclePalette.computeCycleDayArgbColors(shortStarts, CycleCalculator.computeModel(shortStarts))
        val layout24 = CyclePalette.extractRingLayout(colors24)
        val mid = CyclePalette.lerpRingLayout(layout28, layout24, 0.5f)
        assertTrue(mid.periodEnd > layout28.periodEnd && mid.periodEnd < layout24.periodEnd)
        assertTrue(mid.fertileStart < layout28.fertileStart && mid.fertileStart > layout24.fertileStart)

        // Smooth sampling across the morphed layout stays bright with no dark dips
        for (i in 0 until 112) {
            val u = (i + 0.5f) / 112f
            val sampled = CyclePalette.sampleSmoothLayoutColorArgb(mid, u)
            assertTrue("Morphed ring sample darkened unexpectedly", CyclePalette.rgbToVal(sampled) >= 0.65f)
        }
    }

    private fun contrastRatio(argb1: Int, argb2: Int): Double {
        val l1 = relativeLuminance(argb1)
        val l2 = relativeLuminance(argb2)
        val bright = max(l1, l2)
        val dark = min(l1, l2)
        return (bright + 0.05) / (dark + 0.05)
    }

    private fun relativeLuminance(argb: Int): Double {
        fun channel(v: Int): Double {
            val s = v / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        val r = channel((argb ushr 16) and 0xFF)
        val g = channel((argb ushr 8) and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
}
