package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.BeginnerGuidedCurriculum
import com.example.domain.BeginnerGuidedStep
import com.example.domain.GeomancyFigure
import com.example.ui.components.FigureRecognitionQuizCard
import com.example.ui.components.SandDrawingExerciseCard
import com.example.ui.theme.FavorableColor

@Composable
fun BeginnerGuidedScreen(
  figures: List<GeomancyFigure>,
  initialModeIndex: Int = 0,
  onCastMothersInStudio: ((List<GeomancyFigure>) -> Unit)? = null,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var activeModeIndex by rememberSaveable(initialModeIndex) {
    mutableIntStateOf(initialModeIndex.coerceIn(0, 2))
  }
  var currentStepIndex by rememberSaveable { mutableIntStateOf(0) }
  var completedSteps by remember { mutableStateOf<Set<Int>>(emptySet()) }
  var masteredBinaries by remember { mutableStateOf<Set<String>>(emptySet()) }

  val steps = BeginnerGuidedCurriculum.steps
  val safeStepIndex = currentStepIndex.coerceIn(0, steps.lastIndex)
  val currentStep = steps[safeStepIndex]

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("beginner_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Retour à l'Académie",
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Apprentissage Guidé Débutant",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Étapes validées : ${completedSteps.size}/${steps.size} • Figures reconnues : ${masteredBinaries.size}/16",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }

        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = activeModeIndex == 0,
              onClick = { activeModeIndex = 0 },
              leadingIcon = { Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
              label = { Text("Parcours Guidé (5 étapes)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("beginner_tab_steps"),
            )
          }
          item {
            FilterChip(
              selected = activeModeIndex == 1,
              onClick = { activeModeIndex = 1 },
              leadingIcon = { Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) },
              label = { Text("Quiz 16 Figures", maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("beginner_tab_quiz"),
            )
          }
          item {
            FilterChip(
              selected = activeModeIndex == 2,
              onClick = { activeModeIndex = 2 },
              leadingIcon = { Icon(Icons.Filled.Gesture, contentDescription = null, modifier = Modifier.size(16.dp)) },
              label = { Text("Exercice Sable (4 Mères)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("beginner_tab_sand_exercise"),
            )
          }
        }
      }
    }

    when (activeModeIndex) {
      0 -> {
        item {
          StepProgressHeader(
            steps = steps,
            currentStepIndex = safeStepIndex,
            completedSteps = completedSteps,
            onSelectStep = { currentStepIndex = it },
          )
        }
        item {
          GuidedStepDetailCard(
            step = currentStep,
            figuresCatalog = figures,
            isCompleted = currentStep.stepNumber in completedSteps,
            hasPrev = safeStepIndex > 0,
            hasNext = safeStepIndex < steps.lastIndex,
            onMarkCompleted = { binaryBuilt ->
              completedSteps = completedSteps + currentStep.stepNumber
              masteredBinaries = masteredBinaries + binaryBuilt
            },
            onPrevStep = { if (safeStepIndex > 0) currentStepIndex-- },
            onNextStep = {
              completedSteps = completedSteps + currentStep.stepNumber
              if (safeStepIndex < steps.lastIndex) {
                currentStepIndex++
              } else {
                activeModeIndex = 1
              }
            },
          )
        }
      }
      1 -> {
        item {
          FigureRecognitionQuizCard(
            figuresCatalog = figures,
            masteredBinaries = masteredBinaries,
            onFigureMastered = { binary -> masteredBinaries = masteredBinaries + binary },
          )
        }
      }
      else -> {
        item {
          SandDrawingExerciseCard(
            figures = figures,
            onCompleteWithMothers = onCastMothersInStudio?.let { castCallback ->
              { mothers, _ ->
                castCallback(mothers)
                onBack()
              }
            },
            actionLabel = "Ouvrir dans l'Atelier",
          )
        }
      }
    }
  }
}

@Composable
private fun StepProgressHeader(
  steps: List<BeginnerGuidedStep>,
  currentStepIndex: Int,
  completedSteps: Set<Int>,
  onSelectStep: (Int) -> Unit,
) {
  val fraction = ((currentStepIndex + 1).toFloat() / steps.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    LinearProgressIndicator(
      progress = { fraction },
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(999.dp)),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      itemsIndexed(steps) { idx, step ->
        val selected = idx == currentStepIndex
        val done = step.stepNumber in completedSteps
        Surface(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelectStep(idx) }
            .border(
              width = if (selected) 2.dp else 1.dp,
              color = when {
                selected -> MaterialTheme.colorScheme.primary
                done -> FavorableColor.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
              },
              shape = RoundedCornerShape(12.dp),
            )
            .testTag("beginner_step_chip_${step.stepNumber}"),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (done) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Étape complétée",
                tint = FavorableColor,
                modifier = Modifier.size(16.dp),
              )
            }
            Text(
              text = "Étape ${step.stepNumber}",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
