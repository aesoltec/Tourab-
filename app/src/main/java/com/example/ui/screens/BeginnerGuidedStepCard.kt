package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.BeginnerGuidedCurriculum
import com.example.domain.BeginnerGuidedStep
import com.example.domain.FigureSpiritRealm
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticFigure
import com.example.ui.components.ElementPill
import com.example.ui.components.FourRowDotBuilder
import com.example.ui.components.GenderPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.StandardNaturePill
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor

@Composable
internal fun GuidedStepDetailCard(
  step: BeginnerGuidedStep,
  figuresCatalog: List<GeomancyFigure>,
  isCompleted: Boolean,
  hasPrev: Boolean,
  hasNext: Boolean,
  onMarkCompleted: (String) -> Unit,
  onPrevStep: () -> Unit,
  onNextStep: () -> Unit,
) {
  var sandboxRows by remember(step.stepNumber) { mutableStateOf(listOf(1, 2, 1, 2)) }
  var checkOption by remember(step.stepNumber) { mutableIntStateOf(-1) }
  var checkValidated by remember(step.stepNumber) { mutableStateOf(false) }

  val (resolvedStd, resolvedCatalog) = remember(sandboxRows, figuresCatalog) {
    BeginnerGuidedCurriculum.resolveFigureFromRows(sandboxRows, figuresCatalog)
  }
  val targetReached = resolvedStd.binaryCode == step.practiceTargetBinary

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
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
            text = "ÉTAPE ${step.stepNumber} / 5",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(text = step.title, style = MaterialTheme.typography.headlineSmall)
          Text(
            text = step.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (isCompleted) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Étape validée",
            tint = FavorableColor,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = step.keyRule,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Medium,
          modifier = Modifier.padding(12.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        step.bulletPoints.forEach { bullet ->
          Text(text = "• $bullet", style = MaterialTheme.typography.bodyMedium)
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(step.exampleBinaries) { _, code ->
          val fig = GeomanticFigure.fromBinaryCode(code)
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              GeomancyFigureGlyph(rows = fig.rows, width = 32.dp, height = 48.dp, showElementGuides = true)
              Text(fig.traditionalName, style = MaterialTheme.typography.labelLarge)
              Text("${fig.rows.joinToString("-")} (${fig.rows.sum()} pts)", style = MaterialTheme.typography.labelSmall)
            }
          }
        }
      }

      HorizontalDivider()

      Text(
        text = "Exercice Tactile de l'Étape",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(text = step.practiceInstruction, style = MaterialTheme.typography.bodyMedium)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(
            if (targetReached) FavorableColor.copy(alpha = 0.14f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          )
          .border(
            1.dp,
            if (targetReached) FavorableColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            RoundedCornerShape(16.dp),
          )
          .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GeomancyFigureGlyph(
          rows = resolvedStd.rows,
          width = 48.dp,
          height = 72.dp,
          dotColor = if (targetReached) FavorableColor else MaterialTheme.colorScheme.primary,
          showElementGuides = true,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "${resolvedStd.traditionalName} (${resolvedStd.binaryCode})",
            style = MaterialTheme.typography.titleMedium,
            color = if (targetReached) FavorableColor else MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = resolvedCatalog?.bamanankanAliases ?: resolvedStd.classicalName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ElementPill(element = resolvedStd.element)
            StandardNaturePill(nature = resolvedStd.nature)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GenderPill(gender = resolvedStd.gender)
            SpiritRealmPill(spiritRealm = resolvedStd.spiritRealm)
          }
          Text(
            text = if (targetReached) {
              "Bravo ! Figure cible formée : ${resolvedStd.traditionalName}."
            } else if (resolvedStd.spiritRealm == FigureSpiritRealm.HUMAINE) {
              "Somme paire (${resolvedStd.rows.sum()} pts) : Humaine (apte en M15)."
            } else {
              "Somme impaire (${resolvedStd.rows.sum()} pts) : Djinn (hors M15)."
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (targetReached) FavorableColor else MaterialTheme.colorScheme.secondary,
          )
        }
      }

      FourRowDotBuilder(
        rows = sandboxRows,
        onToggleRow = { idx ->
          val updated = sandboxRows.mapIndexed { i, v -> if (i == idx) if (v == 1) 2 else 1 else v }
          sandboxRows = updated
          val builtCode = updated.joinToString("")
          if (builtCode == step.practiceTargetBinary) {
            onMarkCompleted(builtCode)
          }
        },
      )

      HorizontalDivider()

      Text(text = "Mini-Vérification", style = MaterialTheme.typography.titleMedium)
      Text(text = step.checkPrompt, style = MaterialTheme.typography.bodyLarge)
      step.checkOptions.forEachIndexed { idx, opt ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable {
              checkOption = idx
              checkValidated = true
              if (idx == step.checkCorrectIndex) {
                onMarkCompleted(step.practiceTargetBinary)
              }
            }
            .padding(vertical = 4.dp)
            .testTag("step_check_option_$idx"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RadioButton(
            selected = checkOption == idx,
            onClick = {
              checkOption = idx
              checkValidated = true
              if (idx == step.checkCorrectIndex) {
                onMarkCompleted(step.practiceTargetBinary)
              }
            },
          )
          Text(text = opt, style = MaterialTheme.typography.bodyMedium)
        }
      }

      if (checkValidated) {
        val isCorrect = checkOption == step.checkCorrectIndex
        Surface(
          color = (if (isCorrect) FavorableColor else DefavorableColor).copy(alpha = 0.14f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = step.checkExplanation,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (hasPrev) {
          OutlinedButton(
            onClick = onPrevStep,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("beginner_prev_step_button"),
          ) {
            Text("← Précédent")
          }
        }
        Button(
          onClick = onNextStep,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("beginner_next_step_button"),
        ) {
          Text(if (hasNext) "Étape suivante" else "Lancer Quiz 16 Figures")
          Spacer(modifier = Modifier.size(6.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}
