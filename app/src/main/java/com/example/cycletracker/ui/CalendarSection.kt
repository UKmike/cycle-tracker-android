package com.example.cycletracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.cycletracker.domain.CycleCalculator
import com.example.cycletracker.domain.CycleModel
import com.example.cycletracker.domain.DayClassification
import com.example.cycletracker.domain.FertilityStatus
import com.example.cycletracker.domain.PeriodStatus
import com.example.cycletracker.domain.PregnancyCalculator
import com.example.cycletracker.domain.PregnancyInfo
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private val DaysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val CalendarCardShape = RoundedCornerShape(24.dp)
private val CellShapePortrait = RoundedCornerShape(11.dp)
private val CellShapeLandscape = RoundedCornerShape(9.dp)
private val TodayPillShape = RoundedCornerShape(50)

private val DayTextStyleNormal = TextStyle(
    fontFamily = MayaFontFamily,
    fontSize = 12.5.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = (-0.02).em,
    fontFeatureSettings = "tnum"
)
private val DayTextStyleToday = TextStyle(
    fontFamily = MayaFontFamily,
    fontSize = 13.sp,
    fontWeight = FontWeight.ExtraBold,
    letterSpacing = (-0.02).em,
    fontFeatureSettings = "tnum"
)

private val PredictedDashIntervals = floatArrayOf(9f, 7f)

private val PeriodCellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarPeriodGlow, CyclePalette.CalendarPeriod)
)
private val PredictedCellBrushDark = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarPredictedGlowDark, CyclePalette.CalendarPredictedDark)
)
private val PredictedCellBrushLight = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarPredictedGlowLight, CyclePalette.CalendarPredictedLight)
)
private val FertileCellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarFertileGlow, CyclePalette.CalendarFertile)
)
private val CouldBeCellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarCouldBeGlow, CyclePalette.CalendarCouldBe)
)
private val NotFertileCellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarNotFertileGlow, CyclePalette.CalendarNotFertile)
)
private val Trimester1CellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarTrimester1Glow, CyclePalette.CalendarTrimester1)
)
private val Trimester2CellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarTrimester2Glow, CyclePalette.CalendarTrimester2)
)
private val Trimester3CellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarTrimester3Glow, CyclePalette.CalendarTrimester3)
)
private val DueRangeCellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarDueRangeGlow, CyclePalette.CalendarDueRange)
)
private val DueDateCellBrush = Brush.verticalGradient(
    colors = listOf(CyclePalette.CalendarDueDateGlow, CyclePalette.CalendarDueDate)
)
private val CellRimBrush = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.06f)
    )
)

private data class DayCellVisual(
    val date: LocalDate,
    val dayNum: Int,
    val bgColor: Color,
    val bgBrush: Brush?,
    val accentColor: Color,
    val textColor: Color,
    val isPredictedPeriod: Boolean,
    val isDueDate: Boolean = false,
    val dropletMode: DropletMode
)

private enum class DropletMode {
    NONE,
    SOLID,
    OUTLINE
}

@Composable
internal fun CalendarCard(
    modifier: Modifier = Modifier,
    today: LocalDate,
    selectedDate: LocalDate,
    periodStarts: List<LocalDate>,
    model: CycleModel,
    periodLength: Int,
    pregnancy: PregnancyInfo? = null,
    scrollToDateRequest: LocalDate?,
    onScrollRequestConsumed: () -> Unit,
    onToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onLongPressDate: (LocalDate) -> Unit = {},
    isCompactLandscape: Boolean = false
) {
    val currentMonth = remember(today) { YearMonth.from(today) }
    val monthsPast = 180
    val monthsFuture = 12
    val months = remember(currentMonth) {
        (-monthsPast..monthsFuture).map { offset -> currentMonth.plusMonths(offset.toLong()) }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = monthsPast)
    val coroutineScope = rememberCoroutineScope()

    val visibleMonthLabel by remember(months) {
        derivedStateOf {
            val idx = listState.firstVisibleItemIndex.coerceIn(0, months.lastIndex)
            months[idx].format(CyclePalette.MONTH_YEAR_FMT)
        }
    }

    // Jump straight to a requested date (e.g. tapped from HistoryScreen)
    LaunchedEffect(scrollToDateRequest, months) {
        val target = scrollToDateRequest ?: return@LaunchedEffect
        val targetMonth = YearMonth.from(target)
        val targetIndex = ChronoUnit.MONTHS.between(months.first(), targetMonth).toInt()
        if (targetIndex in months.indices) {
            listState.animateScrollToItem(targetIndex)
        }
        onScrollRequestConsumed()
    }

    val selectedMonth = YearMonth.from(selectedDate)
    val todayMonth = YearMonth.from(today)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Radical Simplicity frameless tonal card container
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CalendarCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (isCompactLandscape) 12.dp else 14.dp,
                    vertical = 8.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = visibleMonthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val todayButtonBg = if (isDark) Color(0xFF202536) else Color(0xFFF3F6FF)
                val todayButtonFg = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                val todayIconTint = if (isDark) CyclePalette.BlueLuminous else CyclePalette.RedPeriod
                val todayRimBrush = remember(isDark) {
                    val alpha = if (isDark) 0.65f else 0.55f
                    Brush.horizontalGradient(
                        colors = listOf(
                            CyclePalette.RedLuminous.copy(alpha = alpha),
                            CyclePalette.MagentaGlow.copy(alpha = alpha),
                            CyclePalette.BlueLuminous.copy(alpha = alpha),
                            CyclePalette.GreenMintGlow.copy(alpha = alpha)
                        )
                    )
                }
                Surface(
                    onClick = {
                        onToday()
                        coroutineScope.launch {
                            if (isCompactLandscape) {
                                val viewportH = listState.layoutInfo.viewportSize.height
                                val monthH = listState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { it.index == monthsPast }?.size
                                    ?: listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size
                                    ?: viewportH
                                val leadingEmpty = currentMonth.atDay(1).dayOfWeek.value - 1
                                val totalRows = (leadingEmpty + currentMonth.lengthOfMonth() + 6) / 7
                                val todayRow = (leadingEmpty + today.dayOfMonth - 1) / 7
                                val headerFrac = 0.12f
                                val rowCenterY = monthH * (
                                    headerFrac + (1f - headerFrac) * ((todayRow + 0.5f) / totalRows)
                                )
                                val scrollOffset = (rowCenterY - viewportH * 0.58f).toInt()
                                listState.animateScrollToItem(monthsPast, scrollOffset)
                            } else {
                                listState.animateScrollToItem(monthsPast)
                            }
                        }
                    },
                    shape = TodayPillShape,
                    color = todayButtonBg,
                    border = BorderStroke(1.dp, todayRimBrush)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = MayaIcons.Today,
                            contentDescription = null,
                            tint = todayIconTint,
                            modifier = Modifier.size(13.5.dp)
                        )
                        Text(
                            text = "Today",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = todayButtonFg
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                DaysOfWeek.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            val listBottomPadding = if (isCompactLandscape) {
                72.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            } else {
                4.dp
            }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = listBottomPadding),
                verticalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 6.dp else 10.dp)
            ) {
                items(
                    items = months,
                    key = { it.year * 12 + it.monthValue }
                ) { itemMonth ->
                    MonthSection(
                        month = itemMonth,
                        todayDayOfMonth = if (itemMonth == todayMonth) today.dayOfMonth else null,
                        selectedDayOfMonth = if (itemMonth == selectedMonth) selectedDate.dayOfMonth else null,
                        periodStarts = periodStarts,
                        model = model,
                        periodLength = periodLength,
                        pregnancy = pregnancy,
                        isDark = isDark,
                        onSelectDate = onSelectDate,
                        onLongPressDate = onLongPressDate,
                        isCompactLandscape = isCompactLandscape
                    )
                    Spacer(Modifier.height(if (isCompactLandscape) 4.dp else 8.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                    )
                }
            }

            if (!isCompactLandscape) {
                val selectedInfo = remember(selectedDate, periodStarts, model, periodLength) {
                    CycleCalculator.classifyDate(selectedDate, periodStarts, model, periodLength)
                }
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(Modifier.height(5.dp))

                SelectedDayStatusBlock(
                    selectedDate = selectedDate,
                    today = today,
                    selectedInfo = selectedInfo,
                    model = model,
                    pregnancy = pregnancy,
                    centered = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun SelectedDayStatusBlock(
    selectedDate: LocalDate,
    today: LocalDate,
    selectedInfo: DayClassification,
    model: CycleModel,
    pregnancy: PregnancyInfo? = null,
    centered: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(
            text = selectedDate.format(CyclePalette.SELECTED_DATE_FMT),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (centered) FontWeight.SemiBold else FontWeight.Bold,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
        Text(
            text = formatSelectedDayStatus(
                selectedDate = selectedDate,
                today = today,
                selectedInfo = selectedInfo,
                model = model,
                pregnancy = pregnancy
            ),
            fontSize = if (centered) 12.sp else 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
    }
}

internal fun formatSelectedDayStatus(
    selectedDate: LocalDate,
    today: LocalDate,
    selectedInfo: DayClassification,
    model: CycleModel,
    pregnancy: PregnancyInfo? = null
): String {
    if (pregnancy != null &&
        !selectedDate.isBefore(pregnancy.effectiveLmpDate) &&
        !selectedDate.isAfter(pregnancy.dueDateRangeEnd)
    ) {
        val progress = PregnancyCalculator.computeProgress(pregnancy, selectedDate)
        val hw = progress.halfWeekMilestone
        return when (selectedDate) {
            pregnancy.estimatedDueDate ->
                "Estimated Due Date • ${hw.weekLabel} • ${hw.fruitName} (${hw.sizeMetric})"
            pregnancy.lastOvulationDate ->
                "Last Ovulation • ${hw.weekLabel} • ${hw.fruitName}"
            pregnancy.lastExpectedPeriodDate ->
                "Last Expected Period • ${hw.weekLabel} • ${hw.fruitName}"
            else ->
                "${hw.weekLabel} (${progress.weeks}w ${progress.extraDays}d) • Size of ${hw.articlePrefix} ${hw.fruitName} (${hw.sizeMetric})"
        }
    }
    return when {
        !model.hasData -> "Tap 'Log Period' or long-press a date for Pregnancy Mode"
        selectedDate == today && selectedInfo.daysLate > 0 -> {
            val unit = if (selectedInfo.daysLate == 1) "day" else "days"
            "Period ${selectedInfo.daysLate} $unit late • Day ${model.averageCycleLength + selectedInfo.daysLate}"
        }
        selectedInfo.periodStatus == PeriodStatus.LOGGED_START -> "Period Start • Day ${selectedInfo.cycleDay}"
        selectedInfo.periodStatus == PeriodStatus.LOGGED -> "Period • Day ${selectedInfo.cycleDay}"
        selectedInfo.isPredictedPeriod -> "Likely Period • Day ${selectedInfo.cycleDay}"
        selectedInfo.fertility == FertilityStatus.FERTILE -> "Fertile • Day ${selectedInfo.cycleDay}"
        selectedInfo.fertility == FertilityStatus.COULD_BE_FERTILE -> "Could Be Fertile • Day ${selectedInfo.cycleDay}"
        else -> "Not Fertile • Day ${selectedInfo.cycleDay}"
    }
}

@Composable
private fun MonthSection(
    month: YearMonth,
    todayDayOfMonth: Int?,
    selectedDayOfMonth: Int?,
    periodStarts: List<LocalDate>,
    model: CycleModel,
    periodLength: Int,
    pregnancy: PregnancyInfo?,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    onLongPressDate: (LocalDate) -> Unit,
    isCompactLandscape: Boolean = false
) {
    val firstOfMonth = month.atDay(1)
    val leadingEmpty = firstOfMonth.dayOfWeek.value - 1
    val daysInMonth = month.lengthOfMonth()
    val totalCells = leadingEmpty + daysInMonth
    val rows = (totalCells + 6) / 7
    val cellGap = if (isCompactLandscape) 4.dp else 5.dp
    val cellAspect = if (isCompactLandscape) 1.45f else 1f
    val neutralCellBg = MaterialTheme.colorScheme.surfaceContainer
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    // Classify [firstOfMonth - 1 .. lastOfMonth + 1] in a SINGLE batch (32 days vs 93 calls)
    // and pre-build breathable tonal cell visuals once per (month, periodStarts, model, periodLength, theme).
    val dayVisuals = remember(
        month,
        periodStarts,
        model,
        periodLength,
        pregnancy,
        isDark,
        neutralCellBg,
        onSurfaceColor
    ) {
        val classifications = CycleCalculator.classifyRange(
            startDate = firstOfMonth.minusDays(1),
            dayCount = daysInMonth + 2,
            periodStarts = periodStarts,
            model = model,
            periodLength = periodLength
        )
        List(daysInMonth) { idx ->
            val info = classifications[idx + 1]
            val prevInfo = classifications[idx]
            val nextInfo = classifications[idx + 2]

            val isDueDate = pregnancy != null && info.date == pregnancy.estimatedDueDate
            val isInDueRange = pregnancy != null &&
                !info.date.isBefore(pregnancy.dueDateRangeStart) &&
                !info.date.isAfter(pregnancy.dueDateRangeEnd)
            val isInPregnancySpan = pregnancy != null &&
                !info.date.isBefore(pregnancy.lastOvulationDate) &&
                !info.date.isAfter(pregnancy.dueDateRangeEnd)

            val bgColor: Color
            val defaultBrush: Brush?
            val accentColor: Color
            val textColor: Color
            when {
                isDueDate -> {
                    bgColor = CyclePalette.CalendarDueDate
                    defaultBrush = DueDateCellBrush
                    accentColor = CyclePalette.DueRangeDark
                    textColor = CyclePalette.CalendarDueDateText
                }
                isInDueRange -> {
                    bgColor = CyclePalette.CalendarDueRange
                    defaultBrush = DueRangeCellBrush
                    accentColor = CyclePalette.DueRangeDark
                    textColor = CyclePalette.CalendarDueRangeText
                }
                isInPregnancySpan -> {
                    val dayProgress = PregnancyCalculator.computeProgress(pregnancy, info.date)
                    val u = dayProgress.progressFraction.coerceIn(0f, 0.949f)
                    val blended = Color(CyclePalette.pregnancyRingColorArgb(u))
                    bgColor = blended
                    defaultBrush = when {
                        u < 0.265f -> Trimester1CellBrush
                        u in 0.385f..0.615f -> Trimester2CellBrush
                        u > 0.735f -> Trimester3CellBrush
                        else -> Brush.verticalGradient(
                            listOf(
                                Color(CyclePalette.blendArgb(blended.toArgb(), Color.White.toArgb(), 0.22f)),
                                blended
                            )
                        )
                    }
                    accentColor = Color(CyclePalette.pregnancyRingCoreColorArgb(u))
                    textColor = when (dayProgress.trimester) {
                        1 -> CyclePalette.CalendarTrimester1Text
                        2 -> CyclePalette.CalendarTrimester2Text
                        else -> CyclePalette.CalendarTrimester3Text
                    }
                }
                !model.hasData -> {
                    bgColor = neutralCellBg
                    defaultBrush = null
                    accentColor = onSurfaceColor
                    textColor = onSurfaceColor
                }
                info.isLoggedPeriod -> {
                    bgColor = CyclePalette.CalendarPeriod
                    defaultBrush = PeriodCellBrush
                    accentColor = Color.White
                    textColor = CyclePalette.CalendarPeriodText
                }
                info.isPredictedPeriod -> {
                    bgColor = if (isDark) CyclePalette.CalendarPredictedDark else CyclePalette.CalendarPredictedLight
                    defaultBrush = if (isDark) PredictedCellBrushDark else PredictedCellBrushLight
                    accentColor = CyclePalette.CalendarPredictedBorder
                    textColor = CyclePalette.CalendarPredictedText
                }
                info.fertility == FertilityStatus.FERTILE -> {
                    bgColor = CyclePalette.CalendarFertile
                    defaultBrush = FertileCellBrush
                    accentColor = CyclePalette.GreenDark
                    textColor = CyclePalette.CalendarFertileText
                }
                info.fertility == FertilityStatus.COULD_BE_FERTILE -> {
                    bgColor = CyclePalette.CalendarCouldBe
                    defaultBrush = CouldBeCellBrush
                    accentColor = CyclePalette.YellowDeep
                    textColor = CyclePalette.CalendarCouldBeText
                }
                else -> {
                    bgColor = CyclePalette.CalendarNotFertile
                    defaultBrush = NotFertileCellBrush
                    accentColor = CyclePalette.BlueDeep
                    textColor = CyclePalette.CalendarNotFertileText
                }
            }

            // Hue-shifted smooth transitions only on boundary cells (~25% of cells), reusing
            // pre-built vertical-gradient brushes elsewhere for zero per-recomposition allocations.
            val bgBrush: Brush? = if (isDueDate || isInPregnancySpan) {
                defaultBrush
            } else if (!model.hasData) {
                null
            } else {
                val curIsPeriod = info.isAnyPeriod
                val sharpLeft = !prevInfo.isAnyPeriod && curIsPeriod
                val sharpRight = !curIsPeriod && nextInfo.isAnyPeriod
                val prevColor = calendarWashColor(prevInfo, isDark)
                val nextColor = calendarWashColor(nextInfo, isDark)
                val leftColor = if (sharpLeft || prevColor == bgColor) {
                    bgColor
                } else {
                    Color(CyclePalette.blendArgb(bgColor.toArgb(), prevColor.toArgb(), 0.34f))
                }
                val rightColor = if (sharpRight || nextColor == bgColor) {
                    bgColor
                } else {
                    Color(CyclePalette.blendArgb(bgColor.toArgb(), nextColor.toArgb(), 0.34f))
                }
                if (leftColor == bgColor && rightColor == bgColor) {
                    defaultBrush
                } else {
                    Brush.horizontalGradient(listOf(leftColor, bgColor, rightColor))
                }
            }

            val dropletMode = if (isDueDate || isInPregnancySpan) {
                DropletMode.NONE
            } else {
                when (info.periodStatus) {
                    PeriodStatus.LOGGED_START -> DropletMode.SOLID
                    PeriodStatus.PREDICTED_START -> DropletMode.OUTLINE
                    else -> DropletMode.NONE
                }
            }

            DayCellVisual(
                date = info.date,
                dayNum = idx + 1,
                bgColor = bgColor,
                bgBrush = bgBrush,
                accentColor = accentColor,
                textColor = textColor,
                isPredictedPeriod = !isDueDate && !isInPregnancySpan && model.hasData && info.isPredictedPeriod,
                isDueDate = isDueDate,
                dropletMode = dropletMode
            )
        }
    }

    val monthTitle = remember(month) { month.format(CyclePalette.MONTH_YEAR_FMT) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isCompactLandscape) 4.dp else 10.dp)
    ) {
        Text(
            text = monthTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = onSurfaceColor,
            modifier = Modifier.padding(bottom = if (isCompactLandscape) 4.dp else 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(cellGap)
                ) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - leadingEmpty + 1
                        if (dayNum < 1 || dayNum > daysInMonth) {
                            Box(modifier = Modifier.weight(1f).aspectRatio(cellAspect))
                        } else {
                            CalendarDayCell(
                                visual = dayVisuals[dayNum - 1],
                                isSelected = dayNum == selectedDayOfMonth,
                                isToday = dayNum == todayDayOfMonth,
                                isCompactLandscape = isCompactLandscape,
                                cellAspect = cellAspect,
                                onSelectDate = onSelectDate,
                                onLongPressDate = onLongPressDate,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarDayCell(
    visual: DayCellVisual,
    isSelected: Boolean,
    isToday: Boolean,
    isCompactLandscape: Boolean,
    cellAspect: Float,
    onSelectDate: (LocalDate) -> Unit,
    onLongPressDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val shape = if (isCompactLandscape) CellShapeLandscape else CellShapePortrait
    val cornerDp = if (isCompactLandscape) 9.dp else 11.dp
    val selectionOuterColor = MaterialTheme.colorScheme.onSurface
    val selectionInnerGapColor = MaterialTheme.colorScheme.surfaceContainerLow

    val bgModifier = if (visual.bgBrush != null) {
        Modifier.background(visual.bgBrush)
    } else {
        Modifier.background(visual.bgColor)
    }

    // Crisp luminous top-edge sheen on bright cells, reserving strong rings for Selected, Today, and Predicted.
    val borderModifier = when {
        isSelected -> {
            // Crisp double-ring selection border (inner surface gap + high-contrast outer stroke)
            Modifier.drawWithCache {
                val outerWidth = 2.25.dp.toPx()
                val innerWidth = 1.5.dp.toPx()
                val outerStroke = Stroke(width = outerWidth)
                val innerStroke = Stroke(width = innerWidth)
                val outerCorner = CornerRadius(cornerDp.toPx())
                val outerInset = outerWidth / 2f
                val innerInset = outerWidth + innerWidth / 2f
                val innerCorner = CornerRadius((cornerDp.toPx() - outerWidth).coerceAtLeast(2f))
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        color = selectionInnerGapColor,
                        topLeft = Offset(innerInset, innerInset),
                        size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
                        cornerRadius = innerCorner,
                        style = innerStroke
                    )
                    drawRoundRect(
                        color = selectionOuterColor,
                        topLeft = Offset(outerInset, outerInset),
                        size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
                        cornerRadius = outerCorner,
                        style = outerStroke
                    )
                }
            }
        }
        isToday -> {
            // Crisp high-contrast luminous ring marking Today
            Modifier.drawWithCache {
                val glowWidth = 3.5.dp.toPx()
                val strokeWidth = 1.6.dp.toPx()
                val glowStroke = Stroke(width = glowWidth)
                val crispStroke = Stroke(width = strokeWidth)
                val corner = CornerRadius(cornerDp.toPx())
                val inset = strokeWidth / 2f
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        color = visual.textColor.copy(alpha = 0.25f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = glowStroke
                    )
                    drawRoundRect(
                        color = visual.textColor.copy(alpha = 0.90f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = crispStroke
                    )
                }
            }
        }
        visual.isDueDate -> {
            // Luminous crisp white double-glow border spotlighting the exact Estimated Due Date
            Modifier.drawWithCache {
                val glowWidth = 4.dp.toPx()
                val strokeWidth = 1.8.dp.toPx()
                val glowStroke = Stroke(width = glowWidth)
                val crispStroke = Stroke(width = strokeWidth)
                val corner = CornerRadius(cornerDp.toPx())
                val inset = strokeWidth / 2f
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = glowStroke
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.95f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = crispStroke
                    )
                }
            }
        }
        visual.isPredictedPeriod -> {
            // Dashed crimson contour distinguishing predicted from confirmed periods
            Modifier.drawWithCache {
                val strokeWidth = 1.3.dp.toPx()
                val inset = strokeWidth / 2f
                val dashStroke = Stroke(
                    width = strokeWidth,
                    pathEffect = PathEffect.dashPathEffect(PredictedDashIntervals, 0f)
                )
                val corner = CornerRadius(cornerDp.toPx())
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        color = visual.accentColor.copy(alpha = 0.85f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = dashStroke
                    )
                }
            }
        }
        else -> {
            Modifier.drawWithCache {
                val strokeWidth = 0.85.dp.toPx()
                val inset = strokeWidth / 2f
                val corner = CornerRadius(cornerDp.toPx())
                val rimStroke = Stroke(width = strokeWidth)
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        brush = CellRimBrush,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = rimStroke
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(cellAspect)
            .clip(shape)
            .then(bgModifier)
            .then(borderModifier)
            .combinedClickable(
                onClick = { onSelectDate(visual.date) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPressDate(visual.date)
                }
            )
            .padding(4.dp)
    ) {
        Text(
            text = visual.dayNum.toString(),
            color = visual.textColor,
            style = if (isToday || visual.isDueDate) DayTextStyleToday else DayTextStyleNormal,
            modifier = Modifier.align(Alignment.TopStart)
        )
        if (isToday) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(visual.textColor)
                    .align(Alignment.TopEnd)
            )
        }
        if (visual.isDueDate) {
            // Crisp 4-point star sparkle marking the exact Estimated Due Date
            val starColor = visual.textColor
            Box(
                modifier = Modifier
                    .size(10.5.dp)
                    .align(Alignment.BottomEnd)
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f
                        val inner = r * 0.30f
                        val star = Path().apply {
                            moveTo(cx, cy - r)
                            quadraticTo(cx, cy - inner, cx + r, cy)
                            quadraticTo(cx + inner, cy, cx, cy + r)
                            quadraticTo(cx, cy + inner, cx - r, cy)
                            quadraticTo(cx - inner, cy, cx, cy - r)
                            close()
                        }
                        onDrawBehind {
                            drawPath(path = star, color = starColor)
                        }
                    }
            )
        } else if (visual.dropletMode != DropletMode.NONE) {
            val isOutline = visual.dropletMode == DropletMode.OUTLINE
            val dropColor = visual.textColor
            Box(
                modifier = Modifier
                    .size(9.5.dp)
                    .align(Alignment.BottomEnd)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val drop = Path().apply {
                            moveTo(w * 0.5f, 0f)
                            cubicTo(w * 0.5f, 0f, w * 0.92f, h * 0.45f, w * 0.92f, h * 0.66f)
                            cubicTo(w * 0.92f, h * 0.87f, w * 0.73f, h, w * 0.5f, h)
                            cubicTo(w * 0.27f, h, w * 0.08f, h * 0.87f, w * 0.08f, h * 0.66f)
                            cubicTo(w * 0.08f, h * 0.45f, w * 0.5f, 0f, w * 0.5f, 0f)
                            close()
                        }
                        val outlineStroke = if (isOutline) Stroke(width = 1.2.dp.toPx()) else null
                        onDrawBehind {
                            if (outlineStroke != null) {
                                drawPath(path = drop, color = dropColor, style = outlineStroke)
                            } else {
                                drawPath(path = drop, color = dropColor)
                            }
                        }
                    }
            )
        }
    }
}

private fun calendarWashColor(info: DayClassification, isDark: Boolean): Color = when {
    info.isLoggedPeriod -> CyclePalette.CalendarPeriod
    info.isPredictedPeriod -> if (isDark) CyclePalette.CalendarPredictedDark else CyclePalette.CalendarPredictedLight
    info.fertility == FertilityStatus.FERTILE -> CyclePalette.CalendarFertile
    info.fertility == FertilityStatus.COULD_BE_FERTILE -> CyclePalette.CalendarCouldBe
    else -> CyclePalette.CalendarNotFertile
}
