package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.TaskinType
import com.example.ui.components.ElementPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.NaturePill

@Composable
fun EncyclopediaScreen(
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  rawJsonSchema: String,
) {
  var activeSubTab by rememberSaveable { mutableIntStateOf(0) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedElement by rememberSaveable { mutableStateOf<GeomancyElement?>(null) }
  var selectedFigure by remember { mutableStateOf<GeomancyFigure?>(null) }

  val filteredFigures = remember(figures, searchQuery, selectedElement) {
    figures.filter { fig ->
      val matchesElement = selectedElement == null || fig.element == selectedElement
      val q = searchQuery.trim()
      val matchesQuery = q.isEmpty() ||
        fig.traditionalName.contains(q, ignoreCase = true) ||
        fig.bamanankanAliases.contains(q, ignoreCase = true) ||
        fig.classicalName.contains(q, ignoreCase = true) ||
        fig.binaryCode.contains(q, ignoreCase = true) ||
        fig.keywords.any { it.contains(q, ignoreCase = true) }
      matchesElement && matchesQuery
    }
  }

  var selectedTaskin by rememberSaveable { mutableStateOf(TaskinType.WEST_AFRICAN_BAMANANKAN) }
  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  Column(modifier = Modifier.fillMaxSize()) {
    TabRow(selectedTabIndex = activeSubTab) {
      Tab(
        selected = activeSubTab == 0,
        onClick = { activeSubTab = 0 },
        text = { Text("Figures") },
      )
      Tab(
        selected = activeSubTab == 1,
        onClick = { activeSubTab = 1 },
        text = { Text("Maisons") },
      )
      Tab(
        selected = activeSubTab == 2,
        onClick = { activeSubTab = 2 },
        text = { Text("Tasakîn") },
      )
      Tab(
        selected = activeSubTab == 3,
        onClick = { activeSubTab = 3 },
        text = { Text("JSON/SQL") },
      )
    }

    when (activeSubTab) {
      0 -> LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Rechercher Youssouf, Adama, 1222...") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("encyclopedia_search_input"),
          )
        }
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = selectedElement == null,
                onClick = { selectedElement = null },
                label = { Text("Toutes (16)") },
              )
            }
            items(GeomancyElement.entries) { elem ->
              FilterChip(
                selected = selectedElement == elem,
                onClick = { selectedElement = if (selectedElement == elem) null else elem },
                label = { Text(elem.label) },
              )
            }
          }
        }

        items(filteredFigures, key = { it.id }) { fig ->
          FigureEncyclopediaCard(
            figure = fig,
            onClick = { selectedFigure = fig },
          )
        }
      }

      1 -> LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(houses, key = { it.number }) { house ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = house.traditionalName,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                ElementPill(element = house.element)
              }
              Text(text = house.domain, style = MaterialTheme.typography.labelLarge)
              Text(
                text = house.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      2 -> LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "NOMBRE TOTAL : ${TaskinType.TOTAL_TRADITIONAL_TASKINS} TASAKÎN TRACÉS & DOCUMENTÉS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = TaskinType.TASKIN_OVERVIEW_SUMMARY,
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TaskinType.entries, key = { it.name }) { taskin ->
              val shortLabel = "${taskin.number}. ${taskin.title.substringAfter(". ").substringBefore(" (")}"
              FilterChip(
                selected = selectedTaskin == taskin,
                onClick = { selectedTaskin = taskin },
                label = { Text(shortLabel) },
                modifier = Modifier.testTag("ency_taskin_${taskin.number}"),
              )
            }
          }
        }
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = selectedTaskin.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = selectedTaskin.traditionOrigin,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
              )
              Text(text = selectedTaskin.summary, style = MaterialTheme.typography.bodyMedium)
              HorizontalDivider()
              TaskinDocBlock("Contexte historique & lignée", selectedTaskin.context)
              TaskinDocBlock("Méthode de structuration", selectedTaskin.method)
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "Procédures pas à pas",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                selectedTaskin.procedures.forEach { step ->
                  Text(text = step, style = MaterialTheme.typography.bodySmall)
                }
              }
              TaskinDocBlock("But & Cas d'application", selectedTaskin.purpose)
            }
          }
        }
        item {
          Text(
            text = "Tracé officiel des 16 Maisons / Degrés (Pos. 1 à 16)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
        itemsIndexed(selectedTaskin.orderedBinaryCodes) { idx, code ->
          val fig = byBinary[code]
          if (fig != null) {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { selectedFigure = fig }
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer,
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text(
                    text = "M${idx + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
                GeomancyFigureGlyph(rows = fig.rows, width = 26.dp, height = 38.dp)
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = fig.traditionalName, style = MaterialTheme.typography.titleMedium)
                  Text(
                    text = "${fig.bamanankanAliases} • ${fig.binaryCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                ElementPill(fig.element)
              }
            }
          }
        }
      }

      else -> Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.Code, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
          Text(
            text = "Structure JSON & Tables SQL Room (16 Figures × 12 Maisons)",
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Text(
          text = "Tables SQLite locales : geomancy_figures, geomancy_houses, figure_house_roles (192 rôles croisés) alimentées depuis assets/geomancy_16_figures.json.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = rawJsonSchema.take(4000) + if (rawJsonSchema.length > 4000) "\n\n... (suite dans assets/geomancy_16_figures.json)" else "",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }
  }

  val detailFigure = selectedFigure
  if (detailFigure != null) {
    FigureDetailDialog(
      figure = detailFigure,
      houses = houses,
      onDismiss = { selectedFigure = null },
    )
  }
}

@Composable
private fun TaskinDocBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(text = body, style = MaterialTheme.typography.bodySmall)
  }
}

@Composable
private fun FigureEncyclopediaCard(
  figure: GeomancyFigure,
  onClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
      .testTag("figure_card_${figure.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(width = 56.dp, height = 74.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
      ) {
        GeomancyFigureGlyph(rows = figure.rows, width = 34.dp, height = 52.dp)
      }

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
            text = "${figure.restingHouse}. ${figure.traditionalName}",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = figure.binaryCode,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        Text(
          text = figure.bamanankanAliases,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "${figure.classicalName} • Maison de repos M${figure.restingHouse} • ${figure.polarity}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ElementPill(figure.element)
          NaturePill(figure.nature)
        }
      }
    }
  }
}

@Composable
private fun FigureDetailDialog(
  figure: GeomancyFigure,
  houses: List<GeomancyHouse>,
  onDismiss: () -> Unit,
) {
  var selectedHouse by remember { mutableIntStateOf(1) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(
          text = figure.traditionalName,
          style = MaterialTheme.typography.headlineSmall,
        )
        Text(
          text = "${figure.bamanankanAliases} • ${figure.classicalName}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(rows = figure.rows, width = 44.dp, height = 64.dp, showElementGuides = true)
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Code binaire : ${figure.binaryCode} • Planète : ${figure.planet}", style = MaterialTheme.typography.labelSmall)
            Text("Maison natale : M${figure.restingHouse} • ${figure.polarity}", style = MaterialTheme.typography.bodySmall)
            Text("Direction : ${figure.direction} • Couleur : ${figure.symbolColor}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              ElementPill(figure.element)
              NaturePill(figure.nature)
            }
          }
        }

        val manuscriptInfo = remember(figure.binaryCode) {
          com.example.domain.TaskinAnalyzer.manuscriptCorrespondence(figure.binaryCode)
        }
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "Correspondances Classiques (Al-Fulak al-Mashhun)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Nom arabe : ${manuscriptInfo.arabicName}\n" +
                "Lettres & Mansion lunaire : ${manuscriptInfo.abjadLettersAndManzil}\n" +
                "Anatomie (Al-A'da) : ${manuscriptInfo.bodyAnatomy}\n" +
                "Points : ${manuscriptInfo.dotCount} • Bazdah : M${manuscriptInfo.bazdahRank} • Abdah : M${manuscriptInfo.abdahRank} • Ayqa'gh : M${manuscriptInfo.ayqaghRank}",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        val taskinPositions = TaskinType.entries.joinToString(" • ") { t ->
          val shortName = t.title.substringAfter(". ").substringBefore(" (")
          "$shortName: M${t.restingHouseOf(figure.binaryCode)}"
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Positions dans les ${TaskinType.TOTAL_TRADITIONAL_TASKINS} Tasakîn",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(text = taskinPositions, style = MaterialTheme.typography.bodySmall)
          }
        }

        Text(
          text = figure.keywords.joinToString(" • "),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )

        Text(
          text = "Signification profonde en Afrique de l'Ouest",
          style = MaterialTheme.typography.titleMedium,
        )
        Text(text = figure.deepMeaning, style = MaterialTheme.typography.bodyMedium)

        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "Saraka : ${figure.traditionalSacrifice}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(10.dp),
          )
        }

        HorizontalDivider()

        Text(
          text = "Rôle dans les 12 Maisons (M1 à M12)",
          style = MaterialTheme.typography.titleMedium,
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items((1..12).toList()) { h ->
            FilterChip(
              selected = selectedHouse == h,
              onClick = { selectedHouse = h },
              label = { Text("M$h") },
            )
          }
        }

        val houseMeta = houses.firstOrNull { it.number == selectedHouse }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = houseMeta?.traditionalName ?: "Maison $selectedHouse",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = figure.houseRoles[selectedHouse] ?: "Rôle non renseigné.",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Normal,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) { Text("Fermer") }
    },
  )
}
