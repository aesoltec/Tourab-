package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancySynastryEngine
import com.example.domain.SynastryFocus
import com.example.domain.ThemeCandidate
import com.example.ui.components.SynastryElementBalanceCard
import com.example.ui.components.SynastryHouseComparisonRow
import com.example.ui.components.SynastryOverviewHeroCard
import com.example.ui.components.SynastryPillarsAndInsightsCard
import com.example.ui.components.SynastryThemeSlotCard
import com.example.ui.components.TakhtBoard8422

@Composable
fun SynastryScreen(
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  activeChart: GeomancyChart?,
  activeThemeName: String,
  localThemes: List<SavedThemeEntity>,
  cloudReadings: List<SavedReadingDoc>,
) {
  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }
  val housesByNumber = remember(houses) { houses.associateBy { it.number } }

  val candidates = remember(activeChart, activeThemeName, localThemes, cloudReadings) {
    buildList {
      if (activeChart != null) {
        add(
          ThemeCandidate(
            id = "active_studio",
            label = activeThemeName.ifBlank { "Thème actif du Studio" },
            subtitle = "Juge : ${activeChart.judge.traditionalName}",
            sourceTag = "Studio actif",
            motherBinaryCodes = activeChart.mothers.map { it.binaryCode },
          )
        )
      }
      localThemes.forEach { entity ->
        val mothers = entity.mothersBinaryList()
        if (mothers.size == 4) {
          add(
            ThemeCandidate(
              id = "local_${entity.id}",
              label = entity.title,
              subtitle = "Juge : ${entity.judgeName}",
              sourceTag = "Local Room",
              motherBinaryCodes = mothers,
            )
          )
        }
      }
      cloudReadings.forEach { doc ->
        val mothers = doc.mothersBinary.filter { it.length == 4 }
        if (mothers.size == 4) {
          add(
            ThemeCandidate(
              id = "cloud_${doc.id}",
              label = doc.title.ifBlank { doc.question },
              subtitle = "Juge : ${doc.judgeName}",
              sourceTag = "Cloud",
              motherBinaryCodes = mothers,
            )
          )
        }
      }
    }
  }

  var titleA by rememberSaveable {
    mutableStateOf(candidates.getOrNull(0)?.label ?: "Thème A (Youssouf • Adama)")
  }
  var mothersA by rememberSaveable {
    mutableStateOf(candidates.getOrNull(0)?.motherBinaryCodes ?: listOf("1121", "1222", "2111", "2212"))
  }
  var titleB by rememberSaveable {
    mutableStateOf(candidates.getOrNull(1)?.label ?: "Thème B (Adama • Nounkoro)")
  }
  var mothersB by rememberSaveable {
    mutableStateOf(candidates.getOrNull(1)?.motherBinaryCodes ?: listOf("1222", "2211", "2112", "1111"))
  }
  var selectedFocus by rememberSaveable { mutableStateOf(SynastryFocus.UNION_COUPLE) }
  var subSection by rememberSaveable { mutableIntStateOf(0) } // 0 = Synthèse, 1 = Tableau Union, 2 = 16 Maisons
  var showOnlyMatches by rememberSaveable { mutableStateOf(false) }

  if (byBinary.size < 16) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Chargement des 16 figures…")
    }
    return
  }

  val report = remember(titleA, mothersA, titleB, mothersB, selectedFocus, byBinary, housesByNumber) {
    val figListA = mothersA.mapNotNull { byBinary[it] }
    val figListB = mothersB.mapNotNull { byBinary[it] }
    if (figListA.size == 4 && figListB.size == 4) {
      GeomancySynastryEngine.compareThemes(
        titleA = titleA,
        mothersA = figListA,
        titleB = titleB,
        mothersB = figListB,
        figuresByBinary = byBinary,
        housesByNumber = housesByNumber,
        focus = selectedFocus,
      )
    } else null
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp)
      .testTag("synastry_screen_list"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
              text = "Comparaison & Synastrie Géomantique",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = "Comparez deux thèmes de 16 maisons (enregistrés ou personnalisés) : miroirs M1 ↔ M7, amitiés élémentaires et calcul du Thème d'Union (U1–U16).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      SynastryThemeSlotCard(
        slotLabel = "Thème A (Consultant / Premier pôle)",
        selectedTitle = titleA,
        motherCodes = mothersA,
        figures = figures,
        figuresByBinary = byBinary,
        candidates = candidates,
        tagPrefix = "synastry_slot_a",
        onSelectCandidate = { c ->
          titleA = c.label
          mothersA = c.motherBinaryCodes
        },
        onUpdateMothers = { updated ->
          mothersA = updated
          titleA = "Thème A personnalisé"
        },
        onRandomize = {
          mothersA = GeomancyEngine.generateRandomMothers(figures).map { it.binaryCode }
          titleA = "Tirage aléatoire A"
        },
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        IconButton(
          onClick = {
            val tmpTitle = titleA
            val tmpMothers = mothersA
            titleA = titleB
            mothersA = mothersB
            titleB = tmpTitle
            mothersB = tmpMothers
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("synastry_swap_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.SwapHoriz,
            contentDescription = "Inverser Thème A et Thème B",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    item {
      SynastryThemeSlotCard(
        slotLabel = "Thème B (Partenaire / Second pôle)",
        selectedTitle = titleB,
        motherCodes = mothersB,
        figures = figures,
        figuresByBinary = byBinary,
        candidates = candidates,
        tagPrefix = "synastry_slot_b",
        onSelectCandidate = { c ->
          titleB = c.label
          mothersB = c.motherBinaryCodes
        },
        onUpdateMothers = { updated ->
          mothersB = updated
          titleB = "Thème B personnalisé"
        },
        onRandomize = {
          mothersB = GeomancyEngine.generateRandomMothers(figures).map { it.binaryCode }
          titleB = "Tirage aléatoire B"
        },
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Axe de compatibilité analysé :",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(SynastryFocus.entries, key = { it.name }) { focus ->
            FilterChip(
              selected = selectedFocus == focus,
              onClick = { selectedFocus = focus },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("synastry_focus_${focus.name.lowercase()}"),
              label = { Text(focus.label) },
            )
          }
        }
      }
    }

    if (report != null) {
      item {
        SynastryOverviewHeroCard(report = report)
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(
            0 to "Synthèse & Piliers",
            1 to "Thème d'Union (U1–U16)",
            2 to "16 Maisons comparées",
          ).forEach { (idx, label) ->
            item(key = "syn_view_$idx") {
              FilterChip(
                selected = subSection == idx,
                onClick = { subSection = idx },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("synastry_view_tab_$idx"),
                label = { Text(label) },
              )
            }
          }
        }
      }

      when (subSection) {
        0 -> {
          item { SynastryPillarsAndInsightsCard(report = report) }
          item { SynastryElementBalanceCard(report = report) }
        }
        1 -> {
          item {
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f), RoundedCornerShape(18.dp)),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Thème de l'Union (A ⊕ B = U1..U16)",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "Chaque Mère U1–U4 résulte de l'addition géomantique des Mères homologues de A et B. Les 12 maisons suivantes révèlent la dynamique propre de votre alliance.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TakhtBoard8422(
                  figuresByPosition = report.unionChart.housesFigures,
                  rightToLeft = true,
                  targetPosition = selectedFocus.primaryHouse,
                  positionPrefix = "U",
                  tagPrefix = "synastry_union_pos",
                  tierLabels = listOf(
                    "8 • Mères d'Union (U1–U4) & Filles (U5–U8)",
                    "4 • Nièces d'Union (U9–U12)",
                    "2 • Témoins d'Union (U13–U14)",
                    "2 • Juge U15 & Sentence U16",
                  ),
                  animateReveal = true,
                  revealTrigger = report.unionChart.mothers.joinToString(",") { it.binaryCode },
                  onSelectPosition = { _, _ -> },
                )
              }
            }
          }
        }
        else -> {
          item {
            FilterChip(
              selected = showOnlyMatches,
              onClick = { showOnlyMatches = !showOnlyMatches },
              modifier = Modifier.minimumInteractiveComponentSize(),
              label = { Text("Afficher uniquement les maisons identiques (${report.exactHouseMatches.size})") },
            )
          }
          val rows = if (showOnlyMatches) {
            report.houseComparisons.filter { it.isExactMatch }
          } else {
            report.houseComparisons
          }
          items(rows, key = { "syn_house_${it.houseNumber}" }) { entry ->
            SynastryHouseComparisonRow(entry = entry)
          }
        }
      }
    }
  }
}
