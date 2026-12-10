package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.ShaklaSynthesisEngine
import com.example.ui.components.ManbaHouseElementsPanel
import com.example.ui.components.SakiraCalculatorPanel
import com.example.ui.components.SaveDestination
import com.example.ui.components.SaveThemeWithNotesDialog
import com.example.ui.components.ShaklaDaughtersDerivationCard
import com.example.ui.components.ShaklaFinalCalculationCard
import com.example.ui.components.ShaklaInterpretationCard
import com.example.ui.components.ShaklaMothersEditorCard

@Composable
fun ShaklaStudioScreen(
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  activeChart: GeomancyChart?,
  onApplyMothersToStudio: (List<GeomancyFigure>) -> Unit,
  onSaveShaklaTheme: (
    mothers: List<GeomancyFigure>,
    question: String,
    questionHouse: Int,
    title: String,
    notes: String,
    destination: SaveDestination,
  ) -> Unit,
  onExportShaklaPdf: (
    mothers: List<GeomancyFigure>,
    title: String,
    question: String,
    questionHouse: Int,
  ) -> Unit,
  onShareShaklaPdf: (
    mothers: List<GeomancyFigure>,
    title: String,
    question: String,
    questionHouse: Int,
  ) -> Unit,
) {
  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }
  val housesByNumber = remember(houses) { houses.associateBy { it.number } }

  var subTab by rememberSaveable { mutableIntStateOf(0) }
  var showSaveDialog by remember { mutableStateOf(false) }
  var motherBinaries by rememberSaveable {
    mutableStateOf(listOf("1121", "1222", "2111", "2212"))
  }
  var selectedFocusKey by rememberSaveable { mutableStateOf("FINAL_F") }

  val mothers = remember(motherBinaries, byBinary) {
    if (byBinary.size < 16) emptyList()
    else motherBinaries.map { code -> byBinary[code] ?: byBinary.values.first() }
  }

  val chart = remember(mothers, byBinary) {
    if (mothers.size == 4 && byBinary.size >= 16) {
      GeomancyEngine.castChartFromMothers(mothers, byBinary)
    } else {
      null
    }
  }

  val fourEssences = remember(chart, byBinary) {
    if (chart != null && byBinary.size >= 16) {
      GeomancyEngine.computeFourEssences(chart, byBinary)
    } else {
      null
    }
  }

  val synthesis = remember(chart, fourEssences, byBinary) {
    if (chart != null && fourEssences != null && byBinary.size >= 16) {
      ShaklaSynthesisEngine.compute(chart, byBinary, fourEssences)
    } else {
      null
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    TabRow(selectedTabIndex = subTab) {
      Tab(
        selected = subTab == 0,
        onClick = { subTab = 0 },
        icon = { Icon(Icons.Filled.Calculate, contentDescription = null) },
        text = { Text("Shaklas & F", maxLines = 1) },
        modifier = Modifier.testTag("shakla_tab_calculator"),
      )
      Tab(
        selected = subTab == 1,
        onClick = { subTab = 1 },
        icon = { Icon(Icons.Filled.Verified, contentDescription = null) },
        text = { Text("16 Maisons", maxLines = 1) },
        modifier = Modifier.testTag("shakla_tab_houses_verify"),
      )
      Tab(
        selected = subTab == 2,
        onClick = { subTab = 2 },
        icon = { Icon(Icons.Filled.Stars, contentDescription = null) },
        text = { Text("Sakira (p.582)", maxLines = 1) },
        modifier = Modifier.testTag("shakla_tab_sakira"),
      )
    }

    if (chart == null || fourEssences == null || synthesis == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
      ) {
        Text(
          text = "Chargement du référentiel des 16 figures…",
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      return@Column
    }

    AnimatedContent(
      targetState = subTab,
      transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
      label = "shakla_subtab_transition",
    ) { activeTab ->
      when (activeTab) {
        0 -> LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp)),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  Brush.linearGradient(
                    listOf(
                      MaterialTheme.colorScheme.primaryContainer,
                      MaterialTheme.colorScheme.secondaryContainer,
                    ),
                  ),
                )
                .padding(16.dp),
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "MOTEUR TRADITIONNEL DES SHAKLAS",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Calcul des Filles (Banāt) & Figure Finale (F)",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "Composez les 4 Mères pour dériver les 4 Filles (M5–M8), les Nièces (M9–M12), les Témoins (M13–M14), le Juge (M15) et la Figure Finale (F).",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
              }
            }
          }
        }

        item {
          ShaklaMothersEditorCard(
            mothers = mothers,
            allFigures = figures,
            hasActiveStudioChart = activeChart != null,
            onToggleDot = { mIdx, rIdx ->
              val currentRows = mothers[mIdx].rows.toMutableList()
              currentRows[rIdx] = if (currentRows[rIdx] == 1) 2 else 1
              val newCode = GeomancyEngine.binaryFromRows(currentRows)
              motherBinaries = motherBinaries.mapIndexed { idx, old -> if (idx == mIdx) newCode else old }
            },
            onPickMotherFigure = { mIdx, fig ->
              motherBinaries = motherBinaries.mapIndexed { idx, old -> if (idx == mIdx) fig.binaryCode else old }
            },
            onRandomize = {
              val randomMothers = GeomancyEngine.generateRandomMothers(figures)
              if (randomMothers.size == 4) {
                motherBinaries = randomMothers.map { it.binaryCode }
              }
            },
            onLoadFromStudio = {
              val studioMothers = activeChart?.mothers
              if (studioMothers != null && studioMothers.size == 4) {
                motherBinaries = studioMothers.map { it.binaryCode }
              }
            },
            onApplyToStudio = {
              onApplyMothersToStudio(mothers)
            },
          )
        }

        item {
          ShaklaDaughtersDerivationCard(
            chart = chart,
            selectedFocusKey = selectedFocusKey,
            onSelectHouseFocus = { daughterHouse ->
              selectedFocusKey = "M$daughterHouse"
            },
          )
        }

        item {
          ShaklaFinalCalculationCard(
            chart = chart,
            fourEssences = fourEssences,
            synthesis = synthesis,
            selectedFocusKey = selectedFocusKey,
            onSelectFocus = { key, _, _ ->
              selectedFocusKey = key
            },
          )
        }

        item {
          val quickPicks = listOf(
            "FINAL_F" to "Figure Finale (F)",
            "PORTRAIT" to "Portrait Ṣifāt",
            "M5" to "Fille 1 (M5)",
            "M6" to "Fille 2 (M6)",
            "M7" to "Fille 3 (M7)",
            "M8" to "Fille 4 (M8)",
            "M15" to "Juge (M15)",
            "ESSENCES" to "4 Essences",
            "AWTAD" to "Awtād",
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(quickPicks, key = { it.first }) { (key, label) ->
              FilterChip(
                selected = selectedFocusKey == key,
                onClick = { selectedFocusKey = key },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("shakla_focus_chip_$key"),
                label = { Text(label) },
              )
            }
          }
        }

        item {
          val (focusLabel, focusFigure, houseContext) = resolveFocusTarget(
            focusKey = selectedFocusKey,
            chart = chart,
            fourEssences = fourEssences,
            synthesis = synthesis,
          )
          ShaklaInterpretationCard(
            focusLabel = focusLabel,
            figure = focusFigure,
            houseContext = houseContext,
            figuresByBinary = byBinary,
            housesByNumber = housesByNumber,
            synthesis = synthesis,
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val finalF = synthesis.cascadeFinal16
            val pdfTitle = "Shakla F : ${finalF.traditionalName} (Juge ${chart.judge.traditionalName})"
            val pdfQuestion = "Calcul Shakla F (${finalF.traditionalName})"
            Button(
              onClick = { onShareShaklaPdf(mothers, pdfTitle, pdfQuestion, 15) },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("shakla_share_pdf_button"),
            ) {
              Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text("Partager PDF")
            }
            OutlinedButton(
              onClick = { onExportShaklaPdf(mothers, pdfTitle, pdfQuestion, 15) },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("shakla_export_pdf_button"),
            ) {
              Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text("Enregistrer PDF")
            }
          }
        }

        item {
          Button(
            onClick = { showSaveDialog = true },
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("shakla_save_with_notes_button"),
          ) {
            Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
            Text(
              text = "Enregistrer ce thème (Local / Firestore) avec Notes",
              modifier = Modifier.padding(start = 8.dp),
            )
          }
        }
      }

        1 -> LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            ManbaHouseElementsPanel(
              figures = figures,
              houses = houses,
              activeChart = chart,
            )
          }
        }

        else -> LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            SakiraCalculatorPanel(
              chart = chart,
              figuresByBinary = byBinary,
              hasActiveStudioChart = activeChart != null,
              onRandomizeMothers = {
                val randomMothers = GeomancyEngine.generateRandomMothers(figures)
                if (randomMothers.size == 4) {
                  motherBinaries = randomMothers.map { it.binaryCode }
                }
              },
              onLoadFromStudio = {
                val studioMothers = activeChart?.mothers
                if (studioMothers != null && studioMothers.size == 4) {
                  motherBinaries = studioMothers.map { it.binaryCode }
                }
              },
            )
          }
          item {
            val sakiraTitle = "Rapport Sakira & Thème (Juge ${chart.judge.traditionalName})"
            val sakiraQuestion = "Consultation Sakira Majeure & Moyenne"
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { onShareShaklaPdf(mothers, sakiraTitle, sakiraQuestion, 15) },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("sakira_share_pdf_button"),
              ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Partager PDF")
              }
              OutlinedButton(
                onClick = { onExportShaklaPdf(mothers, sakiraTitle, sakiraQuestion, 15) },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("sakira_export_pdf_button"),
              ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Enregistrer PDF")
              }
            }
          }
        }
      }
    }
  }

  if (showSaveDialog && chart != null && synthesis != null) {
    val finalF = synthesis.cascadeFinal16
    val defaultSnippet = "Figure Finale (F) = ${finalF.traditionalName} (${finalF.binaryCode}) • " +
      "Juge M15 = ${chart.judge.traditionalName} • Portrait Ṣifāt = ${synthesis.dominantOpenElementPortrait.traditionalName}"
    SaveThemeWithNotesDialog(
      defaultTitle = "Shakla F : ${finalF.traditionalName} (Juge ${chart.judge.traditionalName})",
      suggestedInterpretationSnippet = defaultSnippet,
      onDismiss = { showSaveDialog = false },
      onConfirm = { chosenTitle, notes, dest ->
        onSaveShaklaTheme(
          mothers,
          "Calcul Shakla F (${finalF.traditionalName})",
          12,
          chosenTitle,
          notes,
          dest,
        )
        showSaveDialog = false
      },
    )
  }
}

private fun resolveFocusTarget(
  focusKey: String,
  chart: GeomancyChart,
  fourEssences: com.example.domain.FourEssencesReport,
  synthesis: com.example.domain.ShaklaSynthesisReport,
): Triple<String, GeomancyFigure, Int?> {
  if (focusKey.startsWith("M")) {
    val houseNum = focusKey.removePrefix("M").toIntOrNull()
    if (houseNum != null && houseNum in 1..16) {
      val fig = chart.housesFigures.getValue(houseNum)
      val title = when (houseNum) {
        in 5..8 -> "Fille ${houseNum - 4} (M$houseNum)"
        15 -> "Juge (M15)"
        16 -> "Sentence (M16)"
        else -> "Maison M$houseNum"
      }
      return Triple(title, fig, houseNum)
    }
  }
  return when (focusKey) {
    "PORTRAIT" -> Triple("Portrait Éléments Ouverts (Ṣifat al-Maṭlūb)", synthesis.dominantOpenElementPortrait, null)
    "ESSENCES" -> Triple("Synthèse des 4 Essences Pures", synthesis.fourEssencesSynthesis, null)
    "AWTAD" -> Triple("Awtād (M1⊕M4⊕M7⊕M10)", synthesis.awtad, null)
    "AQIBA" -> Triple("ʿĀqibat al-Raml", synthesis.aqibatAlRaml, null)
    "NAR" -> Triple("Nār an-Nār (Feu Pur)", fourEssences.narAlNar, null)
    "HAWA" -> Triple("Hawāʾ al-Hawāʾ (Air Pur)", fourEssences.hawaAlHawa, null)
    "MA" -> Triple("Māʾ al-Māʾ (Eau Pure)", fourEssences.maAlMa, null)
    "TURAB" -> Triple("Turāb at-Turāb (Terre Pure)", fourEssences.turabAlTurab, null)
    "mxAB1" -> Triple("Branche Feu mxAB1 (M1·M5·M9·M13)", synthesis.feuBranch.mxAB, null)
    "mxAB2" -> Triple("Branche Air mxAB2 (M2·M6·M10·M14)", synthesis.airBranch.mxAB, null)
    "mxAB3" -> Triple("Branche Eau mxAB3 (M3·M7·M11·M15)", synthesis.eauBranch.mxAB, null)
    "mxAB4" -> Triple("Branche Terre mxAB4 (M4·M8·M12·M16)", synthesis.terreBranch.mxAB, null)
    "mxc1" -> Triple("mxc1 (Feu ⊕ Air)", synthesis.mxc1, null)
    "mxc2" -> Triple("mxc2 (Eau ⊕ Terre)", synthesis.mxc2, null)
    else -> Triple("Figure Finale F (Cascade M1–M16 = M16)", synthesis.cascadeFinal16, 16)
  }
}
