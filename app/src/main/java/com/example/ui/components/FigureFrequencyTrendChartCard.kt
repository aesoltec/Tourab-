package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.GeomanticFigure
import com.example.domain.ReadingStatisticsEngine
import com.example.domain.ReadingStatisticsSummary
import com.example.domain.RecordedThemeSnapshot
import com.example.domain.StatsHouseScope
import com.example.domain.StatsSourceFilter
import com.example.domain.TimeSeriesGranularity
import kotlin.math.roundToInt

@Composable
fun FigureFrequencyTrendChartCard(
  snapshots: List<RecordedThemeSnapshot>,
  summary: ReadingStatisticsSummary,
  sourceFilter: StatsSourceFilter,
  houseScope: StatsHouseScope,
) {
  var granularity by rememberSaveable { mutableStateOf(TimeSeriesGranularity.WEEKLY) }
  var selectedFigureBinary by rememberSaveable { mutableStateOf<String?>(null) }

  val buckets = remember(snapshots, granularity, sourceFilter, houseScope, selectedFigureBinary) {
    ReadingStatisticsEngine.computeTimeSeries(
      snapshots = snapshots,
      granularity = granularity,
      sourceFilter = sourceFilter,
      houseScope = houseScope,
      targetFigureBinary = selectedFigureBinary,
    )
  }

  var selectedBucketIndex by remember(buckets) {
    mutableIntStateOf(
      buckets.indexOfLast { it.figureOccurrences > 0 || it.readingsCount > 0 }
        .takeIf { it >= 0 }
        ?: (buckets.lastIndex.coerceAtLeast(0))
    )
  }
  LaunchedEffect(buckets.size) {
    if (selectedBucketIndex !in buckets.indices) {
      selectedBucketIndex = buckets.lastIndex.coerceAtLeast(0)
    }
  }

  val activeFigure = selectedFigureBinary?.let { code ->
    runCatching { GeomanticFigure.fromBinaryCode(code) }.getOrNull()
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
      .testTag("figure_frequency_trend_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ShowChart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Column {
            Text(
              text = "Évolution Temporelle (${granularity.label})",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = if (activeFigure != null) {
                "Fréquence de ${activeFigure.traditionalName} • ${houseScope.label}"
              } else {
                "Volume des tirages & figure dominante • ${houseScope.label}"
              },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = granularity == TimeSeriesGranularity.WEEKLY,
          onClick = { granularity = TimeSeriesGranularity.WEEKLY },
          label = { Text("Par semaine") },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("stats_granularity_weekly"),
        )
        FilterChip(
          selected = granularity == TimeSeriesGranularity.MONTHLY,
          onClick = { granularity = TimeSeriesGranularity.MONTHLY },
          label = { Text("Par mois") },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("stats_granularity_monthly"),
        )
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
          FilterChip(
            selected = selectedFigureBinary == null,
            onClick = { selectedFigureBinary = null },
            label = { Text("Tous tirages (${summary.totalReadings})") },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("stats_trend_figure_all"),
          )
        }
        items(summary.figureFrequencies, key = { "trend_fig_${it.binaryCode}" }) { stat ->
          FilterChip(
            selected = selectedFigureBinary == stat.binaryCode,
            onClick = {
              selectedFigureBinary = if (selectedFigureBinary == stat.binaryCode) null else stat.binaryCode
            },
            leadingIcon = {
              GeomancyFigureGlyph(
                rows = stat.figure.rows,
                width = 10.dp,
                height = 16.dp,
                dotColor = if (selectedFigureBinary == stat.binaryCode) {
                  MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                  MaterialTheme.colorScheme.primary
                },
              )
            },
            label = {
              Text(
                text = if (stat.count > 0) "${stat.figure.traditionalName} (${stat.count}×)" else stat.figure.traditionalName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("stats_trend_figure_${stat.binaryCode}"),
          )
        }
      }

      if (buckets.isNotEmpty()) {
        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryColor = MaterialTheme.colorScheme.secondary
        val guideColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        val labelStyle = MaterialTheme.typography.labelSmall.copy(
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val valueStyle = MaterialTheme.typography.labelSmall.copy(
          color = primaryColor,
          fontWeight = FontWeight.Bold,
        )
        val textMeasurer = rememberTextMeasurer()
        val maxVal = (buckets.maxOfOrNull { it.figureOccurrences } ?: 1).coerceAtLeast(1)

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(204.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(184.dp)
              .pointerInput(buckets) {
                detectTapGestures { offset ->
                  val leftPad = 32.dp.toPx()
                  val rightPad = 12.dp.toPx()
                  val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                  val colW = plotW / buckets.size.coerceAtLeast(1)
                  val tappedIdx = (((offset.x - leftPad) / colW).toInt()).coerceIn(0, buckets.lastIndex)
                  selectedBucketIndex = tappedIdx
                }
              }
              .testTag("stats_time_series_canvas"),
          ) {
            val leftPad = 30.dp.toPx()
            val rightPad = 10.dp.toPx()
            val topPad = 20.dp.toPx()
            val bottomPad = 26.dp.toPx()
            val plotWidth = (size.width - leftPad - rightPad).coerceAtLeast(40f)
            val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(40f)

            // Y-axis grid lines: 0, mid, maxVal
            val yValues = listOf(0, (maxVal + 1) / 2, maxVal).distinct()
            yValues.forEach { v ->
              val ratio = v.toFloat() / maxVal.toFloat()
              val y = topPad + plotHeight * (1f - ratio)
              drawLine(
                color = guideColor,
                start = Offset(leftPad, y),
                end = Offset(leftPad + plotWidth, y),
                strokeWidth = 1.5f,
              )
              val yText = textMeasurer.measure("$v", style = labelStyle)
              drawText(
                textLayoutResult = yText,
                topLeft = Offset(
                  x = (leftPad - yText.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                  y = y - yText.size.height / 2f,
                ),
              )
            }

            val colWidth = plotWidth / buckets.size
            val barWidth = (colWidth * 0.48f).coerceIn(10.dp.toPx(), 30.dp.toPx())
            val linePath = Path()

            buckets.forEachIndexed { idx, bucket ->
              val centerX = leftPad + colWidth * (idx + 0.5f)
              val ratio = bucket.figureOccurrences.toFloat() / maxVal.toFloat()
              val barHeight = (plotHeight * ratio).coerceAtLeast(if (bucket.figureOccurrences > 0) 6.dp.toPx() else 2.dp.toPx())
              val topY = topPad + plotHeight - barHeight
              val isSelected = idx == selectedBucketIndex

              if (isSelected) {
                drawRoundRect(
                  color = secondaryColor.copy(alpha = 0.14f),
                  topLeft = Offset(centerX - colWidth * 0.44f, topPad - 4.dp.toPx()),
                  size = Size(colWidth * 0.88f, plotHeight + 6.dp.toPx()),
                  cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                )
              }

              drawRoundRect(
                brush = Brush.verticalGradient(
                  colors = if (isSelected) {
                    listOf(primaryColor.copy(alpha = 0.85f), primaryColor.copy(alpha = 0.25f))
                  } else {
                    listOf(primaryColor.copy(alpha = 0.52f), primaryColor.copy(alpha = 0.12f))
                  },
                  startY = topY,
                  endY = topPad + plotHeight,
                ),
                topLeft = Offset(centerX - barWidth / 2f, topY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              )

              val pointY = topPad + plotHeight * (1f - ratio)
              if (idx == 0) linePath.moveTo(centerX, pointY) else linePath.lineTo(centerX, pointY)

              // X-axis short label
              val xMeasured = textMeasurer.measure(bucket.shortLabel, style = labelStyle)
              drawText(
                textLayoutResult = xMeasured,
                topLeft = Offset(
                  x = (centerX - xMeasured.size.width / 2f).coerceIn(0f, size.width - xMeasured.size.width),
                  y = topPad + plotHeight + 6.dp.toPx(),
                ),
              )
            }

            drawPath(
              path = linePath,
              color = secondaryColor,
              style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )

            buckets.forEachIndexed { idx, bucket ->
              val centerX = leftPad + colWidth * (idx + 0.5f)
              val ratio = bucket.figureOccurrences.toFloat() / maxVal.toFloat()
              val pointY = topPad + plotHeight * (1f - ratio)
              val isSelected = idx == selectedBucketIndex

              drawCircle(
                color = if (isSelected) primaryColor else secondaryColor,
                radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                center = Offset(centerX, pointY),
              )
              if (bucket.figureOccurrences > 0 || isSelected) {
                val valText = textMeasurer.measure("${bucket.figureOccurrences}", style = valueStyle)
                drawText(
                  textLayoutResult = valText,
                  topLeft = Offset(
                    x = centerX - valText.size.width / 2f,
                    y = (pointY - valText.size.height - 6.dp.toPx()).coerceAtLeast(0f),
                  ),
                )
              }
            }
          }
        }

        val focusedBucket = buckets.getOrNull(selectedBucketIndex) ?: buckets.last()
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_time_series_inspector"),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val iconFig = activeFigure ?: focusedBucket.dominantFigure
            if (iconFig != null) {
              GeomancyFigureGlyph(rows = iconFig.rows, width = 20.dp, height = 30.dp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = focusedBucket.periodLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = if (activeFigure != null) {
                  "${focusedBucket.figureOccurrences} apparition(s) de ${activeFigure.traditionalName} (${focusedBucket.sharePercentage.roundToInt()}%) sur ${focusedBucket.readingsCount} tirage(s)"
                } else if (focusedBucket.dominantFigure != null) {
                  "${focusedBucket.readingsCount} tirage(s) • Dominante : ${focusedBucket.dominantFigure.traditionalName} (${focusedBucket.dominantFigureCount}× • ${focusedBucket.sharePercentage.roundToInt()}%)"
                } else {
                  "Aucun tirage enregistré sur cette période."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          itemsIndexed(buckets) { idx, bucket ->
            FilterChip(
              selected = idx == selectedBucketIndex,
              onClick = { selectedBucketIndex = idx },
              label = { Text("${bucket.shortLabel} (${bucket.figureOccurrences})") },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("stats_period_chip_$idx"),
            )
          }
        }
      }
    }
  }
}
