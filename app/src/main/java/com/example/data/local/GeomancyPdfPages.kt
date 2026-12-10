package com.example.data.local

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation

internal object GeomancyPdfPages {

  const val PAGE_WIDTH = 595
  const val PAGE_HEIGHT = 842
  const val MARGIN = 32f
  const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

  private val primaryColor = Color.rgb(120, 62, 22)
  private val accentColor = Color.rgb(184, 128, 36)
  private val softSurface = Color.rgb(248, 243, 236)
  private val borderColor = Color.rgb(214, 198, 178)
  private val inkColor = Color.rgb(34, 28, 24)
  private val mutedColor = Color.rgb(102, 92, 84)

  fun drawPageOneBoard(
    canvas: Canvas,
    themeTitle: String,
    dateLabel: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
  ) {
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 16.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(252, 238, 214)
      textSize = 10f
    }
    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      textSize = 12f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkColor
      textSize = 9.5f
    }
    val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = mutedColor
      textSize = 8.5f
    }

    canvas.drawRoundRect(
      RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 78f),
      12f,
      12f,
      Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor },
    )
    drawWrappedText(canvas, themeTitle, MARGIN + 14f, MARGIN + 23f, CONTENT_WIDTH - 108f, titlePaint, 19f, maxLines = 2)
    canvas.drawText("Rapport complet du $dateLabel • ${interpretation.taskinUsed.title}", MARGIN + 14f, MARGIN + 65f, headerSubPaint)

    val badgeRect = RectF(PAGE_WIDTH - MARGIN - 82f, MARGIN + 15f, PAGE_WIDTH - MARGIN - 12f, MARGIN + 55f)
    canvas.drawRoundRect(badgeRect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })
    val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 16f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("${interpretation.harmonyScore}%", badgeRect.centerX(), badgeRect.centerY() + 6f, scorePaint)

    var curY = MARGIN + 90f
    val infoRect = RectF(MARGIN, curY, PAGE_WIDTH - MARGIN, curY + 54f)
    canvas.drawRoundRect(infoRect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = softSurface })
    val targetHouseMeta = houses.firstOrNull { it.number == interpretation.questionHouse }
    val targetLabel = targetHouseMeta?.traditionalName ?: "Maison M${interpretation.questionHouse}"
    canvas.drawText("Verdict : ${interpretation.verdictTitle}", MARGIN + 12f, curY + 18f, headingPaint)
    drawWrappedText(
      canvas = canvas,
      text = "Question : ${interpretation.question}  |  Cible : $targetLabel",
      x = MARGIN + 12f,
      startY = curY + 34f,
      maxWidth = CONTENT_WIDTH - 24f,
      paint = bodyPaint,
      lineHeight = 13f,
      maxLines = 2,
    )

    curY += 66f
    canvas.drawText("Tableau Géomantique Complet (8 / 4 / 2 / 2 — Droite vers Gauche)", MARGIN, curY, headingPaint)
    curY += 10f

    curY = drawTakhtRow(canvas, listOf(8, 7, 6, 5, 4, 3, 2, 1), chart, interpretation.questionHouse, curY, 92f) + 7f
    curY = drawTakhtRow(canvas, listOf(12, 11, 10, 9), chart, interpretation.questionHouse, curY, 88f) + 7f
    curY = drawTakhtRow(canvas, listOf(14, 13), chart, interpretation.questionHouse, curY, 86f) + 7f
    curY = drawTakhtRow(canvas, listOf(16, 15), chart, interpretation.questionHouse, curY, 86f) + 14f

    canvas.drawText("Repères Principaux & Équilibre du Thème (Mizan)", MARGIN, curY, headingPaint)
    curY += 14f
    for (line in GeomancyPdfReportData.buildPageOneSummaryLines(chart, interpretation)) {
      if (curY > PAGE_HEIGHT - MARGIN - 18f) break
      curY = drawWrappedText(canvas, line, MARGIN, curY, CONTENT_WIDTH, bodyPaint, 13f, maxLines = 4) + 3f
    }

    canvas.drawText("Page 1 — Tableau Géomantique 8 / 4 / 2 / 2", MARGIN, PAGE_HEIGHT - 14f, mutedPaint)
  }

  fun drawPageTwoHousesTable(
    canvas: Canvas,
    themeTitle: String,
    dateLabel: String,
    chart: GeomancyChart,
    houses: List<GeomancyHouse>,
    questionHouse: Int,
  ) {
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })

    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      textSize = 12f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = mutedColor
      textSize = 9f
    }
    val rowTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      textSize = 9.2f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val rowBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkColor
      textSize = 8.6f
    }

    canvas.drawText("Détail Complet des 16 Maisons (M1 à M16) — $themeTitle", MARGIN, MARGIN + 12f, headingPaint)
    canvas.drawText("Classement des maisons selon Manbaʿ uṣūl ar-raml • $dateLabel", MARGIN, MARGIN + 25f, subPaint)
    canvas.drawLine(MARGIN, MARGIN + 31f, PAGE_WIDTH - MARGIN, MARGIN + 31f, Paint().apply { color = borderColor; strokeWidth = 1f })

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    var curY = MARGIN + 40f
    val rowHeight = 44.5f
    GeomancyPdfReportData.buildHouseDetailRows(chart, houses, questionHouse).forEach { row ->
      val rect = RectF(MARGIN, curY, PAGE_WIDTH - MARGIN, curY + rowHeight - 3f)
      fillPaint.color = when {
        row.isTarget -> Color.rgb(253, 243, 224)
        row.houseNumber % 2 == 0 -> Color.rgb(250, 248, 245)
        else -> softSurface
      }
      canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
      strokePaint.color = if (row.isTarget) accentColor else borderColor
      strokePaint.strokeWidth = if (row.isTarget) 1.3f else 0.7f
      canvas.drawRoundRect(rect, 6f, 6f, strokePaint)

      canvas.drawText(row.headerLeft, MARGIN + 8f, curY + 12.5f, rowTitlePaint)
      canvas.drawText(
        row.headerRight,
        PAGE_WIDTH - MARGIN - 8f,
        curY + 12.5f,
        Paint(rowTitlePaint).apply {
          textAlign = Paint.Align.RIGHT
          color = if (row.isTarget) accentColor else inkColor
        },
      )
      drawWrappedText(canvas, row.roleText, MARGIN + 8f, curY + 24.5f, CONTENT_WIDTH - 16f, rowBodyPaint, 10.5f, maxLines = 2)
      curY += rowHeight
    }

    canvas.drawText("Page 2 — Les 16 Maisons & Figures Occupantes", MARGIN, PAGE_HEIGHT - 14f, subPaint)
  }

  fun drawInterpretationPages(
    document: PdfDocument,
    startPageNumber: Int,
    themeTitle: String,
    dateLabel: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    personalNotes: String,
  ) {
    val sections = GeomancyPdfReportData.buildInterpretationSections(chart, interpretation, personalNotes)

    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      textSize = 11f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkColor
      textSize = 9.4f
    }
    val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = mutedColor
      textSize = 8.6f
    }

    var pageNum = startPageNumber
    var page = startInterpretationPage(document, pageNum, themeTitle, dateLabel, interpretation, headingPaint, mutedPaint)
    var curY = MARGIN + 44f
    val maxPageY = PAGE_HEIGHT - MARGIN - 20f

    for ((title, body) in sections) {
      val lines = wrapLines(body, CONTENT_WIDTH - 4f, bodyPaint)
      val neededHeight = 15f + lines.size * 12f + 10f
      if (curY + neededHeight > maxPageY && curY > MARGIN + 60f) {
        page.canvas.drawText("Page $pageNum — Interprétations & Conseils", MARGIN, PAGE_HEIGHT - 14f, mutedPaint)
        document.finishPage(page)
        pageNum++
        page = startInterpretationPage(document, pageNum, themeTitle, dateLabel, interpretation, headingPaint, mutedPaint)
        curY = MARGIN + 44f
      }

      val isNotes = title.startsWith("13.")
      if (isNotes) {
        val boxTop = curY - 4f
        val boxBottom = minOf(maxPageY, boxTop + 16f + lines.size * 12f + 8f)
        page.canvas.drawRoundRect(
          RectF(MARGIN, boxTop, PAGE_WIDTH - MARGIN, boxBottom),
          8f,
          8f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply { color = softSurface },
        )
      }

      page.canvas.drawText(title, MARGIN + if (isNotes) 8f else 0f, curY + 8f, headingPaint)
      curY += 20f
      for (line in lines) {
        if (curY > maxPageY) {
          page.canvas.drawText("Page $pageNum — Interprétations & Conseils", MARGIN, PAGE_HEIGHT - 14f, mutedPaint)
          document.finishPage(page)
          pageNum++
          page = startInterpretationPage(document, pageNum, themeTitle, dateLabel, interpretation, headingPaint, mutedPaint)
          curY = MARGIN + 44f
        }
        page.canvas.drawText(line, MARGIN + if (isNotes) 8f else 0f, curY, bodyPaint)
        curY += 12f
      }
      curY += 10f
    }

    page.canvas.drawText("Page $pageNum — Interprétations & Conseils (Fin du rapport)", MARGIN, PAGE_HEIGHT - 14f, mutedPaint)
    document.finishPage(page)
  }

  private fun startInterpretationPage(
    document: PdfDocument,
    pageNumber: Int,
    themeTitle: String,
    dateLabel: String,
    interpretation: GeomancyInterpretation,
    headingPaint: Paint,
    mutedPaint: Paint,
  ): PdfDocument.Page {
    val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
    val canvas = page.canvas
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })
    canvas.drawText("Interprétations Complètes — $themeTitle", MARGIN, MARGIN + 12f, headingPaint)
    canvas.drawText("Consultation du $dateLabel • ${interpretation.taskinUsed.title}", MARGIN, MARGIN + 25f, mutedPaint)
    canvas.drawLine(MARGIN, MARGIN + 31f, PAGE_WIDTH - MARGIN, MARGIN + 31f, Paint().apply { color = borderColor; strokeWidth = 1f })
    return page
  }

  private fun drawTakhtRow(
    canvas: Canvas,
    houseNumbers: List<Int>,
    chart: GeomancyChart,
    targetHouse: Int,
    topY: Float,
    rowHeight: Float,
  ): Float {
    val gap = 5f
    val count = houseNumbers.size
    val cellWidth = (CONTENT_WIDTH - gap * (count - 1)) / count
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textSize = if (count >= 8) 8.3f else 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkColor
      textSize = if (count >= 8) 7.4f else 8.8f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = mutedColor
      textSize = if (count >= 8) 6.9f else 7.8f
      textAlign = Paint.Align.CENTER
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }

    houseNumbers.forEachIndexed { idx, houseNum ->
      val fig = chart.housesFigures.getValue(houseNum)
      val left = MARGIN + idx * (cellWidth + gap)
      val rect = RectF(left, topY, left + cellWidth, topY + rowHeight)
      val isTarget = houseNum == targetHouse

      fillPaint.color = if (isTarget) Color.rgb(253, 243, 224) else Color.rgb(250, 248, 245)
      canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
      strokePaint.color = if (isTarget) accentColor else borderColor
      strokePaint.strokeWidth = if (isTarget) 1.6f else 0.9f
      canvas.drawRoundRect(rect, 7f, 7f, strokePaint)

      labelPaint.color = if (isTarget) accentColor else primaryColor
      canvas.drawText("M$houseNum", rect.centerX(), topY + 13f, labelPaint)

      val glyphTop = topY + 19f
      val glyphHeight = rowHeight - 44f
      val rowStep = glyphHeight / 4f
      val dotRadius = if (count >= 8) 2.6f else 3.1f
      val dx = minOf(cellWidth * 0.14f, 9f)
      fig.rows.forEachIndexed { rIdx, dots ->
        val cy = glyphTop + rIdx * rowStep + rowStep / 2f
        if (dots == 1) {
          canvas.drawCircle(rect.centerX(), cy, dotRadius, dotPaint)
        } else {
          canvas.drawCircle(rect.centerX() - dx, cy, dotRadius, dotPaint)
          canvas.drawCircle(rect.centerX() + dx, cy, dotRadius, dotPaint)
        }
      }

      val shortName = if (count >= 8 && fig.traditionalName.length > 10) {
        fig.traditionalName.take(9) + "…"
      } else {
        fig.traditionalName
      }
      canvas.drawText(shortName, rect.centerX(), topY + rowHeight - 14f, namePaint)
      canvas.drawText(fig.binaryCode, rect.centerX(), topY + rowHeight - 4.5f, codePaint)
    }
    return topY + rowHeight
  }

  private fun wrapLines(text: String, maxWidth: Float, paint: Paint): List<String> {
    val result = mutableListOf<String>()
    for (para in text.split("\n")) {
      val words = para.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
      if (words.isEmpty()) continue
      var current = StringBuilder()
      for (word in words) {
        val candidate = if (current.isEmpty()) word else "$current $word"
        if (paint.measureText(candidate) <= maxWidth) {
          current = StringBuilder(candidate)
        } else {
          if (current.isNotEmpty()) result.add(current.toString())
          current = StringBuilder(word)
        }
      }
      if (current.isNotEmpty()) result.add(current.toString())
    }
    return result
  }

  private fun drawWrappedText(
    canvas: Canvas,
    text: String,
    x: Float,
    startY: Float,
    maxWidth: Float,
    paint: Paint,
    lineHeight: Float,
    maxLines: Int = 20,
  ): Float {
    var y = startY
    var drawn = 0
    for (line in wrapLines(text, maxWidth, paint)) {
      if (drawn >= maxLines) return y
      canvas.drawText(line, x, y, paint)
      y += lineHeight
      drawn++
    }
    return y
  }
}
