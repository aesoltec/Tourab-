package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.domain.DailyFigureInsight
import com.example.domain.DailyFigureOracle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyFigureWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val insight = DailyFigureOracle.getDailyFigure(context)
    appWidgetIds.forEach { widgetId ->
      val views = buildRemoteViews(context, insight)
      appWidgetManager.updateAppWidget(widgetId, views)
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    when (intent.action) {
      ACTION_CYCLE_DAILY_FIGURE -> {
        DailyFigureOracle.cycleNextFigureForToday(context)
        refreshAllWidgets(context)
      }
      Intent.ACTION_DATE_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      -> refreshAllWidgets(context)
    }
  }

  companion object {
    const val ACTION_CYCLE_DAILY_FIGURE = "com.example.widget.ACTION_CYCLE_DAILY_FIGURE"
    const val EXTRA_DAILY_FIGURE_BINARY = "extra_daily_figure_binary"

    fun refreshAllWidgets(context: Context) {
      val appContext = context.applicationContext
      val manager = AppWidgetManager.getInstance(appContext)
      val component = ComponentName(appContext, DailyFigureWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      if (ids.isEmpty()) return
      val insight = DailyFigureOracle.getDailyFigure(appContext)
      ids.forEach { id ->
        manager.updateAppWidget(id, buildRemoteViews(appContext, insight))
      }
    }

    fun isPinSupported(context: Context): Boolean {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
      return AppWidgetManager.getInstance(context.applicationContext).isRequestPinAppWidgetSupported
    }

    fun requestPinWidget(context: Context): Boolean {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
      val appContext = context.applicationContext
      val manager = AppWidgetManager.getInstance(appContext)
      if (!manager.isRequestPinAppWidgetSupported) return false
      val provider = ComponentName(appContext, DailyFigureWidgetProvider::class.java)
      return manager.requestPinAppWidget(provider, null, null)
    }

    fun buildRemoteViews(context: Context, insight: DailyFigureInsight): RemoteViews {
      val fig = insight.standardFigure
      val views = RemoteViews(context.packageName, R.layout.widget_daily_figure)

      val dateLabel = runCatching {
        SimpleDateFormat("d MMM", Locale.FRENCH).format(Date())
      }.getOrDefault("Aujourd'hui")

      views.setTextViewText(
        R.id.widget_header_label,
        if (insight.isCustomSelection) "ORACLE DU MOMENT" else "FIGURE DU JOUR",
      )
      views.setTextViewText(R.id.widget_date_badge, dateLabel)
      views.setTextViewText(R.id.widget_figure_name, fig.traditionalName)
      views.setTextViewText(
        R.id.widget_figure_meta,
        "M${fig.restingHouse} • ${fig.element.label} • ${fig.nature.label}",
      )
      views.setTextViewText(R.id.widget_figure_meaning, insight.quickMeaning)
      views.setTextViewText(R.id.widget_figure_keywords, insight.keywordsLabel)
      views.setTextViewText(R.id.widget_figure_dots, fig.rows.joinToString(" · "))

      val glyphBitmap = renderGeomancyGlyphBitmap(fig.rows)
      views.setImageViewBitmap(R.id.widget_figure_glyph, glyphBitmap)

      val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_DAILY_FIGURE_BINARY, fig.binaryCode)
      }
      val openPendingIntent = PendingIntent.getActivity(
        context,
        101,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)

      val cycleIntent = Intent(context, DailyFigureWidgetProvider::class.java).apply {
        action = ACTION_CYCLE_DAILY_FIGURE
      }
      val cyclePendingIntent = PendingIntent.getBroadcast(
        context,
        102,
        cycleIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      views.setOnClickPendingIntent(R.id.widget_refresh_btn, cyclePendingIntent)

      return views
    }

    /**
     * Dessine les 4 rangées de points (1 ou 2) en or sacré sur un Bitmap compact (< 100 Ko).
     */
    fun renderGeomancyGlyphBitmap(rows: List<Int>): Bitmap {
      val width = 132
      val height = 168
      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x38D89A5B
        strokeWidth = 2f
      }
      val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x40E7B84F
        style = Paint.Style.FILL
      }
      val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE7B84F.toInt()
        style = Paint.Style.FILL
      }

      val safeRows = if (rows.size == 4) rows else listOf(1, 1, 2, 1)
      val stepY = height / 4f
      val radius = 12f
      val centerX = width * 0.5f
      val leftX = width * 0.30f
      val rightX = width * 0.70f

      safeRows.forEachIndexed { index, count ->
        val cy = stepY * index + stepY / 2f
        canvas.drawLine(10f, cy, width - 10f, cy, guidePaint)
        if (count == 1) {
          canvas.drawCircle(centerX, cy, radius * 1.45f, haloPaint)
          canvas.drawCircle(centerX, cy, radius, dotPaint)
        } else {
          canvas.drawCircle(leftX, cy, radius * 1.45f, haloPaint)
          canvas.drawCircle(leftX, cy, radius, dotPaint)
          canvas.drawCircle(rightX, cy, radius * 1.45f, haloPaint)
          canvas.drawCircle(rightX, cy, radius, dotPaint)
        }
      }
      return bitmap
    }
  }
}
