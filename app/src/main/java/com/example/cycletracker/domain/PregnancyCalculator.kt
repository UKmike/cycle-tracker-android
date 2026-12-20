package com.example.cycletracker.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

enum class PregnancyVisualStyle {
    FRUIT,
    FETUS
}

enum class FruitArt {
    POPPY_SEED,
    SESAME_SEED,
    LENTIL,
    BLUEBERRY,
    RASPBERRY,
    GRAPE,
    CHERRY,
    STRAWBERRY,
    FIG,
    LIME,
    PEACH,
    APPLE,
    AVOCADO,
    PEAR,
    BELL_PEPPER,
    MANGO,
    BANANA,
    PAPAYA,
    CORN_COB,
    POMEGRANATE,
    EGGPLANT,
    SQUASH,
    CABBAGE,
    COCONUT,
    PINEAPPLE,
    CANTALOUPE,
    PUMPKIN,
    WATERMELON
}

enum class FetusArt {
    STAGE_01,
    STAGE_02,
    STAGE_03,
    STAGE_04,
    STAGE_05,
    STAGE_06,
    STAGE_07,
    STAGE_08,
    STAGE_09,
    STAGE_10,
    STAGE_11,
    STAGE_12,
    STAGE_13,
    STAGE_14,
    STAGE_15,
    STAGE_16,
    STAGE_17,
    STAGE_18,
    STAGE_19,
    STAGE_20,
    STAGE_21,
    STAGE_22,
    STAGE_23,
    STAGE_24,
    STAGE_25,
    STAGE_26,
    STAGE_27,
    STAGE_28,
    STAGE_29,
    STAGE_30,
    STAGE_31,
    STAGE_32
}

data class HalfWeekMilestone(
    val halfWeek: Float,
    val fruitName: String,
    val sizeMetric: String,
    val milestone: String,
    val fruitArt: FruitArt,
    val fruitRelativeScale: Float,
    val fetusArt: FetusArt,
    val fetusRelativeScale: Float,
    val hasHeartbeatGlow: Boolean,
    val hasGentleKick: Boolean
) {
    val articlePrefix: String
        get() = if (fruitName.first().lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')) "an" else "a"

    val isHalfStep: Boolean
        get() = (halfWeek - halfWeek.toInt()) >= 0.25f

    val weekLabel: String
        get() {
            val whole = halfWeek.toInt()
            return if (isHalfStep) "Week $whole.5" else "Week $whole"
        }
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
    val halfWeek: Float,
    val trimester: Int,
    val daysUntilDue: Int,
    val progressFraction: Float,
    val stage: BabyStage,
    val halfWeekMilestone: HalfWeekMilestone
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
        val halfWeek = (weeks + if (extraDays >= 4) 0.5f else 0f).coerceIn(1f, 42f)
        val halfWeekMilestone = milestoneForHalfWeek(halfWeek)

        return PregnancyProgress(
            info = info,
            asOfDate = asOfDate,
            gestationalDays = gestationalDays,
            weeks = weeks,
            extraDays = extraDays,
            displayWeek = displayWeek,
            halfWeek = halfWeek,
            trimester = trimester,
            daysUntilDue = daysUntilDue,
            progressFraction = progressFraction,
            stage = stage,
            halfWeekMilestone = halfWeekMilestone
        )
    }

    fun stageForWeek(week: Int): BabyStage {
        val clamped = week.coerceIn(1, 42)
        return BabyStage.entries.firstOrNull { clamped in it.weekStart..it.weekEnd }
            ?: BabyStage.WATERMELON
    }

    private data class HalfWeekSpec(
        val halfWeek: Float,
        val fruitName: String,
        val sizeMetric: String,
        val milestone: String,
        val fruitArt: FruitArt
    )

    private val HALF_WEEK_SPECS: List<HalfWeekSpec> = listOf(
        HalfWeekSpec(1.0f, "Poppy Seed", "<1 mm", "Journey beginning", FruitArt.POPPY_SEED),
        HalfWeekSpec(1.5f, "Poppy Seed", "<1 mm", "Preparing for ovulation", FruitArt.POPPY_SEED),
        HalfWeekSpec(2.0f, "Poppy Seed", "0.2 mm", "Conception & tiny spark", FruitArt.POPPY_SEED),
        HalfWeekSpec(2.5f, "Poppy Seed", "0.4 mm", "Cells dividing rapidly", FruitArt.POPPY_SEED),
        HalfWeekSpec(3.0f, "Poppy Seed", "0.8 mm", "Implanting snugly", FruitArt.POPPY_SEED),
        HalfWeekSpec(3.5f, "Poppy Seed", "1.2 mm", "Tiny blastocyst settling", FruitArt.POPPY_SEED),
        HalfWeekSpec(4.0f, "Poppy Seed", "~2 mm", "Amniotic sac forming", FruitArt.POPPY_SEED),
        HalfWeekSpec(4.5f, "Sesame Seed", "~2.5 mm", "Neural tube starting", FruitArt.SESAME_SEED),
        HalfWeekSpec(5.0f, "Sesame Seed", "~3.5 mm", "Tiny heart chamber forming", FruitArt.SESAME_SEED),
        HalfWeekSpec(5.5f, "Lentil", "~4.5 mm", "First gentle heartbeats", FruitArt.LENTIL),
        HalfWeekSpec(6.0f, "Lentil", "~6 mm", "Little heart beating steadily", FruitArt.LENTIL),
        HalfWeekSpec(6.5f, "Blueberry", "~8 mm", "Tiny limb buds emerging", FruitArt.BLUEBERRY),
        HalfWeekSpec(7.0f, "Blueberry", "~1.0 cm", "Brain growing rapidly", FruitArt.BLUEBERRY),
        HalfWeekSpec(7.5f, "Raspberry", "~1.3 cm", "Tiny hands & feet shaping", FruitArt.RASPBERRY),
        HalfWeekSpec(8.0f, "Raspberry", "~1.6 cm", "Tiny fingers forming", FruitArt.RASPBERRY),
        HalfWeekSpec(8.5f, "Grape", "~2.0 cm", "Eyelids & nose tip forming", FruitArt.GRAPE),
        HalfWeekSpec(9.0f, "Grape", "~2.3 cm", "All essential organs started", FruitArt.GRAPE),
        HalfWeekSpec(9.5f, "Cherry", "~2.7 cm", "Tiny muscles beginning to move", FruitArt.CHERRY),
        HalfWeekSpec(10.0f, "Cherry", "~3.1 cm", "Moving & stretching gently", FruitArt.CHERRY),
        HalfWeekSpec(10.5f, "Strawberry", "~3.6 cm", "Tiny nails & hair follicles", FruitArt.STRAWBERRY),
        HalfWeekSpec(11.0f, "Strawberry", "~4.1 cm", "Stretching & kicking softly", FruitArt.STRAWBERRY),
        HalfWeekSpec(11.5f, "Fig", "~4.8 cm", "Vocal cords beginning to form", FruitArt.FIG),
        HalfWeekSpec(12.0f, "Fig", "~5.4 cm", "Tiny reflexes awakening", FruitArt.FIG),
        HalfWeekSpec(12.5f, "Lime", "~6.1 cm", "Swallowing & tiny hiccups", FruitArt.LIME),
        HalfWeekSpec(13.0f, "Lime", "~7.4 cm", "End of first trimester", FruitArt.LIME),
        HalfWeekSpec(13.5f, "Lime", "~8.0 cm", "Unique fingerprints forming", FruitArt.LIME),
        HalfWeekSpec(14.0f, "Peach", "~8.7 cm", "Making tiny facial expressions", FruitArt.PEACH),
        HalfWeekSpec(14.5f, "Peach", "~9.4 cm", "Fine soft lanugo appearing", FruitArt.PEACH),
        HalfWeekSpec(15.0f, "Apple", "~10.1 cm", "Sensing soft light", FruitArt.APPLE),
        HalfWeekSpec(15.5f, "Apple", "~10.8 cm", "Legs growing longer", FruitArt.APPLE),
        HalfWeekSpec(16.0f, "Avocado", "~11.6 cm", "First subtle flutters", FruitArt.AVOCADO),
        HalfWeekSpec(16.5f, "Avocado", "~12.3 cm", "Tiny ears shifting into place", FruitArt.AVOCADO),
        HalfWeekSpec(17.0f, "Pear", "~13.0 cm", "Skeleton hardening gently", FruitArt.PEAR),
        HalfWeekSpec(17.5f, "Pear", "~13.6 cm", "Practicing tiny yawns", FruitArt.PEAR),
        HalfWeekSpec(18.0f, "Bell Pepper", "~14.2 cm", "Starting to hear soft sounds", FruitArt.BELL_PEPPER),
        HalfWeekSpec(18.5f, "Bell Pepper", "~14.8 cm", "Rolling & tumbling inside", FruitArt.BELL_PEPPER),
        HalfWeekSpec(19.0f, "Mango", "~15.3 cm", "Protective vernix forming", FruitArt.MANGO),
        HalfWeekSpec(19.5f, "Mango", "~15.9 cm", "Senses developing fast", FruitArt.MANGO),
        HalfWeekSpec(20.0f, "Banana", "~16.4 cm", "Halfway milestone!", FruitArt.BANANA),
        HalfWeekSpec(20.5f, "Banana", "~25.6 cm", "Measured head-to-heel now", FruitArt.BANANA),
        HalfWeekSpec(21.0f, "Papaya", "~26.7 cm", "Eyebrows & eyelashes visible", FruitArt.PAPAYA),
        HalfWeekSpec(21.5f, "Papaya", "~27.3 cm", "Taste buds developing", FruitArt.PAPAYA),
        HalfWeekSpec(22.0f, "Papaya", "~27.8 cm", "Responding to gentle touch", FruitArt.PAPAYA),
        HalfWeekSpec(22.5f, "Corn Cob", "~28.4 cm", "Hearing your heartbeat & voice", FruitArt.CORN_COB),
        HalfWeekSpec(23.0f, "Corn Cob", "~28.9 cm", "Lungs preparing to breathe", FruitArt.CORN_COB),
        HalfWeekSpec(23.5f, "Pomegranate", "~29.5 cm", "Rapid eye movement sleep", FruitArt.POMEGRANATE),
        HalfWeekSpec(24.0f, "Pomegranate", "~30.0 cm", "Viability milestone reached", FruitArt.POMEGRANATE),
        HalfWeekSpec(24.5f, "Eggplant", "~32.3 cm", "Inner ear balancing", FruitArt.EGGPLANT),
        HalfWeekSpec(25.0f, "Eggplant", "~34.6 cm", "Filling out with baby fat", FruitArt.EGGPLANT),
        HalfWeekSpec(25.5f, "Eggplant", "~35.1 cm", "Nostrils opening to practice", FruitArt.EGGPLANT),
        HalfWeekSpec(26.0f, "Squash", "~35.6 cm", "Eyes starting to open", FruitArt.SQUASH),
        HalfWeekSpec(26.5f, "Squash", "~36.1 cm", "Recognizing familiar voices", FruitArt.SQUASH),
        HalfWeekSpec(27.0f, "Squash", "~36.6 cm", "Regular sleep & wake cycles", FruitArt.SQUASH),
        HalfWeekSpec(27.5f, "Cabbage", "~37.1 cm", "Blinking & dreaming softly", FruitArt.CABBAGE),
        HalfWeekSpec(28.0f, "Cabbage", "~37.6 cm", "Third trimester begins!", FruitArt.CABBAGE),
        HalfWeekSpec(28.5f, "Cabbage", "~38.1 cm", "Brain folds deepening", FruitArt.CABBAGE),
        HalfWeekSpec(29.0f, "Coconut", "~38.6 cm", "Strong kicks & stretches", FruitArt.COCONUT),
        HalfWeekSpec(29.5f, "Coconut", "~39.3 cm", "Bones absorbing calcium", FruitArt.COCONUT),
        HalfWeekSpec(30.0f, "Coconut", "~39.9 cm", "Practicing rhythmic breathing", FruitArt.COCONUT),
        HalfWeekSpec(30.5f, "Pineapple", "~40.5 cm", "Gaining cozy warmth", FruitArt.PINEAPPLE),
        HalfWeekSpec(31.0f, "Pineapple", "~41.1 cm", "All five senses active", FruitArt.PINEAPPLE),
        HalfWeekSpec(31.5f, "Pineapple", "~41.8 cm", "Getting snugger inside", FruitArt.PINEAPPLE),
        HalfWeekSpec(32.0f, "Cantaloupe", "~42.4 cm", "Tiny toenails fully formed", FruitArt.CANTALOUPE),
        HalfWeekSpec(32.5f, "Cantaloupe", "~43.1 cm", "Settling head-down", FruitArt.CANTALOUPE),
        HalfWeekSpec(33.0f, "Cantaloupe", "~43.7 cm", "Immune system strengthening", FruitArt.CANTALOUPE),
        HalfWeekSpec(33.5f, "Cantaloupe", "~44.4 cm", "Soft peach-fuzz hair growing", FruitArt.CANTALOUPE),
        HalfWeekSpec(34.0f, "Pumpkin", "~45.0 cm", "Lungs maturing rapidly", FruitArt.PUMPKIN),
        HalfWeekSpec(34.5f, "Pumpkin", "~45.6 cm", "Plump rosy cheeks forming", FruitArt.PUMPKIN),
        HalfWeekSpec(35.0f, "Pumpkin", "~46.2 cm", "Kidneys fully developed", FruitArt.PUMPKIN),
        HalfWeekSpec(35.5f, "Pumpkin", "~46.8 cm", "Cozy curls & stretches", FruitArt.PUMPKIN),
        HalfWeekSpec(36.0f, "Pumpkin", "~47.4 cm", "Almost ready to meet you", FruitArt.PUMPKIN),
        HalfWeekSpec(36.5f, "Watermelon", "~48.0 cm", "Practicing sucking reflex", FruitArt.WATERMELON),
        HalfWeekSpec(37.0f, "Watermelon", "~48.6 cm", "Early term milestone!", FruitArt.WATERMELON),
        HalfWeekSpec(37.5f, "Watermelon", "~49.2 cm", "Strong grasp with tiny hands", FruitArt.WATERMELON),
        HalfWeekSpec(38.0f, "Watermelon", "~49.8 cm", "Due date window opens!", FruitArt.WATERMELON),
        HalfWeekSpec(38.5f, "Watermelon", "~50.2 cm", "Organs ready for birth", FruitArt.WATERMELON),
        HalfWeekSpec(39.0f, "Watermelon", "~50.7 cm", "Full term & ready!", FruitArt.WATERMELON),
        HalfWeekSpec(39.5f, "Watermelon", "~51.0 cm", "Waiting for the big day", FruitArt.WATERMELON),
        HalfWeekSpec(40.0f, "Watermelon", "~51.2 cm", "Estimated due date!", FruitArt.WATERMELON),
        HalfWeekSpec(40.5f, "Watermelon", "~51.6 cm", "Any day now!", FruitArt.WATERMELON),
        HalfWeekSpec(41.0f, "Watermelon", "~52.0 cm", "Cozy & ready to arrive", FruitArt.WATERMELON),
        HalfWeekSpec(41.5f, "Watermelon", "~52.2 cm", "Ready to meet you soon", FruitArt.WATERMELON),
        HalfWeekSpec(42.0f, "Watermelon", "~52.5 cm", "Full term & ready", FruitArt.WATERMELON)
    )

    fun milestoneForHalfWeek(halfWeek: Float): HalfWeekMilestone {
        val snapped = ((halfWeek * 2f).toInt() / 2f).coerceIn(1.0f, 42.0f)
        val idx = ((snapped - 1.0f) * 2f).toInt().coerceIn(0, HALF_WEEK_SPECS.lastIndex)
        val spec = HALF_WEEK_SPECS[idx]

        // Compute smooth position within this fruitArt's consecutive run so each half-week grows visibly
        var runStart = idx
        while (runStart > 0 && HALF_WEEK_SPECS[runStart - 1].fruitArt == spec.fruitArt) runStart--
        var runEnd = idx
        while (runEnd < HALF_WEEK_SPECS.lastIndex && HALF_WEEK_SPECS[runEnd + 1].fruitArt == spec.fruitArt) runEnd++
        val runFrac = if (runEnd > runStart) {
            (idx - runStart).toFloat() / (runEnd - runStart).toFloat()
        } else {
            0.5f
        }
        val fruitScale = 0.80f + runFrac * 0.26f

        // Pick the single crisp 24-stage fetus illustration for this half-week and give
        // each consecutive half-week within a fetus stage a clearly visible growth step.
        val fetusArt = fetusArtForHalfWeek(snapped)
        var fStart = idx
        while (fStart > 0 && fetusArtForHalfWeek(HALF_WEEK_SPECS[fStart - 1].halfWeek) == fetusArt) fStart--
        var fEnd = idx
        while (fEnd < HALF_WEEK_SPECS.lastIndex && fetusArtForHalfWeek(HALF_WEEK_SPECS[fEnd + 1].halfWeek) == fetusArt) fEnd++
        val fRunFrac = if (fEnd > fStart) {
            (idx - fStart).toFloat() / (fEnd - fStart).toFloat()
        } else {
            0.5f
        }
        val fetusScale = (0.76f + (((snapped - 1.0f) / 39.0f).coerceIn(0f, 1f)) * 0.14f + fRunFrac * 0.18f)
            .coerceIn(0.76f, 1.08f)

        return HalfWeekMilestone(
            halfWeek = spec.halfWeek,
            fruitName = spec.fruitName,
            sizeMetric = spec.sizeMetric,
            milestone = spec.milestone,
            fruitArt = spec.fruitArt,
            fruitRelativeScale = fruitScale,
            fetusArt = fetusArt,
            fetusRelativeScale = fetusScale,
            hasHeartbeatGlow = spec.halfWeek >= 5.5f,
            hasGentleKick = spec.halfWeek >= 16.0f
        )
    }

    fun fetusArtForHalfWeek(halfWeek: Float): FetusArt = when {
        halfWeek < 3.5f -> FetusArt.STAGE_01
        halfWeek < 5.0f -> FetusArt.STAGE_02
        halfWeek < 6.0f -> FetusArt.STAGE_03
        halfWeek < 7.0f -> FetusArt.STAGE_04
        halfWeek < 8.0f -> FetusArt.STAGE_05
        halfWeek < 9.0f -> FetusArt.STAGE_06
        halfWeek < 10.5f -> FetusArt.STAGE_07
        halfWeek < 12.0f -> FetusArt.STAGE_08
        halfWeek < 13.5f -> FetusArt.STAGE_09
        halfWeek < 15.0f -> FetusArt.STAGE_10
        halfWeek < 16.5f -> FetusArt.STAGE_11
        halfWeek < 18.0f -> FetusArt.STAGE_12
        halfWeek < 19.0f -> FetusArt.STAGE_13
        halfWeek < 20.0f -> FetusArt.STAGE_14
        halfWeek < 21.0f -> FetusArt.STAGE_15
        halfWeek < 22.0f -> FetusArt.STAGE_16
        halfWeek < 23.0f -> FetusArt.STAGE_17
        halfWeek < 24.0f -> FetusArt.STAGE_18
        halfWeek < 25.0f -> FetusArt.STAGE_19
        halfWeek < 26.0f -> FetusArt.STAGE_20
        halfWeek < 27.0f -> FetusArt.STAGE_21
        halfWeek < 28.0f -> FetusArt.STAGE_22
        halfWeek < 29.0f -> FetusArt.STAGE_23
        halfWeek < 30.0f -> FetusArt.STAGE_24
        halfWeek < 31.0f -> FetusArt.STAGE_25
        halfWeek < 32.0f -> FetusArt.STAGE_26
        halfWeek < 33.5f -> FetusArt.STAGE_27
        halfWeek < 35.0f -> FetusArt.STAGE_28
        halfWeek < 36.5f -> FetusArt.STAGE_29
        halfWeek < 38.0f -> FetusArt.STAGE_30
        halfWeek < 40.0f -> FetusArt.STAGE_31
        else -> FetusArt.STAGE_32
    }

    fun allHalfWeekMilestones(fromHalfWeek: Float = 4.0f, toHalfWeek: Float = 40.5f): List<HalfWeekMilestone> {
        val result = ArrayList<HalfWeekMilestone>()
        var w = fromHalfWeek
        while (w <= toHalfWeek + 0.01f) {
            result.add(milestoneForHalfWeek(w))
            w += 0.5f
        }
        return result
    }
}
