package com.example.cycletracker.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

enum class PregnancyVisualStyle {
    FRUIT,
    FETUS
}

enum class BabyStage(
    val weekStart: Int,
    val weekEnd: Int,
    val sizeName: String,
    val sizeMetric: String,
    val milestone: String
) {
    POPPY_SEED(1, 4, "Poppy Seed", "~2 mm", "Tiny spark beginning"),
    BLUEBERRY(5, 6, "Blueberry", "~6 mm", "Little heartbeat starts"),
    RASPBERRY(7, 8, "Raspberry", "~1.6 cm", "Tiny fingers forming"),
    STRAWBERRY(9, 10, "Strawberry", "~3.1 cm", "Moving & stretching"),
    LIME(11, 13, "Lime", "~6.5 cm", "End of first trimester"),
    AVOCADO(14, 16, "Avocado", "~11.5 cm", "Growing strong"),
    BANANA(17, 20, "Banana", "~16.5 cm", "Halfway milestone"),
    CORN_COB(21, 24, "Corn Cob", "~28 cm", "Hearing your voice"),
    EGGPLANT(25, 28, "Eggplant", "~37 cm", "Third trimester begins"),
    BUTTERNUT_SQUASH(29, 32, "Squash", "~42 cm", "Practicing breathing"),
    PINEAPPLE(33, 36, "Pineapple", "~47 cm", "Almost ready to meet you"),
    WATERMELON(37, 42, "Watermelon", "~51 cm", "Full term & ready");

    val articlePrefix: String
        get() = if (sizeName.first().lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')) "an" else "a"

    val weekRangeLabel: String
        get() = if (weekStart == weekEnd) "Week $weekStart" else "Weeks $weekStart–$weekEnd"
}

data class PregnancyInfo(
    val markedDate: LocalDate,
    val lmpDate: LocalDate,
    val lastExpectedPeriodDate: LocalDate,
    val lastOvulationDate: LocalDate,
    val effectiveLmpDate: LocalDate,
    val estimatedDueDate: LocalDate,
    val dueDateRangeStart: LocalDate,
    val dueDateRangeEnd: LocalDate
)

data class PregnancyProgress(
    val info: PregnancyInfo,
    val asOfDate: LocalDate,
    val gestationalDays: Int,
    val weeks: Int,
    val extraDays: Int,
    val displayWeek: Int,
    val trimester: Int,
    val daysUntilDue: Int,
    val progressFraction: Float,
    val stage: BabyStage
)

object PregnancyCalculator {

    const val GESTATION_DAYS_FROM_OVULATION = 266L
    const val GESTATION_DAYS_FROM_LMP = 280L
    const val LUTEAL_OFFSET_DAYS = 14L
    const val DUE_RANGE_HALF_WINDOW_DAYS = 14L

    fun fromKeyDates(
        markedDate: LocalDate,
        lmpDate: LocalDate,
        lastExpectedPeriodDate: LocalDate,
        lastOvulationDate: LocalDate
    ): PregnancyInfo {
        val effectiveLmp = lastOvulationDate.minusDays(LUTEAL_OFFSET_DAYS)
        val edd = lastOvulationDate.plusDays(GESTATION_DAYS_FROM_OVULATION)
        return PregnancyInfo(
            markedDate = markedDate,
            lmpDate = lmpDate,
            lastExpectedPeriodDate = lastExpectedPeriodDate,
            lastOvulationDate = lastOvulationDate,
            effectiveLmpDate = effectiveLmp,
            estimatedDueDate = edd,
            dueDateRangeStart = edd.minusDays(DUE_RANGE_HALF_WINDOW_DAYS),
            dueDateRangeEnd = edd.plusDays(DUE_RANGE_HALF_WINDOW_DAYS)
        )
    }

    /**
     * Works out the last expected period date and last ovulation date relative to [markedDate]
     * using the user's logged [periodStarts] and [model], then derives gestational dating and
     * the estimated due date + full-term range (38–42 weeks) from ovulation.
     */
    fun estimateFromMarkedDate(
        markedDate: LocalDate,
        periodStarts: List<LocalDate>,
        model: CycleModel = CycleCalculator.computeModel(periodStarts)
    ): PregnancyInfo {
        val avg = model.averageCycleLength.coerceIn(15, 60)
        val sorted = periodStarts.distinct().sorted()

        if (sorted.isEmpty()) {
            val lmp = markedDate.minusDays(avg.toLong())
            val ovOffset = max(10, avg - 14)
            val lastOvulation = lmp.plusDays(ovOffset.toLong())
            return fromKeyDates(
                markedDate = markedDate,
                lmpDate = lmp,
                lastExpectedPeriodDate = markedDate,
                lastOvulationDate = lastOvulation
            )
        }

        val firstEpoch = sorted.first().toEpochDay()
        val lastEpoch = sorted.last().toEpochDay()
        val markedEpoch = markedDate.toEpochDay()

        var anchor: LocalDate
        var cycleLen: Int

        if (markedEpoch < firstEpoch) {
            val gap = (firstEpoch - markedEpoch).toInt()
            val cyclesBack = (gap + avg - 1) / avg
            anchor = LocalDate.ofEpochDay(firstEpoch - cyclesBack.toLong() * avg)
            cycleLen = avg
        } else if (markedEpoch < lastEpoch) {
            val searchIdx = sorted.binarySearch(markedDate)
            val anchorIdx = if (searchIdx >= 0) searchIdx else (-searchIdx - 1) - 1
            anchor = sorted[anchorIdx]
            val actualLen = ChronoUnit.DAYS.between(anchor, sorted[anchorIdx + 1]).toInt()
            cycleLen = if (actualLen in 15..60) actualLen else avg
        } else {
            val daysSinceLast = (markedEpoch - lastEpoch).toInt()
            val cycleIndex = daysSinceLast / avg
            anchor = LocalDate.ofEpochDay(lastEpoch + cycleIndex.toLong() * avg)
            cycleLen = avg
        }

        var ovOffset = max(10, cycleLen - 14)
        var candidateOvulation = anchor.plusDays(ovOffset.toLong())

        // If ovulation for this cycle hasn't occurred yet by markedDate, step back one cycle
        // so lastOvulationDate is always the most recent ovulation on or before markedDate.
        if (candidateOvulation.isAfter(markedDate)) {
            val anchorIdx = sorted.binarySearch(anchor)
            if (anchorIdx > 0) {
                val prevAnchor = sorted[anchorIdx - 1]
                val prevActual = ChronoUnit.DAYS.between(prevAnchor, anchor).toInt()
                if (prevActual in 15..60) {
                    anchor = prevAnchor
                    cycleLen = prevActual
                } else {
                    anchor = anchor.minusDays(avg.toLong())
                    cycleLen = avg
                }
            } else {
                anchor = anchor.minusDays(avg.toLong())
                cycleLen = avg
            }
            ovOffset = max(10, cycleLen - 14)
            candidateOvulation = anchor.plusDays(ovOffset.toLong())
        }

        val lastExpectedPeriod = anchor.plusDays(cycleLen.toLong())
        return fromKeyDates(
            markedDate = markedDate,
            lmpDate = anchor,
            lastExpectedPeriodDate = lastExpectedPeriod,
            lastOvulationDate = candidateOvulation
        )
    }

    fun computeProgress(
        info: PregnancyInfo,
        asOfDate: LocalDate
    ): PregnancyProgress {
        val rawDays = ChronoUnit.DAYS.between(info.effectiveLmpDate, asOfDate).toInt()
        val gestationalDays = rawDays.coerceAtLeast(0)
        val weeks = gestationalDays / 7
        val extraDays = gestationalDays % 7
        val displayWeek = weeks.coerceIn(1, 42)
        val trimester = when {
            displayWeek <= 13 -> 1
            displayWeek <= 27 -> 2
            else -> 3
        }
        val daysUntilDue = ChronoUnit.DAYS.between(asOfDate, info.estimatedDueDate).toInt()
        val progressFraction = (gestationalDays.toFloat() / GESTATION_DAYS_FROM_LMP.toFloat())
            .coerceIn(0f, 1f)
        val stage = stageForWeek(displayWeek)

        return PregnancyProgress(
            info = info,
            asOfDate = asOfDate,
            gestationalDays = gestationalDays,
            weeks = weeks,
            extraDays = extraDays,
            displayWeek = displayWeek,
            trimester = trimester,
            daysUntilDue = daysUntilDue,
            progressFraction = progressFraction,
            stage = stage
        )
    }

    fun stageForWeek(week: Int): BabyStage {
        val clamped = week.coerceIn(1, 42)
        return BabyStage.entries.firstOrNull { clamped in it.weekStart..it.weekEnd }
            ?: BabyStage.WATERMELON
    }
}
