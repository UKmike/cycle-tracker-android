package com.example.cycletracker.data

import com.example.cycletracker.domain.CycleCalculator
import com.example.cycletracker.domain.PregnancyCalculator
import com.example.cycletracker.domain.PregnancyInfo
import java.time.LocalDate

data class CycleBackup(
    val periodStarts: List<LocalDate>,
    val periodLength: Int = CycleCalculator.DEFAULT_PERIOD_LENGTH,
    val pregnancy: PregnancyInfo? = null
)

/**
 * Lightweight, zero-dependency JSON codec for offline backup export and import.
 */
object CycleBackupCodec {

    private const val FORMAT_VERSION = 1
    private val STARTS_REGEX = Regex(""""periodStarts"\s*:\s*\[([^\]]*)]""")
    private val ITEM_REGEX = Regex(""""([^"]+)"""")
    private val LENGTH_REGEX = Regex(""""periodLength"\s*:\s*(\d+)""")
    private val PREGNANCY_BLOCK_REGEX = Regex(""""pregnancy"\s*:\s*\{([^}]*)}""")
    private val FIELD_DATE_REGEX = Regex(""""(\w+)"\s*:\s*"(\d{4}-\d{2}-\d{2})"""")

    fun encode(
        periodStarts: List<LocalDate>,
        periodLength: Int = CycleCalculator.DEFAULT_PERIOD_LENGTH,
        exportedAt: LocalDate = LocalDate.now(),
        pregnancy: PregnancyInfo? = null
    ): String {
        val sorted = periodStarts.distinct().sorted()
        val clampedLen = periodLength.coerceIn(
            CycleCalculator.MIN_PERIOD_LENGTH,
            CycleCalculator.MAX_PERIOD_LENGTH
        )
        return buildString {
            appendLine("{")
            appendLine("  \"version\": $FORMAT_VERSION,")
            appendLine("  \"exportedAt\": \"$exportedAt\",")
            appendLine("  \"periodLength\": $clampedLen,")
            val trailingComma = if (pregnancy != null) "," else ""
            if (sorted.isEmpty()) {
                appendLine("  \"periodStarts\": []$trailingComma")
            } else {
                appendLine("  \"periodStarts\": [")
                sorted.forEachIndexed { idx, date ->
                    val comma = if (idx < sorted.lastIndex) "," else ""
                    appendLine("    \"$date\"$comma")
                }
                appendLine("  ]$trailingComma")
            }
            if (pregnancy != null) {
                appendLine("  \"pregnancy\": {")
                appendLine("    \"markedDate\": \"${pregnancy.markedDate}\",")
                appendLine("    \"lmpDate\": \"${pregnancy.lmpDate}\",")
                appendLine("    \"lastExpectedPeriodDate\": \"${pregnancy.lastExpectedPeriodDate}\",")
                appendLine("    \"lastOvulationDate\": \"${pregnancy.lastOvulationDate}\"")
                appendLine("  }")
            }
            append("}")
        }
    }

    fun decode(json: String): Result<CycleBackup> = runCatching {
        val trimmed = json.trim()
        require(trimmed.startsWith("{") && trimmed.endsWith("}")) {
            "Backup file must be a JSON object."
        }

        val startsMatch = STARTS_REGEX.find(trimmed)
            ?: throw IllegalArgumentException("Missing \"periodStarts\" array in backup file.")

        val arrayBody = startsMatch.groupValues[1].trim()
        val dates = if (arrayBody.isEmpty()) {
            emptyList()
        } else {
            val tokens = arrayBody.split(",").map { it.trim() }
            tokens.map { token ->
                val match = ITEM_REGEX.matchEntire(token)
                    ?: throw IllegalArgumentException("Invalid date entry: $token")
                LocalDate.parse(match.groupValues[1])
            }.distinct().sorted()
        }

        val periodLength = LENGTH_REGEX.find(trimmed)
            ?.groupValues?.get(1)?.toIntOrNull()
            ?.coerceIn(CycleCalculator.MIN_PERIOD_LENGTH, CycleCalculator.MAX_PERIOD_LENGTH)
            ?: CycleCalculator.DEFAULT_PERIOD_LENGTH

        val pregnancy = PREGNANCY_BLOCK_REGEX.find(trimmed)?.let { match ->
            val fields = FIELD_DATE_REGEX.findAll(match.groupValues[1])
                .associate { it.groupValues[1] to LocalDate.parse(it.groupValues[2]) }
            val marked = fields["markedDate"]
            val lmp = fields["lmpDate"]
            val lastExpected = fields["lastExpectedPeriodDate"]
            val lastOv = fields["lastOvulationDate"]
            if (marked != null && lmp != null && lastExpected != null && lastOv != null) {
                PregnancyCalculator.fromKeyDates(marked, lmp, lastExpected, lastOv)
            } else {
                null
            }
        }

        CycleBackup(periodStarts = dates, periodLength = periodLength, pregnancy = pregnancy)
    }
}
