package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CastingMethod
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import com.example.domain.GeomanticFigure
import com.example.domain.StructuredReadingNotes
import com.example.domain.TaskinType
import com.example.domain.ThemeCalculator
import com.example.ui.components.ElementPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.NaturePill
import com.example.ui.components.PersonalSpiritualNotesCard
import com.example.ui.components.SandDrawingExerciseCard
import com.example.ui.components.SaveDestination
import com.example.ui.components.SaveThemeWithNotesDialog
import com.example.ui.components.ShaklaSynthesisCard
import com.example.ui.components.StandardNaturePill
import com.example.ui.components.TakhtBoard8422
import com.example.ui.components.formatDotComposition
import com.example.ui.components.natureColor
import kotlin.random.Random

@Composable
fun CastingStudioScreen(
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  activeChart: GeomancyChart?,
  activeInterpretation: GeomancyInterpretation?,
  activeTaskin: TaskinType,
  activeThemeName: String,
  activeNotesDraft: StructuredReadingNotes,
  isSaving: Boolean,
  isExportingPdf: Boolean,
  onSelectTaskin: (TaskinType) -> Unit,
  onUpdateNotesDraft: (StructuredReadingNotes) -> Unit,
  onClearNotesDraft: () -> Unit,
  onCastQuick: (String, Int) -> Unit,
  onCastSandTap: (List<List<Int>>, String, Int) -> Unit,
  onCastManual: (List<GeomancyFigure>, String, Int) -> Unit,
  onCastTahlif: () -> Unit,
  onCastInqilab: () -> Unit,
  onCastFourEssences: () -> Unit,
  onCastBulughSecondary: () -> Unit,
  onSaveWithDestination: (title: String, notes: String, destination: SaveDestination) -> Unit,
  onExportPdf: (String) -> Unit,
  onSharePdf: () -> Unit,
  onOpenRitualsGuide: () -> Unit = {},
) {
  var question by rememberSaveable { mutableStateOf("") }
  var selectedHouse by rememberSaveable { mutableIntStateOf(2) }
  var selectedModeTab by rememberSaveable { mutableIntStateOf(0) }
  var inspectedHouse by remember { mutableStateOf<Int?>(null) }
  var saveDialogInitialDest by remember { mutableStateOf<SaveDestination?>(null) }

  val primaryHouses = remember(houses) { houses.filter { it.number in 1..12 } }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(136.dp)
          .clip(RoundedCornerShape(22.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_sand_divination),
          contentDescription = "Plateau de tirage géomantique",
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD150F0C)))
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp),
        ) {
          Text(
            text = "CALCUL DES 16 MAISONS & INTERPRÉTATION",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = "Atelier du Sable",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "1. Formulez votre Intention & Choisissez la Maison",
            style = MaterialTheme.typography.titleMedium,
          )
          OutlinedTextField(
            value = question,
            onValueChange = { if (it.length <= 240) question = it },
            label = { Text("Question ou sujet de consultation") },
            placeholder = { Text("Ex : Mon projet commercial va-t-il prospérer ?") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("casting_question_input"),
          )
          Text(
            text = "Maison ciblée (M1 à M12) :",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(primaryHouses, key = { it.number }) { house ->
              FilterChip(
                selected = selectedHouse == house.number,
                onClick = { selectedHouse = house.number },
                label = {
                  Text("M${house.number} • ${house.domain.substringBefore(" &").substringBefore(",")}")
                },
                modifier = Modifier.testTag("house_chip_${house.number}"),
              )
            }
          }
          Text(
            text = "Méthode de lecture (Taskin) :",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TaskinType.entries, key = { it.name }) { taskin ->
              val shortLabel = "${taskin.number}. ${taskin.title.substringAfter(". ").substringBefore(" (")}"
              FilterChip(
                selected = activeTaskin == taskin,
                onClick = { onSelectTaskin(taskin) },
                label = { Text(shortLabel) },
                modifier = Modifier.testTag("taskin_chip_${taskin.name.lowercase()}"),
              )
            }
          }
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(bottom = 14.dp)) {
          TabRow(selectedTabIndex = selectedModeTab) {
            Tab(
              selected = selectedModeTab == 0,
              onClick = { selectedModeTab = 0 },
              text = { Text("4 Boutons") },
              icon = { Icon(Icons.Filled.Casino, contentDescription = null) },
            )
            Tab(
              selected = selectedModeTab == 1,
              onClick = { selectedModeTab = 1 },
              text = { Text("Sable") },
              icon = { Icon(Icons.Filled.TouchApp, contentDescription = null) },
            )
            Tab(
              selected = selectedModeTab == 2,
              onClick = { selectedModeTab = 2 },
              text = { Text("Manuel") },
              icon = { Icon(Icons.Filled.Tune, contentDescription = null) },
            )
          }

          AnimatedContent(
            targetState = selectedModeTab,
            transitionSpec = {
              (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { w -> if (targetState > initialState) w / 6 else -w / 6 }) togetherWith
                fadeOut(tween(180))
            },
            modifier = Modifier
              .padding(horizontal = 16.dp, vertical = 14.dp)
              .animateContentSize(),
            label = "casting_mode_tab_content",
          ) { tabIndex ->
            when (tabIndex) {
              0 -> FourButtonsMotherPane(
                figures = figures,
                onThemeCalculated = { mothers ->
                  onCastManual(mothers, question, selectedHouse)
                },
                onCastAllQuick = { onCastQuick(question, selectedHouse) },
              )
              1 -> SandTapPane(
                figures = figures,
                enabled = figures.size == 16,
                onCast = { tapMatrix -> onCastSandTap(tapMatrix, question, selectedHouse) },
              )
              else -> ManualMothersPane(
                figures = figures,
                onCast = { mothers -> onCastManual(mothers, question, selectedHouse) },
              )
            }
          }
        }
      }
    }

    if (activeChart != null && activeInterpretation != null) {
      item {
        Chart16HousesCard(
          chart = activeChart,
          batinHouses = activeInterpretation.batinHouses,
          targetHouse = activeInterpretation.questionHouse,
          onInspectHouse = { houseNum -> inspectedHouse = houseNum },
          onCastTahlif = onCastTahlif,
          onCastInqilab = onCastInqilab,
        )
      }

      item {
        ShaklaSynthesisCard(
          chart = activeChart,
          figures = figures,
          fourEssences = activeInterpretation.fourEssencesReport,
          synthesis = activeInterpretation.shaklaSynthesis,
          onCastFourEssences = onCastFourEssences,
          onCastBulughSecondary = onCastBulughSecondary,
        )
      }

      item {
        PersonalSpiritualNotesCard(
          notes = activeNotesDraft,
          onNotesChange = onUpdateNotesDraft,
          suggestedSummarySnippet = activeInterpretation.compactSummary,
          onClearNotes = onClearNotesDraft,
        )
      }

      item {
        AlgorithmicInterpretationCard(
          interpretation = activeInterpretation,
          activeTaskin = activeTaskin,
          activeThemeName = activeThemeName,
          isSaving = isSaving,
          isExportingPdf = isExportingPdf,
          onSelectTaskin = onSelectTaskin,
          onSaveReading = { saveDialogInitialDest = SaveDestination.CLOUD },
          onRequestSaveLocalTheme = { saveDialogInitialDest = SaveDestination.BOTH },
          onExportPdf = {
            val suggested = activeThemeName.ifBlank {
              activeInterpretation.question.ifBlank { "theme_m${activeInterpretation.questionHouse}" }
            }
            onExportPdf(com.example.data.local.GeomancyPdfExporter.suggestedPdfFileName(suggested))
          },
          onSharePdf = onSharePdf,
          onOpenRitualsGuide = onOpenRitualsGuide,
        )
      }
    }
  }

  val requestedSaveDest = saveDialogInitialDest
  if (requestedSaveDest != null && activeInterpretation != null) {
    SaveThemeWithNotesDialog(
      defaultTitle = activeThemeName.ifBlank {
        activeInterpretation.question.trim().ifBlank {
          "Thème M${activeInterpretation.questionHouse} • ${activeChart?.judge?.traditionalName ?: ""}"
        }
      },
      defaultNotes = activeNotesDraft.toFormattedString(),
      suggestedInterpretationSnippet = activeInterpretation.compactSummary,
      initialDestination = requestedSaveDest,
      onDismiss = { saveDialogInitialDest = null },
      onConfirm = { chosenName, notes, dest ->
        onSaveWithDestination(chosenName, notes, dest)
        saveDialogInitialDest = null
      },
    )
  }

  val houseToInspect = inspectedHouse
  if (houseToInspect != null && activeChart != null) {
    val fig = activeChart.housesFigures[houseToInspect]
    val houseMeta = houses.firstOrNull { it.number == houseToInspect }
    if (fig != null) {
      AlertDialog(
        onDismissRequest = { inspectedHouse = null },
        title = {
          Text(
            text = "M$houseToInspect • ${fig.traditionalName}",
            style = MaterialTheme.typography.headlineSmall,
          )
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(rows = fig.rows, width = 40.dp, height = 58.dp)
              Column {
                Text(fig.bamanankanAliases, style = MaterialTheme.typography.labelLarge)
                Text("${fig.classicalName} • ${fig.binaryCode}", style = MaterialTheme.typography.labelSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  ElementPill(fig.element)
                  NaturePill(fig.nature)
                }
              }
            }
            if (houseMeta != null) {
              Text(
                text = "${houseMeta.traditionalName} (${houseMeta.domain})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = if (houseToInspect in 1..12) {
                  fig.houseRoles[houseToInspect] ?: fig.deepMeaning
                } else {
                  houseMeta.description + "\n\n" + fig.deepMeaning
                },
                style = MaterialTheme.typography.bodyLarge,
              )
            }
            val taskinRestingHouse = activeTaskin.restingHouseOf(fig.binaryCode)
            if (taskinRestingHouse == houseToInspect) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = "Selon le ${activeTaskin.title}, cette figure siège dans sa Maison de repos (M$taskinRestingHouse) : son influence est pleinement amplifiée.",
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }
        },
        confirmButton = {
          Button(onClick = { inspectedHouse = null }) { Text("Compris") }
        },
      )
    }
  }
}

@Composable
private fun SandTapPane(
  figures: List<GeomancyFigure>,
  enabled: Boolean,
  onCast: (List<List<Int>>) -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  var exerciseMode by rememberSaveable { mutableStateOf(false) }
  val counts = remember {
    mutableStateListOf(
      1, 2, 1, 2,
      1, 1, 2, 2,
      2, 1, 1, 1,
      2, 2, 1, 2,
    )
  }
  val elementLabels = listOf("Feu", "Air", "Eau", "Terre")
  var activeMother by remember { mutableIntStateOf(0) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = !exerciseMode,
        onClick = { exerciseMode = false },
        label = { Text("Sable Libre", maxLines = 1) },
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("sand_mode_free_chip"),
      )
      FilterChip(
        selected = exerciseMode,
        onClick = { exerciseMode = true },
        label = { Text("Exercice Pas à Pas", maxLines = 1) },
        modifier = Modifier
          .weight(1.25f)
          .minimumInteractiveComponentSize()
          .testTag("sand_mode_exercise_chip"),
      )
    }

    if (exerciseMode) {
      SandDrawingExerciseCard(
        figures = figures,
        onCompleteWithMothers = { _, matrix -> onCast(matrix) },
        actionLabel = "Ériger le Thème",
      )
      return@Column
    }

    Text(
      text = "Frappez chaque ligne élémentaire sur le sable pour la Mère sélectionnée : un nombre impair laisse 1 point, un nombre pair laisse 2 points.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      (0..3).forEach { mIdx ->
        val selected = activeMother == mIdx
        Surface(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable { activeMother = mIdx }
            .border(
              width = if (selected) 2.dp else 1.dp,
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              shape = RoundedCornerShape(12.dp),
            ),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("Mère ${mIdx + 1}", style = MaterialTheme.typography.labelLarge)
            val rows = (0..3).map { r -> if (counts[mIdx * 4 + r] % 2 != 0) 1 else 2 }
            Spacer(modifier = Modifier.height(4.dp))
            GeomancyFigureGlyph(rows = rows, width = 24.dp, height = 34.dp, animateDots = true)
          }
        }
      }
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f))
        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      (0..3).forEach { rowIdx ->
        val flatIdx = activeMother * 4 + rowIdx
        val c = counts[flatIdx]
        val parity = if (c % 2 != 0) 1 else 2
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              counts[flatIdx] = c + 1
            }
            .padding(horizontal = 12.dp)
            .testTag("sand_row_tap_$rowIdx"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val groupedStrokes = buildString {
            repeat(c / 2) { append("|| ") }
            if (c % 2 != 0) append("|")
          }.trim()
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${elementLabels[rowIdx]} ($c traits)",
              style = MaterialTheme.typography.labelLarge,
            )
            Text(
              text = groupedStrokes,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (parity == 1) "1 point (Impair)" else "2 points (Pair)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              repeat(parity) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
                )
              }
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = {
          for (i in 0 until counts.size) counts[i] = (1..7).random()
        },
        modifier = Modifier.weight(1f),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text("Effacer / Aléa")
      }
      Button(
        onClick = {
          val matrix = (0..3).map { m -> (0..3).map { r -> counts[m * 4 + r] } }
          onCast(matrix)
        },
        enabled = enabled,
        modifier = Modifier
          .weight(1.4f)
          .testTag("cast_sand_button"),
      ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text("Ériger le Thème")
      }
    }
  }
}

@Composable
private fun FourButtonsMotherPane(
  figures: List<GeomancyFigure>,
  onThemeCalculated: (List<GeomancyFigure>) -> Unit,
  onCastAllQuick: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val themeCalculator = remember { ThemeCalculator() }
  val generatedMothers = remember { mutableStateListOf<GeomanticFigure?>(null, null, null, null) }
  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  fun drawOneMother(index: Int) {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    val rows = List(4) { if (Random.nextBoolean()) 1 else 2 }
    generatedMothers[index] = GeomanticFigure.fromRows(rows)
    val readyMothers = generatedMothers.filterNotNull()
    if (readyMothers.size == 4 && byBinary.size == 16) {
      // Calcul immédiat des 12 maisons dérivées via ThemeCalculator puis affichage 8/4/2/2
      val completeTheme = themeCalculator.calculateTheme(readyMothers)
      val catalogMothers = completeTheme.mothers.map { byBinary.getValue(it.binaryCode) }
      onThemeCalculated(catalogMothers)
    }
  }

  val readyCount = generatedMothers.count { it != null }
  val readyProgress by animateFloatAsState(
    targetValue = readyCount / 4f,
    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
    label = "mothers_ready_progress",
  )

  Column(
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
  ) {
    Text(
      text = "Appuyez sur les 4 boutons ci-dessous pour tirer les 4 Mères (M1 à M4). Dès que les 4 Mères sont prêtes, les 12 maisons dérivées s'affichent automatiquement en 8 / 4 / 2 / 2.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    LinearProgressIndicator(
      progress = { readyProgress },
      modifier = Modifier
        .fillMaxWidth()
        .height(5.dp)
        .clip(RoundedCornerShape(999.dp)),
    )

    listOf(0 to 1, 2 to 3).forEach { (leftIdx, rightIdx) ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        listOf(leftIdx, rightIdx).forEach { idx ->
          val fig = generatedMothers[idx]
          val cardBg by animateColorAsState(
            targetValue = if (fig != null) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
            animationSpec = tween(280),
            label = "mother_card_bg_$idx",
          )
          val cardBorder by animateColorAsState(
            targetValue = if (fig != null) {
              MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            } else {
              MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            },
            animationSpec = tween(280),
            label = "mother_card_border_$idx",
          )
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            modifier = Modifier
              .weight(1f)
              .border(
                width = 1.dp,
                color = cardBorder,
                shape = RoundedCornerShape(14.dp),
              ),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Mère ${idx + 1} (M${idx + 1})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              AnimatedContent(
                targetState = fig,
                transitionSpec = {
                  (fadeIn(tween(280)) + scaleIn(
                    initialScale = 0.80f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
                  )) togetherWith (fadeOut(tween(160)) + scaleOut(targetScale = 0.90f))
                },
                label = "mother_reveal_$idx",
              ) { revealed ->
                if (revealed != null) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    GeomancyFigureGlyph(
                      rows = revealed.rows,
                      width = 28.dp,
                      height = 42.dp,
                      animateDots = true,
                    )
                    Text(
                      text = revealed.traditionalName,
                      style = MaterialTheme.typography.titleSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "Points : ${formatDotComposition(revealed.rows)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      ElementPill(revealed.element)
                      StandardNaturePill(revealed.nature)
                    }
                  }
                } else {
                  Box(
                    modifier = Modifier.height(66.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "En attente",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
              Button(
                onClick = { drawOneMother(idx) },
                enabled = figures.size == 16,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("generate_mother_${idx + 1}"),
              ) {
                Text(
                  text = if (fig == null) "Générer M${idx + 1}" else "Retirer M${idx + 1}",
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = if (readyCount == 4) {
          "4 / 4 Mères prêtes • 12 maisons calculées ✓"
        } else {
          "Mères générées : $readyCount / 4"
        },
        style = MaterialTheme.typography.labelMedium,
        color = if (readyCount == 4) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          (0..3).forEach { idx ->
            val rows = List(4) { if (Random.nextBoolean()) 1 else 2 }
            generatedMothers[idx] = GeomanticFigure.fromRows(rows)
          }
          val readyMothers = generatedMothers.filterNotNull()
          if (readyMothers.size == 4 && byBinary.size == 16) {
            val completeTheme = themeCalculator.calculateTheme(readyMothers)
            onThemeCalculated(completeTheme.mothers.map { byBinary.getValue(it.binaryCode) })
          } else {
            onCastAllQuick()
          }
        },
        enabled = figures.size == 16,
        modifier = Modifier.testTag("quick_cast_button"),
      ) {
        Text("Tout tirer")
      }
    }
  }
}

@Composable
private fun ManualMothersPane(
  figures: List<GeomancyFigure>,
  onCast: (List<GeomancyFigure>) -> Unit,
) {
  if (figures.size < 16) return
  val selected = remember(figures) {
    mutableStateListOf(figures[0], figures[1], figures[2], figures[3])
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      text = "Sélectionnez manuellement les 4 figures Mères (M1 à M4) d'un tirage déjà tracé sur papier ou sable :",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      (0..3).forEach { idx ->
        var expanded by remember { mutableStateOf(false) }
        val fig = selected[idx]
        Box(modifier = Modifier.weight(1f)) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { expanded = true }
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          ) {
            Column(
              modifier = Modifier.padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("M${idx + 1}", style = MaterialTheme.typography.labelSmall)
              Spacer(modifier = Modifier.height(4.dp))
              GeomancyFigureGlyph(rows = fig.rows, width = 26.dp, height = 38.dp)
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = fig.traditionalName,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            figures.forEach { candidate ->
              DropdownMenuItem(
                text = { Text("${candidate.traditionalName} (${candidate.binaryCode})") },
                onClick = {
                  selected[idx] = candidate
                  expanded = false
                },
              )
            }
          }
        }
      }
    }
    Button(
      onClick = { onCast(selected.toList()) },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("manual_cast_button"),
    ) {
      Text("Calculer les 16 Maisons")
    }
  }
}

@Composable
private fun Chart16HousesCard(
  chart: GeomancyChart,
  batinHouses: Map<Int, GeomancyFigure>,
  targetHouse: Int,
  onInspectHouse: (Int) -> Unit,
  onCastTahlif: () -> Unit,
  onCastInqilab: () -> Unit,
) {
  var showDerivations by remember { mutableStateOf(false) }
  var showBatin by remember { mutableStateOf(false) }
  var rightToLeft by rememberSaveable { mutableStateOf(true) }
  val activeMap = if (showBatin && batinHouses.size == 16) batinHouses else chart.housesFigures

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = if (showBatin) "Face Cachée du Thème (8 / 4 / 2 / 2)" else "Tableau Complet 8 / 4 / 2 / 2",
        style = MaterialTheme.typography.headlineSmall,
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
          FilterChip(
            selected = !showBatin,
            onClick = { showBatin = false },
            label = { Text("Thème Visible") },
          )
        }
        item {
          FilterChip(
            selected = showBatin,
            onClick = { showBatin = true },
            label = { Text("Face Cachée (Batin)") },
            modifier = Modifier.testTag("toggle_batin_chip"),
          )
        }
        item {
          FilterChip(
            selected = rightToLeft,
            onClick = { rightToLeft = !rightToLeft },
            label = { Text(if (rightToLeft) "Sens : Droite → Gauche" else "Sens : Gauche → Droite") },
            modifier = Modifier.testTag("toggle_chart_direction_chip"),
          )
        }
      }
      Text(
        text = "Touchez une maison pour lire le rôle exact de la figure qui l'occupe.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      TakhtBoard8422(
        figuresByPosition = activeMap,
        rightToLeft = rightToLeft,
        targetPosition = targetHouse,
        positionPrefix = "M",
        tagPrefix = "chart_house",
        tierLabels = listOf(
          if (rightToLeft) "8 • Filles (M8..M5) | Mères (M4..M1)" else "8 • Mères (M1..M4) | Filles (M5..M8)",
          if (rightToLeft) "4 • Nièces (M12 ← M9)" else "4 • Nièces (M9 → M12)",
          if (rightToLeft) "2 • Témoins (Gauche M14 • Droit M13)" else "2 • Témoins (M13 • M14)",
          "2 • Juge (M15) & Sentence (M16)",
        ),
        animateReveal = true,
        revealTrigger = chart,
        onSelectPosition = { houseNum, _ -> onInspectHouse(houseNum) },
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onCastTahlif,
          modifier = Modifier
            .weight(1f)
            .testTag("tahlif_awtad_button"),
        ) {
          Text("4 Piliers (Tahlif)", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = onCastInqilab,
          modifier = Modifier
            .weight(1f)
            .testTag("inqilab_chart_button"),
        ) {
          Text("Thème Inversé (Inqilab)", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      TextButton(
        onClick = { showDerivations = !showDerivations },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          if (showDerivations) "Masquer les étapes de calcul (M5–M16)" else "Comment les 12 autres maisons sont calculées",
        )
      }

      AnimatedVisibility(
        visible = showDerivations,
        enter = fadeIn(tween(240)) + expandVertically(tween(260)),
        exit = fadeOut(tween(180)) + shrinkVertically(tween(220)),
      ) {
        val h = chart.housesFigures
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Des 4 Mères vers les 4 Filles (lecture en travers)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "• M5 (${h.getValue(5).traditionalName}) = Têtes (Feu) de M1 à M4 (${h.getValue(5).binaryCode})\n" +
                "• M6 (${h.getValue(6).traditionalName}) = Poitrines (Air) de M1 à M4 (${h.getValue(6).binaryCode})\n" +
                "• M7 (${h.getValue(7).traditionalName}) = Ventres (Eau) de M1 à M4 (${h.getValue(7).binaryCode})\n" +
                "• M8 (${h.getValue(8).traditionalName}) = Pieds (Terre) de M1 à M4 (${h.getValue(8).binaryCode})",
              style = MaterialTheme.typography.bodySmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Additions deux à deux (1+1=2, 2+2=2, 1+2=1)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = "• M9 (${h.getValue(9).traditionalName}) = M1 + M2  |  M10 (${h.getValue(10).traditionalName}) = M3 + M4\n" +
                "• M11 (${h.getValue(11).traditionalName}) = M5 + M6  |  M12 (${h.getValue(12).traditionalName}) = M7 + M8\n" +
                "• Témoin Droit M13 (${h.getValue(13).traditionalName}) = M9 + M10\n" +
                "• Témoin Gauche M14 (${h.getValue(14).traditionalName}) = M11 + M12\n" +
                "• Juge M15 (${h.getValue(15).traditionalName}) = M13 + M14\n" +
                "• Mot final M16 (${h.getValue(16).traditionalName}) = M15 + M1",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AlgorithmicInterpretationCard(
  interpretation: GeomancyInterpretation,
  activeTaskin: TaskinType,
  activeThemeName: String,
  isSaving: Boolean,
  isExportingPdf: Boolean,
  onSelectTaskin: (TaskinType) -> Unit,
  onSaveReading: () -> Unit,
  onRequestSaveLocalTheme: () -> Unit,
  onExportPdf: () -> Unit,
  onSharePdf: () -> Unit,
  onOpenRitualsGuide: () -> Unit,
) {
  val toneColor = natureColor(interpretation.verdictTone)

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, toneColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "LECTURE DU SOMA • ${interpretation.taskinUsed.title.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = toneColor,
          )
          Text(
            text = interpretation.verdictTitle,
            style = MaterialTheme.typography.headlineSmall,
          )
        }
        Surface(
          color = toneColor.copy(alpha = 0.16f),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(
            text = "${interpretation.harmonyScore}%",
            style = MaterialTheme.typography.titleLarge,
            color = toneColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      LinearProgressIndicator(
        progress = { interpretation.harmonyScore / 100f },
        color = toneColor,
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(999.dp)),
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(TaskinType.entries, key = { "interp_${it.name}" }) { taskin ->
          val shortLabel = "${taskin.number}. ${taskin.title.substringAfter(". ").substringBefore(" (")}"
          FilterChip(
            selected = activeTaskin == taskin,
            onClick = { onSelectTaskin(taskin) },
            label = { Text(shortLabel) },
          )
        }
      }

      InterpretationSection("1. Vous-même (Maison 1)", interpretation.consultantAnalysis)
      InterpretationSection("2. Votre question (Maison ${interpretation.questionHouse})", interpretation.questionHouseAnalysis)
      InterpretationSection("3. Lien entre vous et votre question", interpretation.unionM1MqNote)
      InterpretationSection("4. Entente des maisons & des éléments", interpretation.aspectAndAffinityNote)
      InterpretationSection("5. Tête et Pieds du Juge (Maison 15)", interpretation.headFootDiagnosis)

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "6. D'où vient la réponse (Voie du Point)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = interpretation.wayOfPoint.tracedPath.joinToString(" → "),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = interpretation.wayOfPoint.explanation,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        val mizan = interpretation.mizanReport
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "7. Équilibre du tirage (Mizan)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Total des 4 Mères : ${mizan.totalMothersPoints} pts • Juge M15 : ${mizan.judgePoints} pts (${if (mizan.isParityValid) "Total pair vérifié ✓" else "Anomalie"})",
            style = MaterialTheme.typography.labelLarge,
          )
          Text(
            text = "Équilibre des quarts (Thème au repos / Quartets) :\n" +
              "• M1–M4 : ${mizan.quartet1Points} pts (Repos : 24 pts)\n" +
              "• M5–M8 : ${mizan.quartet2Points} pts (Repos : 24 pts)\n" +
              "• M9–M12 : ${mizan.quartet3Points} pts (Repos : 24 pts)\n" +
              "• M13–M16 : ${mizan.quartet4Points} pts (Repos : 24 pts)",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = mizan.rhythmSummary,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      InterpretationSection("8. Place des figures selon la méthode choisie", interpretation.taskinDisplacementNote)
      InterpretationSection("9. Vérification de sincérité du tirage", interpretation.sidqReport.summary)
      InterpretationSection(
        "10. Les 4 regards sur la Maison ${interpretation.questionHouse}",
        "• Ce que l'on voit (Feu / Nazar) : ${interpretation.nazarNutqReport.nazar.traditionalName}\n" +
          "• Ce que l'on dit (Air / Nutq) : ${interpretation.nazarNutqReport.nutq.traditionalName}\n" +
          "• Ce qui unit (Eau / Ittisal) : ${interpretation.nazarNutqReport.ittisal.traditionalName}\n" +
          "• Ce qui conclut ou sépare (Terre / Infisal) : ${interpretation.nazarNutqReport.infisal.traditionalName}",
      )
      InterpretationSection("11. Forces pures & Face Cachée du thème", "${interpretation.fourEssencesReport.summary}\n• ${interpretation.batinSummary}")
      InterpretationSection("12. Estimation du temps et du rythme", interpretation.muddaEstimation)
      InterpretationSection("13. Témoins, Juge (M15) et Mot final (M16)", interpretation.witnessesAndJudgeSynthesis)

      HorizontalDivider()

      Text(text = "14. Répétitions entre maisons (Passations)", style = MaterialTheme.typography.titleMedium)
      interpretation.passationsInsights.forEach { line ->
        Text(
          text = "• $line",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      InterpretationSection("15. Élément dominant du tirage", interpretation.elementalBalanceNote)
      InterpretationSection("16. Conseil pratique", interpretation.traditionalAdvice)

      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = interpretation.recommendedSacrifice,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
          )
          OutlinedButton(
            onClick = onOpenRitualsGuide,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("studio_open_rituals_button"),
          ) {
            Text("Rituels & Invocations Propitiatoires")
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onSharePdf,
          enabled = !isExportingPdf,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("share_pdf_button"),
        ) {
          if (isExportingPdf) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
          } else {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Partager PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        OutlinedButton(
          onClick = onExportPdf,
          enabled = !isExportingPdf,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("export_pdf_button"),
        ) {
          Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Enregistrer PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      OutlinedButton(
        onClick = onRequestSaveLocalTheme,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("save_local_theme_button"),
      ) {
        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(
          text = if (activeThemeName.isBlank()) "Sauvegarder en Local & Notes" else "Enregistrer copie locale",
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      OutlinedButton(
        onClick = onSaveReading,
        enabled = !isSaving,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("save_reading_button"),
      ) {
        if (isSaving) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 2.dp,
          )
        } else {
          Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
          Spacer(modifier = Modifier.size(8.dp))
          Text("Enregistrer sur Firestore avec Notes")
        }
      }
    }
  }
}

@Composable
private fun InterpretationSection(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(text = body, style = MaterialTheme.typography.bodyLarge)
  }
}
