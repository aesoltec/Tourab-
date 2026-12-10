package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.SakiraEngine
import com.example.domain.SakiraFocusCategory

@Composable
fun SakiraCalculatorPanel(
  chart: GeomancyChart,
  figuresByBinary: Map<String, GeomancyFigure>,
  hasActiveStudioChart: Boolean,
  onRandomizeMothers: () -> Unit,
  onLoadFromStudio: () -> Unit,
) {
  val report = remember(chart, figuresByBinary) {
    SakiraEngine.compute(chart, figuresByBinary)
  }

  var selectedCategory by remember { mutableStateOf(SakiraFocusCategory.ALL_TEN) }
  var selectedMoyenneIndex by remember { mutableIntStateOf(0) }
  var customPairMode by remember { mutableStateOf(true) }
  var customHouses by remember { mutableStateOf(listOf(11, 15)) }

  val customLimit = if (customPairMode) 2 else 4
  val customResult = remember(customHouses, chart, figuresByBinary) {
    SakiraEngine.computeCustomSelection(customHouses, chart, figuresByBinary)
  }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    // 1. Hero Header (Corpus pp. 582-583)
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
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.primaryContainer,
              ),
            ),
          )
          .padding(16.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "CORPUS OUEST-AFRICAIN • PAGES 582–583",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Calculateur Sakira Majeure & Moyenne",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = "Seules 10 maisons (I, III, VII, VIII, IX, X, XI, XII, XIV, XV) se prêtent à la Sakira : par paires (deux par deux) pour la Sakira Majeure, ou par groupes de quatre pour la Sakira Moyenne (dont la Foroba Sakira).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onRandomizeMothers,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("sakira_randomize_btn"),
            ) {
              Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text("Nouveau tirage", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (hasActiveStudioChart) {
              OutlinedButton(
                onClick = onLoadFromStudio,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("sakira_load_studio_btn"),
              ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Thème actif", maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }
        }
      }
    }

    // 2. Les 10 Maisons éligibles & Pointeur Katina
    SakiraEligibleHousesGrid(
      chart = chart,
      report = report,
      selectedCategory = selectedCategory,
      onSelectCategory = { selectedCategory = it },
    )

    // 3. Sakira Majeure (« Le signe qui ne ment jamais »)
    SakiraMajeureSection(report = report)

    // 4. Sakira Moyenne (3 Groupes de 4 Maisons)
    SakiraMoyenneSection(
      groups = report.moyenneGroups,
      selectedIndex = selectedMoyenneIndex,
      onSelectGroup = { selectedMoyenneIndex = it },
    )

    // 5. Atelier Libre (2 ou 4 maisons parmi les 10)
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
        .testTag("sakira_custom_workshop_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Atelier Libre Sakira (Choix des Maisons)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Sélectionnez $customLimit maisons parmi les 10 éligibles pour calculer une combinaison personnalisée.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = customPairMode,
            onClick = {
              customPairMode = true
              customHouses = listOf(11, 15)
            },
            label = { Text("Paire Majeure (2)") },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("sakira_custom_pair_mode"),
          )
          FilterChip(
            selected = !customPairMode,
            onClick = {
              customPairMode = false
              customHouses = listOf(11, 15, 3, 7)
            },
            label = { Text("Groupe Moyenne (4)") },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("sakira_custom_quartet_mode"),
          )
        }

        SakiraEngine.ELIGIBLE_HOUSES.chunked(5).forEach { rowHouses ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            rowHouses.forEach { house ->
              val isPicked = house in customHouses
              val fig = chart.housesFigures.getValue(house)
              val chipBg by animateColorAsState(
                targetValue = if (isPicked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                animationSpec = tween(200),
                label = "sakira_pick_bg_$house",
              )
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = chipBg,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .border(
                    width = if (isPicked) 1.5.dp else 1.dp,
                    color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(10.dp),
                  )
                  .clickable {
                    customHouses = if (isPicked) {
                      customHouses - house
                    } else if (customHouses.size < customLimit) {
                      customHouses + house
                    } else {
                      customHouses.drop(1) + house
                    }
                  }
                  .testTag("sakira_custom_house_$house"),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = SakiraEngine.roman(house),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = fig.traditionalName,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        if (customResult != null) {
          AnimatedContent(
            targetState = customResult,
            transitionSpec = {
              (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(180))
            },
            label = "sakira_custom_result_anim",
          ) { res ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                GeomancyFigureGlyph(rows = res.resultFigure.rows, width = 32.dp, height = 46.dp, animateDots = true)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    text = res.validationMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                  Text(
                    text = res.intermediateNote,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(text = res.prescribedSaraka, style = MaterialTheme.typography.bodySmall)
                }
              }
            }
          }
        } else {
          Text(
            text = "Choisissez encore ${customLimit - customHouses.size} maison(s) pour voir le résultat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }
  }
}
