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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CeremonialStage
import com.example.domain.FigureRitualProfile
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyRitualCatalog
import com.example.domain.GeomanticFigure
import com.example.domain.GeomanticNature
import com.example.domain.TaskinAnalyzer
import com.example.domain.TaskinType
import com.example.ui.components.ElementPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.NaturePill
import com.example.ui.components.StandardNaturePill
import com.example.ui.components.TakhtBoard8422
import com.example.ui.components.elementColor
import com.example.ui.components.formatDotComposition
import com.example.domain.FigureGender
import com.example.domain.FigureSpiritRealm
import com.example.ui.audio.GeomancyTtsController
import com.example.ui.audio.TtsPlaybackState
import com.example.ui.audio.rememberGeomancyTtsController
import com.example.ui.components.FigureAudioMiniBar
import com.example.ui.components.GenderPill
import com.example.ui.components.ManbaHouseElementsPanel
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.simpleElementHint

object LibraryTabIndex {
  const val FIGURES = 0
  const val CORRESPONDENCES = 1
  const val AUDIO = 2
  const val GLOSSARY = 3
  const val RITUALS = 4
  const val HOUSES = 5
  const val TASKINS = 6
  const val SOURCES = 7
}

@Composable
fun LibraryScreen(
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  rituals: List<FigureRitualProfile> = GeomancyRitualCatalog.allRituals,
  ceremonialStages: List<CeremonialStage> = GeomancyRitualCatalog.ceremonialProtocol,
  isOffline: Boolean = false,
  rawJsonSchema: String,
  activeChart: com.example.domain.GeomancyChart? = null,
  requestedSubTab: Int = 0,
  onSubTabConsumed: () -> Unit = {},
  requestedFigureBinary: String? = null,
  onFigureBinaryConsumed: () -> Unit = {},
  onNotifyMessage: (String) -> Unit = {},
) {
  var activeSubTab by rememberSaveable { mutableIntStateOf(requestedSubTab.coerceIn(0, 7)) }
  var focusedRitualBinary by rememberSaveable { mutableStateOf<String?>(null) }
  LaunchedEffect(requestedSubTab) {
    if (requestedSubTab != 0) {
      activeSubTab = requestedSubTab.coerceIn(0, 7)
      onSubTabConsumed()
    }
  }
  val (ttsController, ttsState) = rememberGeomancyTtsController()
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedElement by rememberSaveable { mutableStateOf<GeomancyElement?>(null) }
  var selectedNature by rememberSaveable { mutableStateOf<GeomanticNature?>(null) }
  var selectedGender by rememberSaveable { mutableStateOf<FigureGender?>(null) }
  var selectedSpiritRealm by rememberSaveable { mutableStateOf<FigureSpiritRealm?>(null) }
  var selectedHouseElement by rememberSaveable { mutableStateOf<GeomancyElement?>(null) }
  var selectedTaskin by rememberSaveable { mutableStateOf(TaskinType.WEST_AFRICAN_BAMANANKAN) }
  var selectedFigure by remember { mutableStateOf<GeomancyFigure?>(null) }

  LaunchedEffect(requestedFigureBinary, figures) {
    if (!requestedFigureBinary.isNullOrBlank() && figures.isNotEmpty()) {
      val match = figures.firstOrNull { it.binaryCode == requestedFigureBinary }
      if (match != null) {
        activeSubTab = LibraryTabIndex.FIGURES
        selectedFigure = match
        onFigureBinaryConsumed()
      }
    }
  }

  val filteredFigures = remember(
    figures,
    searchQuery,
    selectedElement,
    selectedNature,
    selectedGender,
    selectedSpiritRealm,
    selectedTaskin,
  ) {
    figures.filter { fig ->
      val stdFig = GeomanticFigure.fromCatalogFigure(fig)
      val (taskinElem, _) = TaskinAnalyzer.figureElementInTaskin(selectedTaskin, fig.binaryCode, fig.element)
      val matchesElement = selectedElement == null || taskinElem == selectedElement
      val matchesNature = selectedNature == null || stdFig.nature == selectedNature
      val matchesGender = selectedGender == null || fig.gender == selectedGender
      val matchesSpirit = selectedSpiritRealm == null || fig.spiritRealm == selectedSpiritRealm
      val q = searchQuery.trim()
      val matchesQuery = q.isEmpty() ||
        fig.traditionalName.contains(q, ignoreCase = true) ||
        fig.bamanankanAliases.contains(q, ignoreCase = true) ||
        fig.classicalName.contains(q, ignoreCase = true) ||
        fig.binaryCode.contains(q, ignoreCase = true) ||
        stdFig.nature.label.contains(q, ignoreCase = true) ||
        taskinElem.label.contains(q, ignoreCase = true) ||
        fig.gender.label.contains(q, ignoreCase = true) ||
        fig.spiritRealm.label.contains(q, ignoreCase = true) ||
        fig.keywords.any { it.contains(q, ignoreCase = true) }
      matchesElement && matchesNature && matchesGender && matchesSpirit && matchesQuery
    }
  }

  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  Column(modifier = Modifier.fillMaxSize()) {
    ScrollableTabRow(selectedTabIndex = activeSubTab, edgePadding = 8.dp) {
      Tab(
        selected = activeSubTab == LibraryTabIndex.FIGURES,
        onClick = { activeSubTab = LibraryTabIndex.FIGURES },
        text = { Text("16 Figures") },
        modifier = Modifier.testTag("library_tab_figures"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.CORRESPONDENCES,
        onClick = { activeSubTab = LibraryTabIndex.CORRESPONDENCES },
        text = { Text("Correspondances") },
        modifier = Modifier.testTag("library_tab_correspondences"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.AUDIO,
        onClick = { activeSubTab = LibraryTabIndex.AUDIO },
        text = { Text("Audio") },
        modifier = Modifier.testTag("library_tab_audio"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.GLOSSARY,
        onClick = { activeSubTab = LibraryTabIndex.GLOSSARY },
        text = { Text("Glossaire") },
        modifier = Modifier.testTag("library_tab_glossary"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.RITUALS,
        onClick = { activeSubTab = LibraryTabIndex.RITUALS },
        text = { Text("Rituels") },
        modifier = Modifier.testTag("library_tab_rituals"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.HOUSES,
        onClick = { activeSubTab = LibraryTabIndex.HOUSES },
        text = { Text("Maisons") },
        modifier = Modifier.testTag("library_tab_houses"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.TASKINS,
        onClick = { activeSubTab = LibraryTabIndex.TASKINS },
        text = { Text("Tasakîn") },
        modifier = Modifier.testTag("library_tab_taskins"),
      )
      Tab(
        selected = activeSubTab == LibraryTabIndex.SOURCES,
        onClick = { activeSubTab = LibraryTabIndex.SOURCES },
        text = { Text("Sources") },
        modifier = Modifier.testTag("library_tab_sources"),
      )
    }

    when (activeSubTab) {
      0 -> LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Bibliothèque des 16 Figures",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Les 16 figures sont rigoureusement équilibrées : 4 Feu, 4 Air, 4 Eau, 4 Terre • 4 Mobiles, 4 Fixes, 4 Entrantes, 4 Sortantes • 8 Mâles & 8 Femelles • 8 Humaines (somme paire) & 8 Djinns (somme impaire).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Voir les éléments selon le Taskin :",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(TaskinType.entries, key = { "lib_taskin_${it.name}" }) { taskin ->
                val shortLabel = "${taskin.number}. ${taskin.title.substringAfter(". ").substringBefore(" (")}"
                FilterChip(
                  selected = selectedTaskin == taskin,
                  onClick = { selectedTaskin = taskin },
                  label = { Text(shortLabel) },
                  modifier = Modifier.testTag("library_taskin_${taskin.number}"),
                )
              }
            }
          }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Chercher Youssouf, Adama, Fixe, 1222...") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("encyclopedia_search_input"),
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          ElementFilterSelectorCard(
            figures = figures,
            activeTaskin = selectedTaskin,
            selectedElement = selectedElement,
            filteredCount = filteredFigures.size,
            onSelectElement = { selectedElement = it },
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              item {
                FilterChip(
                  selected = selectedNature == null,
                  onClick = { selectedNature = null },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("Toutes natures") },
                )
              }
              items(GeomanticNature.entries) { nat ->
                FilterChip(
                  selected = selectedNature == nat,
                  onClick = { selectedNature = if (selectedNature == nat) null else nat },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("${nat.label} (4)") },
                )
              }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              item {
                FilterChip(
                  selected = selectedGender == null,
                  onClick = { selectedGender = null },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("Tous genres") },
                )
              }
              items(FigureGender.entries) { g ->
                FilterChip(
                  selected = selectedGender == g,
                  onClick = { selectedGender = if (selectedGender == g) null else g },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("${g.label} (8)") },
                )
              }
              item {
                FilterChip(
                  selected = selectedSpiritRealm == null,
                  onClick = { selectedSpiritRealm = null },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("Tous ordres") },
                )
              }
              items(FigureSpiritRealm.entries) { s ->
                FilterChip(
                  selected = selectedSpiritRealm == s,
                  onClick = { selectedSpiritRealm = if (selectedSpiritRealm == s) null else s },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  label = { Text("${s.label} (8)") },
                )
              }
            }
          }
        }

        if (filteredFigures.isEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("library_empty_filter_state"),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.FilterList,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = "Aucune figure ne correspond aux filtres sélectionnés.",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Essayez de choisir « Tous » pour l'élément ou d'effacer la recherche.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                  onClick = {
                    selectedElement = null
                    selectedNature = null
                    selectedGender = null
                    selectedSpiritRealm = null
                    searchQuery = ""
                  },
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("library_reset_filters_button"),
                ) {
                  Text("Réinitialiser les filtres")
                }
              }
            }
          }
        } else {
          items(filteredFigures, key = { it.id }) { fig ->
            LibraryFigureCard(
              figure = fig,
              activeTaskin = selectedTaskin,
              onClick = { selectedFigure = fig },
            )
          }
        }
      }

      LibraryTabIndex.CORRESPONDENCES -> CorrespondencesQuickRefScreen(
        figures = figures,
        activeTaskin = selectedTaskin,
        onSelectFigureDetail = { selectedFigure = it },
      )

      LibraryTabIndex.AUDIO -> PronunciationAudioScreen(
        figures = figures,
        ttsController = ttsController,
        ttsState = ttsState,
      )

      LibraryTabIndex.GLOSSARY -> GlossaryScreen(
        figuresByBinary = byBinary,
        ttsController = ttsController,
        ttsState = ttsState,
      )

      LibraryTabIndex.RITUALS -> RitualGuideScreen(
        figures = figures,
        rituals = rituals,
        ceremonialStages = ceremonialStages,
        isOffline = isOffline,
        activeChart = activeChart,
        ttsController = ttsController,
        ttsState = ttsState,
        focusedFigureBinary = focusedRitualBinary,
        onFocusedFigureConsumed = { focusedRitualBinary = null },
        onOpenFigureDetail = { fig -> selectedFigure = fig },
        onNotifyMessage = onNotifyMessage,
      )

      LibraryTabIndex.HOUSES -> LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          ManbaHouseElementsPanel(
            figures = figures,
            houses = houses,
            activeChart = activeChart,
          )
        }
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = selectedHouseElement == null,
                onClick = { selectedHouseElement = null },
                label = { Text("Toutes (${houses.size})") },
              )
            }
            items(GeomancyElement.entries) { elem ->
              val houseCount = houses.count { it.element == elem }
              FilterChip(
                selected = selectedHouseElement == elem,
                onClick = { selectedHouseElement = if (selectedHouseElement == elem) null else elem },
                label = { Text("${elem.label} ($houseCount)") },
              )
            }
          }
        }
        val displayedHouses = if (selectedHouseElement == null) houses else houses.filter { it.element == selectedHouseElement }
        items(displayedHouses, key = { it.number }) { house ->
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

      LibraryTabIndex.TASKINS -> LazyColumn(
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
              TaskinDocBlock("Méthode d'organisation", selectedTaskin.method)
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "Étapes pas à pas",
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
          val taskinMap = remember(selectedTaskin, byBinary) {
            selectedTaskin.orderedBinaryCodes.mapIndexedNotNull { idx, code ->
              byBinary[code]?.let { (idx + 1) to it }
            }.toMap()
          }
          var taskinRtl by rememberSaveable { mutableStateOf(true) }

          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Tableau du Taskin en 8 / 4 / 2 / 2",
                  style = MaterialTheme.typography.titleMedium,
                )
                FilterChip(
                  selected = taskinRtl,
                  onClick = { taskinRtl = !taskinRtl },
                  label = { Text(if (taskinRtl) "Sens : Droite → Gauche" else "Sens : Gauche → Droite") },
                  modifier = Modifier.testTag("toggle_taskin_direction_chip"),
                )
              }
              TakhtBoard8422(
                figuresByPosition = taskinMap,
                rightToLeft = taskinRtl,
                targetPosition = null,
                positionPrefix = "M",
                tagPrefix = "taskin_board_pos",
                tierLabels = listOf(
                  if (taskinRtl) "8 • Maisons M8..M5 | M4..M1" else "8 • Maisons M1..M4 | M5..M8",
                  if (taskinRtl) "4 • Degrés M12 ← M9" else "4 • Degrés M9 → M12",
                  if (taskinRtl) "2 • Témoins M14 • M13" else "2 • Témoins M13 • M14",
                  "2 • Sceau M15 & M16",
                ),
                onSelectPosition = { _, fig -> selectedFigure = fig },
              )
            }
          }
        }
        item {
          Text(
            text = "Détail des 16 Positions (M1 à M16)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
        itemsIndexed(selectedTaskin.orderedBinaryCodes) { idx, code ->
          val fig = byBinary[code]
          if (fig != null) {
            val stdFig = GeomanticFigure.fromCatalogFigure(fig)
            val houseElem = TaskinAnalyzer.positionElementForTaskin(selectedTaskin, idx + 1)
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
                    text = "${formatDotComposition(fig.rows)} • Nature : ${stdFig.nature.label} • Rang ${houseElem.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Column(
                  horizontalAlignment = Alignment.End,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  ElementPill(houseElem)
                  StandardNaturePill(stdFig.nature)
                }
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
          Icon(
            Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = "Référentiel des 16 Figures & 12 Maisons",
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Text(
          text = "Retrouvez ici l'ensemble des 16 figures de base, des 12 maisons et de leurs 192 sens croisés tirés des manuscrits traditionnels.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = rawJsonSchema.take(4000) + if (rawJsonSchema.length > 4000) "\n\n... (suite complète enregistrée dans les archives de l'application)" else "",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }
  }

  val detailFigure = selectedFigure
  if (detailFigure != null) {
    val detailRitual = rituals.firstOrNull { it.binaryCode == detailFigure.binaryCode }
      ?: GeomancyRitualCatalog.forBinary(detailFigure.binaryCode)
    FigureDetailDialog(
      figure = detailFigure,
      houses = houses,
      ritual = detailRitual,
      ttsController = ttsController,
      ttsState = ttsState,
      onOpenRitual = {
        focusedRitualBinary = detailFigure.binaryCode
        selectedFigure = null
        activeSubTab = LibraryTabIndex.RITUALS
      },
      onDismiss = { selectedFigure = null },
    )
  }
}

@Composable
private fun ElementFilterSelectorCard(
  figures: List<GeomancyFigure>,
  activeTaskin: TaskinType,
  selectedElement: GeomancyElement?,
  filteredCount: Int,
  onSelectElement: (GeomancyElement?) -> Unit,
) {
  val elementCounts = remember(figures, activeTaskin) {
    GeomancyElement.entries.associateWith { elem ->
      TaskinAnalyzer.filterFiguresByElement(figures, activeTaskin, elem).size
    }
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
      .testTag("library_element_filter_card"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.FilterList,
            contentDescription = "Filtrer les figures par élément",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Filtrer par élément",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Text(
            text = if (selectedElement == null) "$filteredCount / ${figures.size} figures"
            else "${selectedElement.label} : $filteredCount fig.",
            style = MaterialTheme.typography.labelSmall,
            color = selectedElement?.let { elementColor(it) } ?: MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
              .padding(horizontal = 10.dp, vertical = 4.dp)
              .testTag("library_filtered_count_badge"),
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedElement == null,
            onClick = { onSelectElement(null) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("library_element_filter_all"),
            label = { Text("Tous (${figures.size})") },
          )
        }
        items(GeomancyElement.entries) { elem ->
          val tint = elementColor(elem)
          val count = elementCounts[elem] ?: 0
          val icon = when (elem) {
            GeomancyElement.FEU -> Icons.Filled.LocalFireDepartment
            GeomancyElement.AIR -> Icons.Filled.Air
            GeomancyElement.EAU -> Icons.Filled.WaterDrop
            GeomancyElement.TERRE -> Icons.Filled.Terrain
          }
          FilterChip(
            selected = selectedElement == elem,
            onClick = { onSelectElement(if (selectedElement == elem) null else elem) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("library_element_filter_${elem.name.lowercase()}"),
            leadingIcon = {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = tint.copy(alpha = 0.22f),
              selectedLabelColor = tint,
            ),
            label = { Text("${elem.label} ($count)") },
          )
        }
      }
    }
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
private fun LibraryFigureCard(
  figure: GeomancyFigure,
  activeTaskin: TaskinType,
  onClick: () -> Unit,
) {
  val stdFigure = remember(figure.binaryCode) { GeomanticFigure.fromCatalogFigure(figure) }
  val (taskinElement, taskinNote) = remember(activeTaskin, figure.binaryCode, figure.element) {
    TaskinAnalyzer.figureElementInTaskin(activeTaskin, figure.binaryCode, figure.element)
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
      .testTag("figure_card_${figure.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "M${activeTaskin.restingHouseOf(figure.binaryCode)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = formatDotComposition(figure.rows),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Box(
        modifier = Modifier
          .size(width = 62.dp, height = 76.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center,
      ) {
        GeomancyFigureGlyph(rows = figure.rows, width = 36.dp, height = 54.dp)
      }

      Text(
        text = figure.traditionalName,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = figure.classicalName,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ElementPill(taskinElement)
        StandardNaturePill(stdFigure.nature)
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GenderPill(figure.gender)
        SpiritRealmPill(figure.spiritRealm)
      }

      Text(
        text = "$taskinNote\n${taskinElement.label} (${simpleElementHint(taskinElement)}) • ${stdFigure.nature.label} • ${figure.gender.label} • ${figure.spiritRealm.label}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun FigureDetailDialog(
  figure: GeomancyFigure,
  houses: List<GeomancyHouse>,
  ritual: FigureRitualProfile?,
  ttsController: GeomancyTtsController,
  ttsState: TtsPlaybackState,
  onOpenRitual: () -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedHouse by remember { mutableIntStateOf(1) }
  val stdFigure = remember(figure.binaryCode) { GeomanticFigure.fromCatalogFigure(figure) }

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
        FigureAudioMiniBar(
          binaryCode = figure.binaryCode,
          ttsController = ttsController,
          ttsState = ttsState,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(rows = figure.rows, width = 44.dp, height = 64.dp, showElementGuides = true)
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Points (haut → bas) : ${formatDotComposition(figure.rows)}", style = MaterialTheme.typography.labelSmall)
            Text("Maison de repos : M${figure.restingHouse} • Planète : ${figure.planet}", style = MaterialTheme.typography.bodySmall)
            Text("Direction : ${figure.direction} • Couleur : ${figure.symbolColor}", style = MaterialTheme.typography.bodySmall)
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ElementPill(figure.element)
              StandardNaturePill(stdFigure.nature)
              NaturePill(figure.nature)
            }
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GenderPill(figure.gender)
              SpiritRealmPill(figure.spiritRealm)
            }
          }
        }

        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "En clair : Élément ${figure.element.label} (${simpleElementHint(figure.element)}). " +
              "Nature ${stdFigure.nature.label} — ${stdFigure.nature.simpleExplanation}. " +
              "Genre : ${figure.gender.label}. Ordre : ${figure.spiritRealm.label} (${figure.spiritRealm.plainHint})",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(10.dp),
          )
        }

        val manuscriptInfo = remember(figure.binaryCode) {
          TaskinAnalyzer.manuscriptCorrespondence(figure.binaryCode)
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
                "Partie du corps : ${manuscriptInfo.bodyAnatomy}\n" +
                "Total des points : ${manuscriptInfo.dotCount} • Rangs : Bamanankan M${manuscriptInfo.bazdahRank} • Abdah M${manuscriptInfo.abdahRank} • Ayqa'gh M${manuscriptInfo.ayqaghRank}",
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
          text = "Signification en Afrique de l'Ouest",
          style = MaterialTheme.typography.titleMedium,
        )
        Text(text = figure.deepMeaning, style = MaterialTheme.typography.bodyMedium)

        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Saraka : ${figure.traditionalSacrifice}",
              style = MaterialTheme.typography.bodySmall,
            )
            ritual?.let { figureRitual ->
              Text(
                text = "Invocation (${figureRitual.sacredDayAndHour}) : ${figureRitual.traditionalFormula}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
              )
            }
            OutlinedButton(
              onClick = onOpenRitual,
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("figure_dialog_open_ritual_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Spa,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Voir le rituel & l'invocation")
            }
          }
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
