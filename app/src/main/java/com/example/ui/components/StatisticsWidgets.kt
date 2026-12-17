package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.FigureFrequencyStat
import com.example.domain.ReadingStatisticsSummary
import com.example.domain.StatsHouseScope
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import kotlin.math.roundToInt

@Composable
fun StatsKpiOverviewCard(
  summary: ReadingStatisticsSummary,
  scope: StatsHouseScope,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        KpiMiniBox(
          title = "Tirages analysés",
          value = "${summary.totalReadings}",
          subtitle = "${summary.totalFigureOccurrences} apparitions",
          modifier = Modifier.weight(1f),
        )
        KpiMiniBox(
          title = "Harmonie moyenne",
          value = "${summary.averageHarmony}%",
          subtitle = "Min ${summary.lowestHarmony}% • Max ${summary.highestHarmony}%",
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val topFig = summary.mostFrequentFigure
        DominantFigureBadgeCard(
          label = "Dominante (${scope.label})",
          stat = topFig,
          detail = topFig?.let { "${it.count} fois (${it.percentage.roundToInt()}%)" } ?: "—",
          modifier = Modifier.weight(1f),
        )
        val topJudge = summary.mostFrequentJudge
        DominantFigureBadgeCard(
          label = "Juge M15 favori",
          stat = topJudge,
          detail = topJudge?.let { "${it.judgeCount} fois Juge" } ?: "—",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun KpiMiniBox(
  title: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
    }
  }
}

@Composable
private fun DominantFigureBadgeCard(
  label: String,
  stat: FigureFrequencyStat?,
  detail: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier.border(
      1.dp,
      MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
      RoundedCornerShape(14.dp),
    ),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (stat != null) {
        GeomancyFigureGlyph(rows = stat.figure.rows, width = 22.dp, height = 34.dp)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stat?.figure?.traditionalName ?: "—",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = detail,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun HarmonyTrendCard(scores: List<Pair<String, Int>>) {
  val lineColor = MaterialTheme.colorScheme.primary
  val guideColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Évolution de l'Harmonie (${scores.size} derniers)",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Dernier : ${scores.last().second}%",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
          .padding(12.dp),
      ) {
        val midY = size.height / 2f
        drawLine(guideColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 2f)

        val stepX = if (scores.size > 1) size.width / (scores.size - 1) else size.width
        val path = Path()
        scores.forEachIndexed { idx, (_, score) ->
          val x = idx * stepX
          val y = size.height - ((score.coerceIn(0, 100) / 100f) * size.height)
          if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
          drawCircle(color = lineColor, radius = 6f, center = Offset(x, y))
        }
        drawPath(
          path = path,
          color = lineColor,
          style = Stroke(width = 4f, cap = StrokeCap.Round),
        )
      }
    }
  }
}

@Composable
fun ElementAndSpiritBreakdownCard(summary: ReadingStatisticsSummary) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Équilibre Élémentaire & Spirituel",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      summary.elementDistribution.forEach { stat ->
        val tint = elementColor(stat.category)
        val fraction by animateFloatAsState(
          targetValue = (stat.percentage / 100f).coerceIn(0f, 1f),
          animationSpec = tween(420, easing = FastOutSlowInEasing),
          label = "elem_bar_${stat.category.name}",
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ElementPill(stat.category)
            Text(
              text = "${stat.count} (${stat.percentage.roundToInt()}%)",
              style = MaterialTheme.typography.labelLarge,
              color = tint,
            )
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(fraction)
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(tint),
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        summary.spiritRealmDistribution.forEach { realmStat ->
          val tint = if (realmStat.category.name == "HUMAINE") FavorableColor else MixteColor
          Surface(
            color = tint.copy(alpha = 0.14f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = realmStat.category.label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
              )
              Text(
                text = "${realmStat.count} (${realmStat.percentage.roundToInt()}%)",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun FigureFrequencyRowCard(
  stat: FigureFrequencyStat,
  maxCount: Int,
) {
  val barFraction by animateFloatAsState(
    targetValue = (stat.count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f),
    animationSpec = tween(420, easing = FastOutSlowInEasing),
    label = "fig_bar_${stat.binaryCode}",
  )
  val barColor = if (stat.count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        if (stat.count > 0) MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        RoundedCornerShape(14.dp),
      )
      .testTag("stats_figure_row_${stat.binaryCode}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GeomancyFigureGlyph(
        rows = stat.figure.rows,
        width = 24.dp,
        height = 36.dp,
        dotColor = if (stat.count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${stat.figure.traditionalName} (${stat.binaryCode})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = "${stat.count}× • ${stat.percentage.roundToInt()}%",
            style = MaterialTheme.typography.labelLarge,
            color = if (stat.count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(barFraction)
              .height(7.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(barColor),
          )
        }
        Text(
          text = "${stat.figure.element.label} • Juge M15 : ${stat.judgeCount}× • Mères : ${stat.motherCount}×",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
