package com.example.cycletracker.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.cycletracker.MainActivity
import com.example.cycletracker.R
import com.example.cycletracker.data.CycleRepository
import com.example.cycletracker.domain.CycleCalculator
import com.example.cycletracker.domain.CycleModel
import com.example.cycletracker.domain.DayClassification
import com.example.cycletracker.domain.FertilityStatus
import com.example.cycletracker.notifications.CycleReminderScheduler
import com.example.cycletracker.ui.CyclePalette
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class CycleWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleMidnightUpdate(context, assumeHasWidgets = true)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelMidnightUpdate(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val batch = loadWidgetBatchData(context)
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, batch)
        }
        batch.repo.setLastWidgetRenderSlot(batch.renderSlot)
        scheduleMidnightUpdate(
            context,
            assumeHasWidgets = true,
            needsMiddayRefreshToday = batch.needsMiddayRefreshToday
        )
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val batch = loadWidgetBatchData(context)
        updateWidget(context, appWidgetManager, appWidgetId, batch, newOptions)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_MIDNIGHT_UPDATE,
            Intent.ACTION_DATE_CHANGED -> {
                updateAllWidgets(context, onlyIfSlotChanged = true)
            }
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                updateAllWidgets(context, onlyIfSlotChanged = false)
                CycleReminderScheduler.reschedule(context)
            }
        }
    }

    companion object {
        private const val ACTION_MIDNIGHT_UPDATE =
            "com.example.cycletracker.action.MIDNIGHT_WIDGET_UPDATE"
        private const val MIDNIGHT_REQUEST_CODE = 1001

        fun updateAllWidgets(context: Context, onlyIfSlotChanged: Boolean = false) {
            val manager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, CycleWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(componentName)
            if (ids.isEmpty()) {
                cancelMidnightUpdate(context)
                return
            }

            val repo = CycleRepository(context)
            val today = LocalDate.now()
            val batch = loadWidgetBatchData(context, repo, today)
            if (onlyIfSlotChanged && repo.getLastWidgetRenderSlot() == batch.renderSlot) {
                scheduleMidnightUpdate(
                    context,
                    assumeHasWidgets = true,
                    needsMiddayRefreshToday = batch.needsMiddayRefreshToday
                )
                return
            }

            for (id in ids) {
                updateWidget(context, manager, id, batch)
            }
            repo.setLastWidgetRenderSlot(batch.renderSlot)
            scheduleMidnightUpdate(
                context,
                assumeHasWidgets = true,
                needsMiddayRefreshToday = batch.needsMiddayRefreshToday
            )
        }

        private fun midnightPendingIntent(context: Context, flags: Int): PendingIntent? {
            val intent = Intent(context, CycleWidgetProvider::class.java).apply {
                action = ACTION_MIDNIGHT_UPDATE
            }
            return PendingIntent.getBroadcast(
                context,
                MIDNIGHT_REQUEST_CODE,
                intent,
                flags
            )
        }

        fun scheduleMidnightUpdate(
            context: Context,
            assumeHasWidgets: Boolean = false,
            needsMiddayRefreshToday: Boolean? = null
        ) {
            if (!assumeHasWidgets) {
                val manager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, CycleWidgetProvider::class.java)
                if (manager.getAppWidgetIds(componentName).isEmpty()) return
            }

            val needsMidday = needsMiddayRefreshToday ?: run {
                val repo = CycleRepository(context)
                val starts = repo.getPeriodStarts()
                val settings = repo.getSettings()
                val model = CycleCalculator.computeModel(starts)
                if (!model.hasData) {
                    false
                } else {
                    val days = CycleCalculator.classifyRange(
                        startDate = LocalDate.now().minusDays(1),
                        dayCount = 3,
                        periodStarts = starts,
                        model = model,
                        periodLength = settings.periodLength
                    )
                    CyclePalette.needsMiddayRefresh(days[0], days[1], days[2], hasData = true)
                }
            }

            val nextRefreshMillis = CyclePalette.computeNextRefreshMillis(needsMidday)

            val pi = midnightPendingIntent(
                context,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            ) ?: return
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.set(AlarmManager.RTC, nextRefreshMillis, pi)
        }

        private fun cancelMidnightUpdate(context: Context) {
            val existing = midnightPendingIntent(
                context,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            ) ?: return
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(existing)
            existing.cancel()
        }

        private fun styleForDay(info: DayClassification): WidgetStyle = when {
            info.isLoggedPeriod -> WidgetStyle(
                textColor = CyclePalette.ARGB_WIDGET_TEXT_PERIOD,
                footerColor = CyclePalette.ARGB_WIDGET_FOOTER_PERIOD,
                statusLabel = "Period"
            )
            info.isPredictedPeriod -> WidgetStyle(
                textColor = CyclePalette.ARGB_WIDGET_TEXT_LIKELY,
                footerColor = CyclePalette.ARGB_WIDGET_FOOTER_LIKELY,
                statusLabel = "Likely Period"
            )
            info.fertility == FertilityStatus.FERTILE -> WidgetStyle(
                textColor = CyclePalette.ARGB_GREEN_LUMINOUS,
                footerColor = CyclePalette.ARGB_WIDGET_FOOTER_FERTILE,
                statusLabel = "Fertile"
            )
            info.fertility == FertilityStatus.COULD_BE_FERTILE -> WidgetStyle(
                textColor = CyclePalette.ARGB_YELLOW_LUMINOUS,
                footerColor = CyclePalette.ARGB_WIDGET_FOOTER_COULD_BE,
                statusLabel = "Could Be Fertile"
            )
            else -> WidgetStyle(
                textColor = CyclePalette.ARGB_BLUE_LUMINOUS,
                footerColor = CyclePalette.ARGB_WIDGET_FOOTER_NOT_FERTILE,
                statusLabel = "Not Fertile"
            )
        }

        private fun loadWidgetBatchData(
            context: Context,
            repo: CycleRepository = CycleRepository(context),
            today: LocalDate = LocalDate.now()
        ): WidgetBatchData {
            val starts = repo.getPeriodStarts()
            val settings = repo.getSettings()
            val model = CycleCalculator.computeModel(starts)
            val threeDays = CycleCalculator.classifyRange(
                startDate = today.minusDays(1),
                dayCount = 3,
                periodStarts = starts,
                model = model,
                periodLength = settings.periodLength
            )
            val yesterdayInfo = threeDays[0]
            val info = threeDays[1]
            val tomorrowInfo = threeDays[2]
            val nowTime = LocalTime.now()
            val afterNoon = !nowTime.isBefore(LocalTime.NOON)
            val transition = CyclePalette.resolveMidStageTransition(
                yesterdayInfo = yesterdayInfo,
                todayInfo = info,
                tomorrowInfo = tomorrowInfo,
                hasData = model.hasData,
                nowTime = nowTime
            )
            val needsMiddayRefresh = CyclePalette.needsMiddayRefresh(
                yesterdayInfo = yesterdayInfo,
                todayInfo = info,
                tomorrowInfo = tomorrowInfo,
                hasData = model.hasData
            )
            val renderSlot = today.toEpochDay() * 4L +
                (if (afterNoon) 2L else 0L) +
                (if (transition != null) 1L else 0L)
            val cycleColors = CyclePalette.computeCycleDayArgbColors(starts, model, settings.periodLength)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val todayStyle = styleForDay(info)
            val style = if (transition != null) {
                val partnerStyle = styleForDay(transition.partnerInfo)
                todayStyle.copy(
                    textColor = CyclePalette.blendArgb(todayStyle.textColor, partnerStyle.textColor, 0.5f),
                    footerColor = CyclePalette.blendArgb(todayStyle.footerColor, partnerStyle.footerColor, 0.5f)
                )
            } else {
                todayStyle
            }

            return WidgetBatchData(
                repo = repo,
                today = today,
                renderSlot = renderSlot,
                needsMiddayRefreshToday = needsMiddayRefresh,
                midStageTransition = transition,
                model = model,
                info = info,
                cycleColors = cycleColors,
                style = style,
                launchPendingIntent = pendingIntent
            )
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            batch: WidgetBatchData,
            optionsOverride: Bundle? = null
        ) {
            val options = optionsOverride ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val isCompact1x1 = minWidthDp < 110 || minHeightDp < 90

            val model = batch.model
            val info = batch.info
            val style = batch.style

            val views = RemoteViews(context.packageName, R.layout.widget_cycle)
            views.setOnClickPendingIntent(R.id.widget_root, batch.launchPendingIntent)

            val portraitWidthDp = max(minWidthDp, 56)
            val portraitHeightDp = max(
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minHeightDp),
                max(minHeightDp, 56)
            )

            val bgBitmap = renderWidgetBackgroundBitmap(
                context = context,
                widthDp = portraitWidthDp,
                heightDp = portraitHeightDp,
                isCompact = isCompact1x1,
                accentColor = style.textColor,
                cycleColors = batch.cycleColors,
                todayInfo = info,
                midStageTransition = batch.midStageTransition
            )
            views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)

            views.setTextColor(R.id.widget_status_badge, style.textColor)
            views.setTextColor(R.id.widget_days_number, style.textColor)
            views.setTextColor(R.id.widget_days_unit, style.textColor)
            views.setTextColor(R.id.widget_compact_days_number, style.textColor)
            views.setTextColor(R.id.widget_compact_unit, style.textColor)
            views.setTextColor(R.id.widget_subtitle, style.textColor)
            views.setTextColor(R.id.widget_footer, style.footerColor)

            // Adapt layout density for 1x1 (auto-sizing compact text) vs larger sizes
            val metrics = context.resources.displayMetrics
            if (isCompact1x1) {
                val padPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 10f, metrics
                ).toInt()
                views.setViewPadding(R.id.widget_content, padPx, padPx, padPx, padPx)
                views.setViewVisibility(R.id.widget_status_badge, View.GONE)
                views.setViewVisibility(R.id.widget_full_days_row, View.GONE)
                views.setViewVisibility(R.id.widget_compact_days_number, View.VISIBLE)
                views.setViewVisibility(R.id.widget_compact_unit, View.VISIBLE)
                views.setViewVisibility(R.id.widget_subtitle, View.GONE)
                views.setViewVisibility(R.id.widget_footer, View.GONE)
            } else {
                val padPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 20f, metrics
                ).toInt()
                views.setViewPadding(R.id.widget_content, padPx, padPx, padPx, padPx)
                views.setViewVisibility(R.id.widget_status_badge, View.VISIBLE)
                views.setViewVisibility(R.id.widget_full_days_row, View.VISIBLE)
                views.setViewVisibility(R.id.widget_compact_days_number, View.GONE)
                views.setViewVisibility(R.id.widget_compact_unit, View.GONE)
                views.setViewVisibility(R.id.widget_subtitle, View.VISIBLE)
                views.setViewVisibility(R.id.widget_footer, View.VISIBLE)
                views.setTextViewTextSize(R.id.widget_days_number, TypedValue.COMPLEX_UNIT_SP, 42f)
                views.setTextViewTextSize(R.id.widget_days_unit, TypedValue.COMPLEX_UNIT_SP, 14f)
                views.setTextViewTextSize(R.id.widget_subtitle, TypedValue.COMPLEX_UNIT_SP, 12f)
            }

            val badgeText: String
            val numberText: String
            val unitText: String
            val compactUnitText: String
            val subtitleText: String
            val footerText: String

            if (!model.hasData || info.daysToNextPeriod == null || info.nextPeriodDate == null) {
                badgeText = style.statusLabel
                numberText = "--"
                unitText = "days"
                compactUnitText = "Days"
                subtitleText = "to next period"
                footerText = "Tap to log period"
            } else if (info.daysLate > 0) {
                val late = info.daysLate
                badgeText = "Period Late"
                numberText = late.toString()
                unitText = if (late == 1) "day" else "days"
                compactUnitText = if (late == 1) "Day late" else "Days late"
                subtitleText = "late"
                val expectedStr = info.expectedPeriodDate?.format(CyclePalette.SHORT_DATE_FMT)
                    ?: info.nextPeriodDate.format(CyclePalette.SHORT_DATE_FMT)
                footerText = "Day ${model.averageCycleLength + late} • Expected $expectedStr"
            } else {
                val days = info.daysToNextPeriod
                badgeText = style.statusLabel
                numberText = days.toString()
                unitText = if (days == 1) "day" else "days"
                compactUnitText = if (days == 1) "Day" else "Days"
                subtitleText = if (days == 0) "period expected today" else "to next period"
                footerText = "Day ${info.cycleDay} • Next ${info.nextPeriodDate.format(CyclePalette.SHORT_DATE_FMT)}"
            }

            views.setTextViewText(R.id.widget_status_badge, badgeText)
            if (isCompact1x1) {
                views.setTextViewText(R.id.widget_compact_days_number, numberText)
                views.setTextViewText(R.id.widget_compact_unit, compactUnitText)
            } else {
                views.setTextViewText(R.id.widget_days_number, numberText)
                views.setTextViewText(R.id.widget_days_unit, unitText)
                views.setTextViewText(R.id.widget_subtitle, subtitleText)
                views.setTextViewText(R.id.widget_footer, footerText)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
            bgBitmap.recycle()
        }

        private fun renderWidgetBackgroundBitmap(
            context: Context,
            widthDp: Int,
            heightDp: Int,
            isCompact: Boolean,
            accentColor: Int,
            cycleColors: IntArray,
            todayInfo: DayClassification,
            midStageTransition: CyclePalette.MidStageTransition?
        ): Bitmap {
            val density = context.resources.displayMetrics.density
            // Cap bitmap dimensions to keep RemoteViews memory low while staying crisp
            val maxDim = 600f
            val rawW = widthDp * density
            val rawH = heightDp * density
            val scale = min(1f, maxDim / max(rawW, rawH))
            val w = max(140, (rawW * scale).toInt())
            val h = max(140, (rawH * scale).toInt())
            val dp = density * scale

            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val strokeWidth = (if (isCompact) 4.2f else 6f) * dp
            val haloR = (if (isCompact) 5.5f else 8.5f) * dp
            val dotR = (if (isCompact) 3.5f else 5.5f) * dp
            val cardInset = 1.5f * dp
            // Keep the ring concentrically inset from cardRect by at least haloR + 0.5dp
            // so the full day marker halo never clips at straight edges or rounded corners.
            val ringInset = max(
                cardInset + haloR + 0.5f * dp,
                cardInset + strokeWidth / 2f + (if (isCompact) 2f else 3f) * dp
            )

            val cardCorner = min(
                (if (isCompact) 18f else 28f) * dp,
                (min(w, h) - cardInset * 2f) / 2f
            )
            val ringCorner = max(
                4f * dp,
                cardCorner - (ringInset - cardInset)
            )

            // 1. Diagonal gradient rounded card fill + frosted glass sheen + faint wave silhouette
            val cardRect = RectF(cardInset, cardInset, w - cardInset, h - cardInset)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = LinearGradient(
                    cardRect.left, cardRect.top,
                    cardRect.right, cardRect.bottom,
                    intArrayOf(
                        CyclePalette.ARGB_WIDGET_BG_START,
                        CyclePalette.ARGB_WIDGET_BG_MID,
                        CyclePalette.ARGB_WIDGET_BG_END
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cardRect, cardCorner, cardCorner, fillPaint)

            // Clip translucent tide silhouette & aura strictly inside the cycle perimeter ring
            // so the wave never spills past the ring into the outer black border.
            val hasRing = cycleColors.isNotEmpty()
            val innerInset = if (hasRing) ringInset + strokeWidth / 2f else cardInset
            val waveRect = RectF(innerInset, innerInset, w - innerInset, h - innerInset)
            val waveCorner = if (hasRing) {
                max(2f * dp, ringCorner - strokeWidth / 2f)
            } else {
                cardCorner
            }
            val waveClip = Path().apply {
                addRoundRect(waveRect, waveCorner, waveCorner, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(waveClip)
            drawSubtleWaveSilhouette(canvas, waveRect, accentColor, isCompact, dp)
            canvas.restore()

            // Frosted top-left glass sheen
            val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = LinearGradient(
                    cardRect.left, cardRect.top,
                    cardRect.left, cardRect.top + cardRect.height() * 0.65f,
                    intArrayOf(Color.argb(28, 255, 255, 255), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cardRect, cardCorner, cardCorner, sheenPaint)

            // Delicate inner specular glass border
            val glassBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                this.strokeWidth = 1.2f * dp
                shader = LinearGradient(
                    cardRect.left, cardRect.top,
                    cardRect.right, cardRect.bottom,
                    intArrayOf(Color.argb(64, 255, 255, 255), Color.argb(16, 255, 255, 255)),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            val borderRect = RectF(
                cardRect.left + 0.6f * dp,
                cardRect.top + 0.6f * dp,
                cardRect.right - 0.6f * dp,
                cardRect.bottom - 0.6f * dp
            )
            canvas.drawRoundRect(borderRect, cardCorner, cardCorner, glassBorderPaint)

            // 2. If cycle data exists, draw the cycle-colored perimeter outline starting at top-center
            if (cycleColors.isNotEmpty()) {
                val left = ringInset
                val top = ringInset
                val right = w - ringInset
                val bottom = h - ringInset
                val midX = w / 2f

                val arcRect = RectF()
                val perimeter = Path().apply {
                    moveTo(midX, top)
                    lineTo(right - ringCorner, top)
                    arcRect.set(right - 2 * ringCorner, top, right, top + 2 * ringCorner)
                    arcTo(arcRect, -90f, 90f, false)
                    lineTo(right, bottom - ringCorner)
                    arcRect.set(right - 2 * ringCorner, bottom - 2 * ringCorner, right, bottom)
                    arcTo(arcRect, 0f, 90f, false)
                    lineTo(left + ringCorner, bottom)
                    arcRect.set(left, bottom - 2 * ringCorner, left + 2 * ringCorner, bottom)
                    arcTo(arcRect, 90f, 90f, false)
                    lineTo(left, top + ringCorner)
                    arcRect.set(left, top, left + 2 * ringCorner, top + 2 * ringCorner)
                    arcTo(arcRect, 180f, 90f, false)
                    lineTo(midX, top)
                }

                val pm = PathMeasure(perimeter, false)
                val totalLength = pm.length
                val segPath = Path()
                val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    this.strokeWidth = strokeWidth
                    strokeCap = Paint.Cap.BUTT
                }

                val count = cycleColors.size
                val totalSteps = count * 8
                for (step in 0 until totalSteps) {
                    val d0 = totalLength * step / totalSteps
                    val d1 = min(totalLength, totalLength * (step + 1) / totalSteps + 0.6f)
                    val dayPos = count * (step + 0.5f) / totalSteps
                    segPath.reset()
                    pm.getSegment(d0, d1, segPath, true)
                    segPaint.color = CyclePalette.sampleSmoothCycleColorArgb(cycleColors, dayPos)
                    canvas.drawPath(segPath, segPaint)
                }

                // Top-center tick marking Cycle Day 1 (period start)
                val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    this.strokeWidth = (if (isCompact) 1.6f else 2f) * dp
                    strokeCap = Paint.Cap.ROUND
                    color = Color.WHITE
                }
                canvas.drawLine(
                    midX, top - strokeWidth * 0.6f,
                    midX, top + strokeWidth * 0.6f,
                    tickPaint
                )

                // Highlight current cycle day on the outline (opaque halo + deep solid dot).
                // During a midday-to-midday transition, place the dot halfway between the two days
                // and blend the halo/dot colors 50/50.
                val currentDay = todayInfo.cycleDay
                if (currentDay != null) {
                    val clampedIndex = ((currentDay - 1) % count + count) % count
                    val daySlot = when (midStageTransition?.dayDirection) {
                        -1 -> clampedIndex.toFloat()
                        +1 -> ((clampedIndex + 1f) % count)
                        else -> clampedIndex + 0.5f
                    }
                    val partnerIndex = when (midStageTransition?.dayDirection) {
                        -1 -> (clampedIndex - 1 + count) % count
                        +1 -> (clampedIndex + 1) % count
                        else -> null
                    }
                    val midDist = totalLength * daySlot / count
                    val pos = FloatArray(2)
                    pm.getPosTan(midDist, pos, null)

                    val packed = CyclePalette.markerColorsArgb(
                        phaseArgb = cycleColors[clampedIndex],
                        nextPhaseArgb = partnerIndex?.let { cycleColors[it] }
                    )
                    val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                    }
                    markerPaint.color = CyclePalette.unpackHalo(packed)
                    canvas.drawCircle(pos[0], pos[1], haloR, markerPaint)
                    markerPaint.color = CyclePalette.unpackDot(packed)
                    canvas.drawCircle(pos[0], pos[1], dotR, markerPaint)
                }
            }

            return bitmap
        }

        private fun drawSubtleWaveSilhouette(
            canvas: Canvas,
            cardRect: RectF,
            accentColor: Int,
            isCompact: Boolean,
            dp: Float
        ) {
            val w = cardRect.width()
            val h = cardRect.height()
            if (w <= 0f || h <= 0f) return

            val amp = (if (isCompact) 4.5f else 7.5f) * dp
            val amp2 = amp * 0.45f
            val freq1 = (2.0 * PI / (w * 0.85f)).toFloat()
            val freq2 = (2.0 * PI / (w * 1.7f)).toFloat()
            val stepPx = max(4f, 6f * dp)

            val base1 = cardRect.top + h * 0.72f
            val base2 = cardRect.top + h * 0.81f
            val path1 = Path().apply { moveTo(cardRect.left, cardRect.bottom) }
            val crestPath = Path()
            val path2 = Path().apply { moveTo(cardRect.left, cardRect.bottom) }

            var x = 0f
            var first = true
            while (x < w) {
                val sec = cos(x * freq2) * amp2
                val y1 = base1 + sin(x * freq1 + 0.6f) * amp + sec
                path1.lineTo(cardRect.left + x, y1)
                if (first) {
                    crestPath.moveTo(cardRect.left + x, y1)
                    first = false
                } else {
                    crestPath.lineTo(cardRect.left + x, y1)
                }
                path2.lineTo(cardRect.left + x, base2 + sin(x * freq1 + 2.4f) * amp + sec)
                x += stepPx
            }
            val endSec = cos(w * freq2) * amp2
            val endY1 = base1 + sin(w * freq1 + 0.6f) * amp + endSec
            path1.lineTo(cardRect.right, endY1)
            crestPath.lineTo(cardRect.right, endY1)
            path1.lineTo(cardRect.right, cardRect.bottom)
            path1.close()
            path2.lineTo(cardRect.right, base2 + sin(w * freq1 + 2.4f) * amp + endSec)
            path2.lineTo(cardRect.right, cardRect.bottom)
            path2.close()

            val r = Color.red(accentColor)
            val g = Color.green(accentColor)
            val b = Color.blue(accentColor)

            // Soft internal phase aura radiating from the lower-right tide
            val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = android.graphics.RadialGradient(
                    cardRect.left + w * 0.72f,
                    cardRect.top + h * 0.76f,
                    max(w, h) * 0.75f,
                    intArrayOf(Color.argb(42, r, g, b), Color.argb(14, r, g, b), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(cardRect, auraPaint)

            val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            wavePaint.color = Color.argb(28, r, g, b)
            canvas.drawPath(path1, wavePaint)
            wavePaint.color = Color.argb(18, r, g, b)
            canvas.drawPath(path2, wavePaint)

            // Delicate luminous crest stroke echoing the in-app Hero Card tide
            val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (if (isCompact) 0.9f else 1.3f) * dp
                color = Color.argb(88, r, g, b)
            }
            canvas.drawPath(crestPath, crestPaint)
        }

        private data class WidgetStyle(
            val textColor: Int,
            val footerColor: Int,
            val statusLabel: String
        )

        private class WidgetBatchData(
            val repo: CycleRepository,
            val today: LocalDate,
            val renderSlot: Long,
            val needsMiddayRefreshToday: Boolean,
            val midStageTransition: CyclePalette.MidStageTransition?,
            val model: CycleModel,
            val info: DayClassification,
            val cycleColors: IntArray,
            val style: WidgetStyle,
            val launchPendingIntent: PendingIntent
        )
    }
}
