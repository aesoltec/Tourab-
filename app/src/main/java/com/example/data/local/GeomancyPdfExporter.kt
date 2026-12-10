package com.example.data.local

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeomancyPdfExporter {

  private const val PAGE_WIDTH = 595
  private const val PAGE_HEIGHT = 842
  private const val MARGIN = 34f
  private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

  fun suggestedPdfFileName(titleOrQuestion: String): String {
    val slug = titleOrQuestion
      .lowercase(Locale.FRENCH)
      .replace(Regex("[^a-z0-9]+"), "_")
      .trim('_')
      .take(28)
      .ifBlank { "theme" }
    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
    return "geomancie_${slug}_$stamp.pdf"
  }

  suspend fun exportChartPdfToUri(
    context: Context,
    uri: Uri,
    themeTitle: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long = System.currentTimeMillis(),
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val stream = context.contentResolver.openOutputStream(uri)
        ?: error("Impossible d'ouvrir le fichier de destination.")
      stream.use { out ->
        writeChartPdfToStream(
          outputStream = out,
          themeTitle = themeTitle,
          chart = chart,
          interpretation = interpretation,
          houses = houses,
          timestampMillis = timestampMillis,
        )
      }
    }
  }

  fun writeChartPdfToStream(
    outputStream: OutputStream,
    themeTitle: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long = System.currentTimeMillis(),
  ) {
    val document = PdfDocument()
    try {
      val dateLabel = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH).format(Date(timestampMillis))
      val resolvedTitle = themeTitle.trim().ifBlank {
        interpretation.question.trim().ifBlank { "Thème Géomantique" }
      }

      // Page 1 : En-tête + Grille complète 8 / 4 / 2 / 2 + Synthèse clé
      val page1Info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
      val page1 = document.startPage(page1Info)
      drawPageOneBoard(
        canvas = page1.canvas,
        themeTitle = resolvedTitle,
        dateLabel = dateLabel,
        chart = chart,
        interpretation = interpretation,
        houses = houses,
      )
      document.finishPage(page1)

      // Page 2 : Interprétation complète en français simple
      val page2Info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
      val page2 = document.startPage(page2Info)
      drawPageTwoInterpretation(
        canvas = page2.canvas,
        themeTitle = resolvedTitle,
        dateLabel = dateLabel,
        interpretation = interpretation,
      )
      document.finishPage(page2)

      document.writeTo(outputStream)
      outputStream.flush()
    } finally {
      document.close()
    }
  }

  private fun drawPageOneBoard(
    canvas: Canvas,
    themeTitle: String,
    dateLabel: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
  ) {
    val bgPaint = Paint().apply { color = Color.WHITE }
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

    val primaryColor = Color.rgb(120, 62, 22)
    val accentColor = Color.rgb(184, 128, 36)
    val softSurface = Color.rgb(248, 243, 236)
    val borderColor = Color.rgb(214, 198, 178)
    val inkColor = Color.rgb(34, 28, 24)
    val mutedColor = Color.rgb(102, 92, 84)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 17f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(252, 238, 214)
      textSize = 10.5f
    }
    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      textSize = 12.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkColor
      textSize = 10f
    }
    val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = mutedColor
      textSize = 9f
    }

    // Header Banner
    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
    canvas.drawRoundRect(
      RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 82f),
      12f,
      12f,
      headerPaint,
    )
    var y = MARGIN + 24f
    y = drawWrappedText(canvas, themeTitle, MARGIN + 14f, y, CONTENT_WIDTH - 108f, titlePaint, 20f, maxLines = 2)
    canvas.drawText("Généré le $dateLabel • ${interpretation.taskinUsed.title}", MARGIN + 14f, MARGIN + 68f, headerSubPaint)

    // Score Badge
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
    val badgeRect = RectF(PAGE_WIDTH - MARGIN - 82f, MARGIN + 16f, PAGE_WIDTH - MARGIN - 12f, MARGIN + 56f)
    canvas.drawRoundRect(badgeRect, 10f, 10f, badgePaint)
    val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 16f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("${interpretation.harmonyScore}%", badgeRect.centerX(), badgeRect.centerY() + 6f, scorePaint)

    // Question & Target House summary box
    var curY = MARGIN + 96f
    val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = softSurface }
    val infoRect = RectF(MARGIN, curY, PAGE_WIDTH - MARGIN, curY + 54f)
    canvas.drawRoundRect(infoRect, 10f, 10f, infoPaint)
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

    curY += 68f
    canvas.drawText("Tableau Géomantique Complet (8 / 4 / 2 / 2)", MARGIN, curY, headingPaint)
    curY += 10f

    // Tier 1: 8 cells (M8..M5 | M4..M1)
    val tier1Houses = listOf(8, 7, 6, 5, 4, 3, 2, 1)
    curY = drawTakhtRow(
      canvas = canvas,
      houseNumbers = tier1Houses,
      chart = chart,
      targetHouse = interpretation.questionHouse,
      topY = curY,
      rowHeight = 96f,
      totalWidth = CONTENT_WIDTH,
      cellBorderColor = borderColor,
      highlightColor = accentColor,
      primaryColor = primaryColor,
    ) + 8f

    // Tier 2: 4 cells (M12..M9)
    val tier2Houses = listOf(12, 11, 10, 9)
    curY = drawTakhtRow(
      canvas = canvas,
      houseNumbers = tier2Houses,
      chart = chart,
      targetHouse = interpretation.questionHouse,
      topY = curY,
      rowHeight = 92f,
      totalWidth = CONTENT_WIDTH,
      cellBorderColor = borderColor,
      highlightColor = accentColor,
      primaryColor = primaryColor,
    ) + 8f

    // Tier 3: 2 cells (M14, M13)
    val tier3Houses = listOf(14, 13)
    curY = drawTakhtRow(
      canvas = canvas,
      houseNumbers = tier3Houses,
      chart = chart,
      targetHouse = interpretation.questionHouse,
      topY = curY,
      rowHeight = 92f,
      totalWidth = CONTENT_WIDTH,
      cellBorderColor = borderColor,
      highlightColor = accentColor,
      primaryColor = primaryColor,
    ) + 8f

    // Tier 4: 2 cells (M16, M15)
    val tier4Houses = listOf(16, 15)
    curY = drawTakhtRow(
      canvas = canvas,
      houseNumbers = tier4Houses,
      chart = chart,
      targetHouse = interpretation.questionHouse,
      topY = curY,
      rowHeight = 92f,
      totalWidth = CONTENT_WIDTH,
      cellBorderColor = borderColor,
      highlightColor = accentColor,
      primaryColor = primaryColor,
    ) + 16f

    // Key Figures Summary at bottom of Page 1
    canvas.drawText("Repères Principaux & Synthèse Rapide", MARGIN, curY, headingPaint)
    curY += 15f
    val m1 = chart.housesFigures.getValue(1)
    val mq = chart.housesFigures.getValue(interpretation.questionHouse)
    val summaryLines = listOf(
      "• M1 (Demandeur) : ${m1.traditionalName} (${m1.element.label}, ${m1.polarity})",
      "• M${interpretation.questionHouse} (Question) : ${mq.traditionalName} (${mq.element.label}, ${mq.polarity})",
      "• M13 / M14 (Témoins) : ${chart.rightWitness.traditionalName} & ${chart.leftWitness.traditionalName}",
      "• M15 (Juge) : ${chart.judge.traditionalName}  |  M16 (Sentence) : ${chart.sentence.traditionalName}",
      "• Synthèse : ${interpretation.compactSummary}",
    )
    for (line in summaryLines) {
      if (curY > PAGE_HEIGHT - MARGIN - 16f) break
      curY = drawWrappedText(canvas, line, MARGIN, curY, CONTENT_WIDTH, bodyPaint, 13.5f, maxLines = 4) + 3f
    }

    canvas.drawText("Page 1 / 2", PAGE_WIDTH - MARGIN - 44f, PAGE_HEIGHT - 16f, mutedPaint)
  }

  private fun drawTakhtRow(
    canvas: Canvas,
    houseNumbers: List<Int>,
    chart: GeomancyChart,
    targetHouse: Int,
    topY: Float,
    rowHeight: Float,
    totalWidth: Float,
    cellBorderColor: Int,
    highlightColor: Int,
    primaryColor: Int,
  ): Float {
    val gap = 5f
    val count = houseNumbers.size
    val cellWidth = (totalWidth - gap * (count - 1)) / count

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textSize = if (count >= 8) 8.5f else 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(34, 28, 24)
      textSize = if (count >= 8) 7.6f else 9f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(102, 92, 84)
      textSize = if (count >= 8) 7f else 8f
      textAlign = Paint.Align.CENTER
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }

    houseNumbers.forEachIndexed { idx, houseNum ->
      val fig: GeomancyFigure = chart.housesFigures.getValue(houseNum)
      val left = MARGIN + idx * (cellWidth + gap)
      val rect = RectF(left, topY, left + cellWidth, topY + rowHeight)
      val isTarget = houseNum == targetHouse

      fillPaint.color = if (isTarget) Color.rgb(253, 243, 224) else Color.rgb(250, 248, 245)
      canvas.drawRoundRect(rect, 7f, 7f, fillPaint)

      strokePaint.color = if (isTarget) highlightColor else cellBorderColor
      strokePaint.strokeWidth = if (isTarget) 1.6f else 0.9f
      canvas.drawRoundRect(rect, 7f, 7f, strokePaint)

      labelPaint.color = if (isTarget) highlightColor else primaryColor
      canvas.drawText("M$houseNum", rect.centerX(), topY + 13f, labelPaint)

      // Draw 4 geomantic dot rows
      val glyphTop = topY + 20f
      val glyphHeight = rowHeight - 46f
      val rowStep = glyphHeight / 4f
      val dotRadius = if (count >= 8) 2.7f else 3.2f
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
      canvas.drawText(shortName, rect.centerX(), topY + rowHeight - 15f, namePaint)
      canvas.drawText(fig.binaryCode, rect.centerX(), topY + rowHeight - 5f, codePaint)
    }
    return topY + rowHeight
  }

  private fun drawPageTwoInterpretation(
    canvas: Canvas,
    themeTitle: String,
    dateLabel: String,
    interpretation: GeomancyInterpretation,
  ) {
    val bgPaint = Paint().apply { color = Color.WHITE }
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

    val primaryColor = Color.rgb(120, 62, 22)
    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = primaryColor
      textSize = 11.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(34, 28, 24)
      textSize = 9.5f
    }
    val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(102, 92, 84)
      textSize = 9f
    }

    canvas.drawText("Interprétation Détaillée — $themeTitle", MARGIN, MARGIN + 14f, headingPaint)
    canvas.drawText("Consultation du $dateLabel • ${interpretation.taskinUsed.title}", MARGIN, MARGIN + 28f, mutedPaint)

    val dividerPaint = Paint().apply {
      color = Color.rgb(214, 198, 178)
      strokeWidth = 1f
    }
    canvas.drawLine(MARGIN, MARGIN + 35f, PAGE_WIDTH - MARGIN, MARGIN + 35f, dividerPaint)

    val sections = listOf(
      "1. Demandeur (Maison 1)" to interpretation.consultantAnalysis,
      "2. Sujet consulté (Maison ${interpretation.questionHouse})" to interpretation.questionHouseAnalysis,
      "3. Lien Demandeur ↔ Question" to "${interpretation.unionM1MqNote} ${interpretation.aspectAndAffinityNote}",
      "4. Tête & Pieds du Juge (M15)" to interpretation.headFootDiagnosis,
      "5. Voie du Point & Équilibre (Mizan)" to
        "${interpretation.wayOfPoint.tracedPath.joinToString(" → ")} — ${interpretation.wayOfPoint.explanation} " +
        "Mizan : ${interpretation.mizanReport.rhythmSummary}",
      "6. Sincérité & 4 Regards sur M${interpretation.questionHouse}" to
        "${interpretation.sidqReport.summary} " +
        "Nazar : ${interpretation.nazarNutqReport.nazar.traditionalName}, " +
        "Nutq : ${interpretation.nazarNutqReport.nutq.traditionalName}, " +
        "Ittisal : ${interpretation.nazarNutqReport.ittisal.traditionalName}, " +
        "Infisal : ${interpretation.nazarNutqReport.infisal.traditionalName}.",
      "7. Synthèses Shakla & Portrait (Sifat)" to buildString {
        val syn = interpretation.shaklaSynthesis
        val portrait = syn.dominantOpenElementPortrait
        val profile = com.example.domain.ShaklaPortraitsCatalog.forBinary(portrait.binaryCode)
        append("Quarts élémentaires (mxAB1..4) : Feu ${syn.feuBranch.mxAB.traditionalName}, ")
        append("Air ${syn.airBranch.mxAB.traditionalName}, Eau ${syn.eauBranch.mxAB.traditionalName}, ")
        append("Terre ${syn.terreBranch.mxAB.traditionalName} (Cascade M1–16 = ${syn.cascadeFinal16.traditionalName}). ")
        append("Awtad : ${syn.awtad.traditionalName} • Aqibat al-Raml : ${syn.aqibatAlRaml.traditionalName} • ")
        append("Portrait dominant : ${portrait.traditionalName} (${portrait.binaryCode}) — ${profile.personAppearance}")
      },
      "8. Estimation du temps & Face Cachée" to "${interpretation.muddaEstimation} ${interpretation.batinSummary}",
      "9. Témoins, Juge & Répétitions" to
        "${interpretation.witnessesAndJudgeSynthesis} " +
        interpretation.passationsInsights.take(2).joinToString(" "),
      "10. Conseil pratique & Aumône (Saraka)" to
        "${interpretation.traditionalAdvice}\n${interpretation.recommendedSacrifice}",
    )

    var curY = MARGIN + 52f
    for ((title, content) in sections) {
      if (curY > PAGE_HEIGHT - MARGIN - 28f) break
      canvas.drawText(title, MARGIN, curY, headingPaint)
      curY += 13f
      curY = drawWrappedText(canvas, content, MARGIN, curY, CONTENT_WIDTH, bodyPaint, 12.2f, maxLines = 7) + 9f
    }

    canvas.drawText("Page 2 / 2", PAGE_WIDTH - MARGIN - 44f, PAGE_HEIGHT - 16f, mutedPaint)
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
    var linesDrawn = 0
    val paragraphs = text.split("\n")
    for (para in paragraphs) {
      val words = para.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
      if (words.isEmpty()) {
        y += lineHeight * 0.6f
        continue
      }
      var currentLine = StringBuilder()
      for (word in words) {
        val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
        if (paint.measureText(candidate) <= maxWidth) {
          currentLine = StringBuilder(candidate)
        } else {
          if (linesDrawn >= maxLines) return y
          canvas.drawText(currentLine.toString(), x, y, paint)
          y += lineHeight
          linesDrawn++
          currentLine = StringBuilder(word)
        }
      }
      if (currentLine.isNotEmpty() && linesDrawn < maxLines) {
        canvas.drawText(currentLine.toString(), x, y, paint)
        y += lineHeight
        linesDrawn++
      }
    }
    return y
  }
}
