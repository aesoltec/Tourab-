package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedThemeEntity
import com.example.data.remote.SavedReadingDoc
import com.example.domain.GeomancyFigure
import com.example.domain.ReadingStatisticsEngine
import com.example.domain.StatsHouseScope
import com.example.domain.StatsSourceFilter
import com.example.ui.components.ElementAndSpiritBreakdownCard
import com.example.ui.components.FigureFrequencyRowCard
import com.example.ui.components.FigureFrequencyTrendChartCard
import com.example.ui.components.HarmonyTrendCard
import com.example.ui.components.StatsKpiOverviewCard

@Composable
fun StatisticsScreen(
  localThemes: List<SavedThemeEntity>,
  cloudReadings: List<SavedReadingDoc>,
  figuresByBinary: Map<String, GeomancyFigure>,
  onOpenCastingStudio: () -> Unit,
) {
  var sourceFilter by rememberSaveable { mutableStateOf(StatsSourceFilter.ALL) }
  var houseScope by rememberSaveable { mutableStateOf(StatsHouseScope.ALL_16) }

  val allSnapshots = remember(localThemes, cloudReadings) {
    ReadingStatisticsEngine.snapshotsFrom(localThemes, cloudReadings)
  }
  val summary = remember(allSnapshots, sourceFilter, houseScope, figuresByBinary) {
    ReadingStatisticsEngine.compute(
      snapshots = allSnapshots,
      sourceFilter = sourceFilter,
      houseScope = houseScope,
      figuresByBinary = figuresByBinary,
    )
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .testTag("statistics_screen_list"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Analytics,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Statistiques & Fréquences des Tirages",
            style = MaterialTheme.typography.titleLarge,
          )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(StatsSourceFilter.entries) { filter ->
            val countLabel = when (filter) {
              StatsSourceFilter.ALL -> "${summary.localCount + summary.cloudCount}"
              StatsSourceFilter.LOCAL -> "${summary.localCount}"
              StatsSourceFilter.CLOUD -> "${summary.cloudCount}"
            }
            FilterChip(
              selected = sourceFilter == filter,
              onClick = { sourceFilter = filter },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("stats_source_${filter.name.lowercase()}"),
              label = { Text("${filter.label} ($countLabel)") },
            )
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(StatsHouseScope.entries) { scope ->
            FilterChip(
              selected = houseScope == scope,
              onClick = { houseScope = scope },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("stats_scope_${scope.name.lowercase()}"),
              label = { Text(scope.label) },
            )
          }
        }
      }
    }

    if (summary.totalReadings == 0) {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .testTag("stats_empty_state"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = "Aucun tirage enregistré dans cette source",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Enregistrez vos thèmes en local ou sur Firestore depuis l'Atelier du Sable pour analyser la fréquence des 16 figures, vos Juges M15 et votre équilibre élémentaire.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = onOpenCastingStudio,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Faire un Tirage")
            }
          }
        }
      }
    } else {
      item {
        StatsKpiOverviewCard(summary = summary, scope = houseScope)
      }

      item {
        FigureFrequencyTrendChartCard(
          snapshots = allSnapshots,
          summary = summary,
          sourceFilter = sourceFilter,
          houseScope = houseScope,
        )
      }

      if (summary.chronologicalScores.size >= 2) {
        item {
          HarmonyTrendCard(scores = summary.chronologicalScores)
        }
      }

      item {
        ElementAndSpiritBreakdownCard(summary = summary)
      }

      item {
        Text(
          text = "Fréquence des 16 Figures (${houseScope.subtitle})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      val maxCount = (summary.figureFrequencies.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
      items(summary.figureFrequencies, key = { "stat_fig_${it.binaryCode}" }) { stat ->
        FigureFrequencyRowCard(stat = stat, maxCount = maxCount)
      }
    }
  }
}
