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
    fun hueShiftedBlendEliminatesMuddyMidpointsBetweenOpposingPhases() {
        // Period Crimson (#E11D48) <-> Not Fertile Cyan (#38BDF8) must ignite into vibrant violet
        val periodToBlue = CyclePalette.blendArgb(
            CyclePalette.ARGB_RED_PERIOD,
            CyclePalette.ARGB_BLUE_NOT_FERTILE,
            0.5f
        )
        val violetHue = CyclePalette.rgbToHue(periodToBlue)
        val violetSat = CyclePalette.rgbToSat(periodToBlue)
        val violetVal = CyclePalette.rgbToVal(periodToBlue)
        assertTrue("Expected electric violet hue (240..305), was $violetHue", violetHue in 240f..305f)
        assertTrue("Expected vibrant saturation >= 0.70 (no muddy gray), was $violetSat", violetSat >= 0.70f)
        assertTrue("Expected luminous value >= 0.85, was $violetVal", violetVal >= 0.85f)

        // Not Fertile Cyan (#38BDF8) <-> Could Be Amber (#F59E0B) must stay vivid aqua-green (not chalky)
        val blueToAmber = CyclePalette.blendArgb(
            CyclePalette.ARGB_BLUE_NOT_FERTILE,
            CyclePalette.ARGB_YELLOW_COULD_BE,
            0.5f
        )
        assertTrue("Expected vibrant saturation >= 0.75, was ${CyclePalette.rgbToSat(blueToAmber)}",
            CyclePalette.rgbToSat(blueToAmber) >= 0.75f)
        assertTrue("Expected bright value >= 0.90, was ${CyclePalette.rgbToVal(blueToAmber)}",
            CyclePalette.rgbToVal(blueToAmber) >= 0.90f)
    }

    @Test
    fun smoothCycleRingSamplingStaysVibrantAcrossFullCycle() {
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
            val sat = CyclePalette.rgbToSat(sampled)
            val value = CyclePalette.rgbToVal(sampled)
            assertTrue("Step $step desaturated into mud (S=$sat)", sat >= 0.65f)
            assertTrue("Step $step darkened into mud (V=$value)", value >= 0.70f)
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
            CyclePalette.CalendarPeriodTextDark.value.shr(32).toInt() to CyclePalette.CalendarPeriodDark.value.shr(32).toInt(),
            CyclePalette.CalendarPredictedTextDark.value.shr(32).toInt() to CyclePalette.CalendarPredictedDark.value.shr(32).toInt(),
            CyclePalette.CalendarFertileTextDark.value.shr(32).toInt() to CyclePalette.CalendarFertileDark.value.shr(32).toInt(),
            CyclePalette.CalendarCouldBeTextDark.value.shr(32).toInt() to CyclePalette.CalendarCouldBeDark.value.shr(32).toInt(),
            CyclePalette.CalendarNotFertileTextDark.value.shr(32).toInt() to CyclePalette.CalendarNotFertileDark.value.shr(32).toInt(),
            CyclePalette.CalendarPeriodTextLight.value.shr(32).toInt() to CyclePalette.CalendarPeriodLight.value.shr(32).toInt(),
            CyclePalette.CalendarPredictedTextLight.value.shr(32).toInt() to CyclePalette.CalendarPredictedLight.value.shr(32).toInt(),
            CyclePalette.CalendarFertileTextLight.value.shr(32).toInt() to CyclePalette.CalendarFertileLight.value.shr(32).toInt(),
            CyclePalette.CalendarCouldBeTextLight.value.shr(32).toInt() to CyclePalette.CalendarCouldBeLight.value.shr(32).toInt(),
            CyclePalette.CalendarNotFertileTextLight.value.shr(32).toInt() to CyclePalette.CalendarNotFertileLight.value.shr(32).toInt()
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
