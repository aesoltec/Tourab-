package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.FigureSpiritRealm
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticFigure
import com.example.domain.TaskinAnalyzer
import com.example.domain.TaskinType
import com.example.ui.components.ElementPill
import com.example.ui.components.GenderPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.NaturePill
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.StandardNaturePill
import com.example.ui.components.formatDotComposition

private val planetFilterOptions = listOf(
  "Soleil",
  "Lune",
  "Mars",
  "Mercure",
  "Jupiter",
  "Vénus",
  "Saturne",
  "Nœud",
)

@Composable
fun CorrespondencesQuickRefScreen(
  figures: List<GeomancyFigure>,
  activeTaskin: TaskinType = TaskinType.WEST_AFRICAN_BAMANANKAN,
  onSelectFigureDetail: ((GeomancyFigure) -> Unit)? = null,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedElement by rememberSaveable { mutableStateOf<GeomancyElement?>(null) }
  var selectedPlanetFilter by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedSpiritRealm by rememberSaveable { mutableStateOf<FigureSpiritRealm?>(null) }
  var expandedBinary by rememberSaveable { mutableStateOf<String?>(null) }

  val filteredFigures = remember(
    figures,
    searchQuery,
    selectedElement,
    selectedPlanetFilter,
    selectedSpiritRealm,
    activeTaskin,
  ) {
    val q = searchQuery.trim()
    figures.filter { fig ->
      val (taskinElem, _) = TaskinAnalyzer.figureElementInTaskin(activeTaskin, fig.binaryCode, fig.element)
      val manuscript = TaskinAnalyzer.manuscriptCorrespondence(fig.binaryCode)
      val matchesElem = selectedElement == null || taskinElem == selectedElement
      val matchesPlanet = selectedPlanetFilter == null ||
        fig.planet.contains(selectedPlanetFilter!!, ignoreCase = true)
      val matchesRealm = selectedSpiritRealm == null || fig.spiritRealm == selectedSpiritRealm
      val matchesQuery = q.isEmpty() ||
        fig.traditionalName.contains(q, ignoreCase = true) ||
        fig.classicalName.contains(q, ignoreCase = true) ||
        fig.planet.contains(q, ignoreCase = true) ||
        fig.direction.contains(q, ignoreCase = true) ||
        fig.symbolColor.contains(q, ignoreCase = true) ||
        fig.traditionalSacrifice.contains(q, ignoreCase = true) ||
        manuscript.arabicName.contains(q, ignoreCase = true) ||
        manuscript.abjadLettersAndManzil.contains(q, ignoreCase = true) ||
        manuscript.bodyAnatomy.contains(q, ignoreCase = true)
      matchesElem && matchesPlanet && matchesRealm && matchesQuery
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp)
      .testTag("correspondences_quick_ref_list"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Public,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Correspondances Planétaires, Élémentaires & Spirituelles",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = "Vue synthétique des 16 figures : astre gouverneur, élément, mouvement, ordre spirituel (8 Humaines / 8 Djinns), direction, couleur rituelle, Saraka et correspondance Al-Fulak.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        placeholder = { Text("Filtrer par figure, planète, Saraka, manzil...") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("correspondences_search_input"),
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedElement == null,
              onClick = { selectedElement = null },
              modifier = Modifier.minimumInteractiveComponentSize(),
              label = { Text("Tous éléments") },
            )
          }
          items(GeomancyElement.entries) { elem ->
            FilterChip(
              selected = selectedElement == elem,
              onClick = { selectedElement = if (selectedElement == elem) null else elem },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("corr_filter_elem_${elem.name.lowercase()}"),
              label = { Text(elem.label) },
            )
          }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedPlanetFilter == null,
              onClick = { selectedPlanetFilter = null },
              modifier = Modifier.minimumInteractiveComponentSize(),
              label = { Text("Toutes planètes") },
            )
          }
          items(planetFilterOptions) { planet ->
            val label = if (planet == "Nœud") "Nœuds" else planet
            FilterChip(
              selected = selectedPlanetFilter == planet,
              onClick = { selectedPlanetFilter = if (selectedPlanetFilter == planet) null else planet },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("corr_filter_planet_${planet.lowercase()}"),
              label = { Text(label) },
            )
          }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedSpiritRealm == null,
              onClick = { selectedSpiritRealm = null },
              modifier = Modifier.minimumInteractiveComponentSize(),
              label = { Text("Tous ordres (${filteredFigures.size}/16)") },
            )
          }
          items(FigureSpiritRealm.entries) { realm ->
            FilterChip(
              selected = selectedSpiritRealm == realm,
              onClick = { selectedSpiritRealm = if (selectedSpiritRealm == realm) null else realm },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("corr_filter_realm_${realm.name.lowercase()}"),
              label = { Text(realm.label) },
            )
          }
        }
      }
    }

    if (filteredFigures.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Aucune correspondance pour ces filtres.",
              style = MaterialTheme.typography.titleSmall,
            )
            OutlinedButton(
              onClick = {
                searchQuery = ""
                selectedElement = null
                selectedPlanetFilter = null
                selectedSpiritRealm = null
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Réinitialiser")
            }
          }
        }
      }
    } else {
      items(filteredFigures, key = { "corr_${it.binaryCode}" }) { fig ->
        CorrespondenceFigureCard(
          figure = fig,
          activeTaskin = activeTaskin,
          expanded = expandedBinary == fig.binaryCode,
          onToggleExpand = {
            expandedBinary = if (expandedBinary == fig.binaryCode) null else fig.binaryCode
          },
          onOpenDetail = onSelectFigureDetail?.let { cb -> { cb(fig) } },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CorrespondenceFigureCard(
  figure: GeomancyFigure,
  activeTaskin: TaskinType,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onOpenDetail: (() -> Unit)?,
) {
  val stdFig = remember(figure.binaryCode) { GeomanticFigure.fromCatalogFigure(figure) }
  val (taskinElem, _) = remember(activeTaskin, figure.binaryCode, figure.element) {
    TaskinAnalyzer.figureElementInTaskin(activeTaskin, figure.binaryCode, figure.element)
  }
  val manuscript = remember(figure.binaryCode) {
    TaskinAnalyzer.manuscriptCorrespondence(figure.binaryCode)
  }
  val restingHouse = remember(activeTaskin, figure.binaryCode) {
    activeTaskin.restingHouseOf(figure.binaryCode)
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onToggleExpand)
      .border(
        width = if (expanded) 1.5.dp else 1.dp,
        color = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
        shape = RoundedCornerShape(16.dp),
      )
      .testTag("corr_card_${figure.binaryCode}"),
  ) {
    Column(
      modifier = Modifier.padding(13.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(width = 48.dp, height = 62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
          contentAlignment = Alignment.Center,
        ) {
          GeomancyFigureGlyph(rows = figure.rows, width = 30.dp, height = 46.dp)
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${figure.traditionalName} • M$restingHouse",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "${formatDotComposition(figure.rows)} (${figure.rows.sum()} pts)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
          Text(
            text = "${figure.classicalName} • ${manuscript.arabicName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            ElementPill(taskinElem)
            StandardNaturePill(stdFig.nature)
            SpiritRealmPill(figure.spiritRealm)
            NaturePill(figure.nature)
          }
        }

        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Réduire les correspondances" else "Déplier les correspondances",
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          QuickRefRow("Planète & Direction", "${figure.planet} • ${figure.direction} • Couleur : ${figure.symbolColor}")
          QuickRefRow("Lettres & Manzil", manuscript.abjadLettersAndManzil)
          QuickRefRow("Statut Spirituel", "${figure.gender.label} • ${figure.spiritRealm.label} (${if (figure.spiritRealm == FigureSpiritRealm.HUMAINE) "Siège en M15" else "Monde invisible"})")
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HorizontalDivider()
          QuickRefRow("Anatomie / Corps", manuscript.bodyAnatomy)
          QuickRefRow("Mots-clés", figure.keywords.joinToString(" • "))
          Text(
            text = figure.deepMeaning,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Saraka : ${figure.traditionalSacrifice}",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
          if (onOpenDetail != null) {
            OutlinedButton(
              onClick = onOpenDetail,
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize(),
            ) {
              Text("Voir la fiche complète et les 12 Maisons")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuickRefRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = "$label :",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}
