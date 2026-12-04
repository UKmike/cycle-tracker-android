package com.example.cycletracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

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

private data class DayCellVisual(
    val date: LocalDate,
    val dayNum: Int,
    val bgColor: Color,
    val glowColor: Color,
    val bgBrush: Brush?,
    val accentColor: Color,
    val textColor: Color,
    val isPredictedPeriod: Boolean,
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
    scrollToDateRequest: LocalDate?,
    onScrollRequestConsumed: () -> Unit,
    onToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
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
        val targetIndex = months.indexOf(targetMonth)
        if (targetIndex >= 0) {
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
                    vertical = if (isCompactLandscape) 8.dp else 8.dp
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
                            fontFamily = MayaFontFamily,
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
                        fontFamily = MayaFontFamily,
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
                        isDark = isDark,
                        onSelectDate = onSelectDate,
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
                model = model
            ),
            fontFamily = MayaFontFamily,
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
    model: CycleModel
): String = when {
    !model.hasData -> "Tap 'Log Period' to begin"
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

@Composable
private fun MonthSection(
    month: YearMonth,
    todayDayOfMonth: Int?,
    selectedDayOfMonth: Int?,
    periodStarts: List<LocalDate>,
    model: CycleModel,
    periodLength: Int,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit,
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

            val bgColor: Color
            val glowColor: Color
            val accentColor: Color
            val textColor: Color
            when {
                !model.hasData -> {
                    bgColor = neutralCellBg
                    glowColor = neutralCellBg
                    accentColor = onSurfaceColor
                    textColor = onSurfaceColor
                }
                info.isLoggedPeriod -> {
                    bgColor = if (isDark) CyclePalette.CalendarPeriodDark else CyclePalette.CalendarPeriodLight
                    glowColor = if (isDark) CyclePalette.CalendarPeriodGlowDark else CyclePalette.CalendarPeriodGlowLight
                    accentColor = Color.White
                    textColor = if (isDark) CyclePalette.CalendarPeriodTextDark else CyclePalette.CalendarPeriodTextLight
                }
                info.isPredictedPeriod -> {
                    bgColor = if (isDark) CyclePalette.CalendarPredictedDark else CyclePalette.CalendarPredictedLight
                    glowColor = if (isDark) CyclePalette.CalendarPredictedGlowDark else CyclePalette.CalendarPredictedGlowLight
                    accentColor = if (isDark) CyclePalette.CalendarPredictedBorderDark else CyclePalette.CalendarPredictedBorderLight
                    textColor = if (isDark) CyclePalette.CalendarPredictedTextDark else CyclePalette.CalendarPredictedTextLight
                }
                info.fertility == FertilityStatus.FERTILE -> {
                    bgColor = if (isDark) CyclePalette.CalendarFertileDark else CyclePalette.CalendarFertileLight
                    glowColor = if (isDark) CyclePalette.CalendarFertileGlowDark else CyclePalette.CalendarFertileGlowLight
                    accentColor = CyclePalette.GreenDark
                    textColor = if (isDark) CyclePalette.CalendarFertileTextDark else CyclePalette.CalendarFertileTextLight
                }
                info.fertility == FertilityStatus.COULD_BE_FERTILE -> {
                    bgColor = if (isDark) CyclePalette.CalendarCouldBeDark else CyclePalette.CalendarCouldBeLight
                    glowColor = if (isDark) CyclePalette.CalendarCouldBeGlowDark else CyclePalette.CalendarCouldBeGlowLight
                    accentColor = CyclePalette.YellowDeep
                    textColor = if (isDark) CyclePalette.CalendarCouldBeTextDark else CyclePalette.CalendarCouldBeTextLight
                }
                else -> {
                    bgColor = if (isDark) CyclePalette.CalendarNotFertileDark else CyclePalette.CalendarNotFertileLight
                    glowColor = if (isDark) CyclePalette.CalendarNotFertileGlowDark else CyclePalette.CalendarNotFertileGlowLight
                    accentColor = CyclePalette.BlueDeep
                    textColor = if (isDark) CyclePalette.CalendarNotFertileTextDark else CyclePalette.CalendarNotFertileTextLight
                }
            }

            // Hue-shifted smooth transitions only on boundary cells (~25% of cells), keeping
            // solid/vertical-glow fills elsewhere to avoid extra shader work.
            val bgBrush: Brush? = if (!model.hasData) {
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
                    null
                } else {
                    Brush.horizontalGradient(listOf(leftColor, bgColor, rightColor))
                }
            }

            val dropletMode = when (info.periodStatus) {
                PeriodStatus.LOGGED_START -> DropletMode.SOLID
                PeriodStatus.PREDICTED_START -> DropletMode.OUTLINE
                else -> DropletMode.NONE
            }

            DayCellVisual(
                date = info.date,
                dayNum = idx + 1,
                bgColor = bgColor,
                glowColor = glowColor,
                bgBrush = bgBrush,
                accentColor = accentColor,
                textColor = textColor,
                isPredictedPeriod = model.hasData && info.isPredictedPeriod,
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
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    visual: DayCellVisual,
    isSelected: Boolean,
    isToday: Boolean,
    isCompactLandscape: Boolean,
    cellAspect: Float,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = if (isCompactLandscape) CellShapeLandscape else CellShapePortrait
    val cornerDp = if (isCompactLandscape) 9.dp else 11.dp
    val selectionOuterColor = MaterialTheme.colorScheme.onSurface
    val selectionInnerGapColor = MaterialTheme.colorScheme.surfaceContainerLow

    val bgModifier = if (visual.bgBrush != null) {
        Modifier.background(visual.bgBrush)
    } else {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(visual.glowColor, visual.bgColor)
            )
        )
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
                val rimBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.06f)
                    )
                )
                onDrawWithContent {
                    drawContent()
                    drawRoundRect(
                        brush = rimBrush,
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
            .clickable { onSelectDate(visual.date) }
            .padding(4.dp)
    ) {
        Text(
            text = visual.dayNum.toString(),
            color = visual.textColor,
            style = if (isToday) DayTextStyleToday else DayTextStyleNormal,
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
        if (visual.dropletMode != DropletMode.NONE) {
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
    info.isLoggedPeriod -> if (isDark) CyclePalette.CalendarPeriodDark else CyclePalette.CalendarPeriodLight
    info.isPredictedPeriod -> if (isDark) CyclePalette.CalendarPredictedDark else CyclePalette.CalendarPredictedLight
    info.fertility == FertilityStatus.FERTILE -> if (isDark) CyclePalette.CalendarFertileDark else CyclePalette.CalendarFertileLight
    info.fertility == FertilityStatus.COULD_BE_FERTILE -> if (isDark) CyclePalette.CalendarCouldBeDark else CyclePalette.CalendarCouldBeLight
    else -> if (isDark) CyclePalette.CalendarNotFertileDark else CyclePalette.CalendarNotFertileLight
}
