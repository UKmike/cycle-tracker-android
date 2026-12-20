package com.example.cycletracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PregnancyCalculatorTest {

    @Test
    fun estimatesFrom28DayCycleAfterMissedPeriod() {
        val lmp = LocalDate.of(2026, 10, 1)
        val starts = listOf(lmp)
        val markedDate = LocalDate.of(2026, 11, 2) // 4 days past expected Oct 29 period

        val info = PregnancyCalculator.estimateFromMarkedDate(markedDate, starts)

        assertEquals(markedDate, info.markedDate)
        assertEquals(lmp, info.lmpDate)
        assertEquals(LocalDate.of(2026, 10, 29), info.lastExpectedPeriodDate)
        assertEquals(LocalDate.of(2026, 10, 15), info.lastOvulationDate)
        assertEquals(LocalDate.of(2026, 10, 1), info.effectiveLmpDate)
        assertEquals(LocalDate.of(2027, 7, 8), info.estimatedDueDate)
        assertEquals(LocalDate.of(2027, 6, 24), info.dueDateRangeStart)
        assertEquals(LocalDate.of(2027, 7, 22), info.dueDateRangeEnd)
    }

    @Test
    fun adjustsDueDateForLongerCycleOvulation() {
        // 32-day cycles: ovulation is Day 19 (anchor + 18) -> 4 days later than 28-day cycle
        val starts = listOf(
            LocalDate.of(2026, 7, 1),
            LocalDate.of(2026, 8, 2), // +32
            LocalDate.of(2026, 9, 3)  // +32
        )
        val markedDate = LocalDate.of(2026, 10, 8) // 3 days past expected Oct 5 period

        val info = PregnancyCalculator.estimateFromMarkedDate(markedDate, starts)

        assertEquals(LocalDate.of(2026, 9, 3), info.lmpDate)
        assertEquals(LocalDate.of(2026, 10, 5), info.lastExpectedPeriodDate)
        assertEquals(LocalDate.of(2026, 9, 21), info.lastOvulationDate) // Sep 3 + 18
        assertEquals(LocalDate.of(2026, 9, 7), info.effectiveLmpDate)   // Sep 21 - 14
        assertEquals(LocalDate.of(2027, 6, 14), info.estimatedDueDate)  // Sep 21 + 266
        assertEquals(LocalDate.of(2027, 5, 31), info.dueDateRangeStart)
        assertEquals(LocalDate.of(2027, 6, 28), info.dueDateRangeEnd)
    }

    @Test
    fun handlesEarlyPositiveTestBeforeExpectedPeriod() {
        val lmp = LocalDate.of(2026, 10, 1)
        val starts = listOf(lmp)
        // Oct 26 is 11 days after ovulation (Oct 15) and 3 days before expected period (Oct 29)
        val markedDate = LocalDate.of(2026, 10, 26)

        val info = PregnancyCalculator.estimateFromMarkedDate(markedDate, starts)

        assertEquals(LocalDate.of(2026, 10, 15), info.lastOvulationDate)
        assertEquals(LocalDate.of(2026, 10, 29), info.lastExpectedPeriodDate)
        assertEquals(LocalDate.of(2027, 7, 8), info.estimatedDueDate)
    }

    @Test
    fun handlesNoPeriodHistoryWithDefault28DayCycle() {
        val markedDate = LocalDate.of(2026, 11, 1)
        val info = PregnancyCalculator.estimateFromMarkedDate(markedDate, emptyList())

        assertEquals(markedDate, info.lastExpectedPeriodDate)
        assertEquals(LocalDate.of(2026, 10, 4), info.lmpDate)
        assertEquals(LocalDate.of(2026, 10, 18), info.lastOvulationDate)
        assertEquals(LocalDate.of(2027, 7, 11), info.estimatedDueDate)
    }

    @Test
    fun computesWeeklyProgressTrimestersAndAllBabyStages() {
        val info = PregnancyCalculator.estimateFromMarkedDate(
            markedDate = LocalDate.of(2026, 11, 1),
            periodStarts = listOf(LocalDate.of(2026, 10, 1))
        )

        val week4 = PregnancyCalculator.computeProgress(info, LocalDate.of(2026, 10, 29))
        assertEquals(4, week4.weeks)
        assertEquals(0, week4.extraDays)
        assertEquals(1, week4.trimester)
        assertEquals(BabyStage.POPPY_SEED, week4.stage)

        val week15 = PregnancyCalculator.computeProgress(info, info.effectiveLmpDate.plusDays(15 * 7 + 3))
        assertEquals(15, week15.weeks)
        assertEquals(3, week15.extraDays)
        assertEquals(2, week15.trimester)
        assertEquals(BabyStage.AVOCADO, week15.stage)

        val week40 = PregnancyCalculator.computeProgress(info, info.estimatedDueDate)
        assertEquals(40, week40.weeks)
        assertEquals(0, week40.daysUntilDue)
        assertEquals(3, week40.trimester)
        assertEquals(BabyStage.WATERMELON, week40.stage)
        assertEquals(1f, week40.progressFraction, 0.001f)

        // Every week 1..42 maps cleanly to a valid BabyStage
        for (w in 1..42) {
            val stage = PregnancyCalculator.stageForWeek(w)
            assertTrue("Week $w out of stage range $stage", w in stage.weekStart..stage.weekEnd)
        }
    }

    @Test
    fun providesAnimatedMilestoneForEveryHalfWeek() {
        val milestones = PregnancyCalculator.allHalfWeekMilestones(4.0f, 40.5f)
        assertEquals(74, milestones.size)
        assertEquals("Week 4", milestones.first().weekLabel)
        assertEquals("Week 40.5", milestones.last().weekLabel)
        assertTrue(milestones.all { it.sizeMetric.isNotBlank() && it.milestone.isNotBlank() })

        // Verify half-week stepping within a single week (day 2 -> .0, day 5 -> .5)
        val info = PregnancyCalculator.estimateFromMarkedDate(
            markedDate = LocalDate.of(2026, 11, 1),
            periodStarts = listOf(LocalDate.of(2026, 10, 1))
        )
        val w14d2 = PregnancyCalculator.computeProgress(info, info.effectiveLmpDate.plusDays(14 * 7 + 2))
        val w14d5 = PregnancyCalculator.computeProgress(info, info.effectiveLmpDate.plusDays(14 * 7 + 5))
        assertEquals(14.0f, w14d2.halfWeek, 0.001f)
        assertEquals(14.5f, w14d5.halfWeek, 0.001f)
        assertEquals("Week 14", w14d2.halfWeekMilestone.weekLabel)
        assertEquals("Week 14.5", w14d5.halfWeekMilestone.weekLabel)
        assertEquals(1.0f, w14d2.halfWeekMilestone.fetusRelativeScale, 0.001f)
        assertEquals(1.0f, w14d5.halfWeekMilestone.fetusRelativeScale, 0.001f)

        // Verify every half-week fruitName matches its FruitArt drawable enum 1:1
        val expectedArtNames = mapOf(
            FruitArt.POPPY_SEED to "Poppy Seed",
            FruitArt.SESAME_SEED to "Sesame Seed",
            FruitArt.LENTIL to "Lentil",
            FruitArt.BLUEBERRY to "Blueberry",
            FruitArt.RASPBERRY to "Raspberry",
            FruitArt.GRAPE to "Grape",
            FruitArt.CHERRY to "Cherry",
            FruitArt.STRAWBERRY to "Strawberry",
            FruitArt.FIG to "Fig",
            FruitArt.LIME to "Lime",
            FruitArt.PEACH to "Peach",
            FruitArt.APPLE to "Apple",
            FruitArt.AVOCADO to "Avocado",
            FruitArt.PEAR to "Pear",
            FruitArt.BELL_PEPPER to "Bell Pepper",
            FruitArt.MANGO to "Mango",
            FruitArt.BANANA to "Banana",
            FruitArt.PAPAYA to "Papaya",
            FruitArt.CORN_COB to "Corn Cob",
            FruitArt.POMEGRANATE to "Pomegranate",
            FruitArt.EGGPLANT to "Eggplant",
            FruitArt.SQUASH to "Squash",
            FruitArt.CABBAGE to "Cabbage",
            FruitArt.COCONUT to "Coconut",
            FruitArt.PINEAPPLE to "Pineapple",
            FruitArt.CANTALOUPE to "Cantaloupe",
            FruitArt.PUMPKIN to "Pumpkin",
            FruitArt.WATERMELON to "Watermelon"
        )
        for (m in PregnancyCalculator.allHalfWeekMilestones(1.0f, 42.0f)) {
            assertEquals(
                "Fruit name/art mismatch at ${m.weekLabel}",
                expectedArtNames[m.fruitArt],
                m.fruitName
            )
        }
    }
}
