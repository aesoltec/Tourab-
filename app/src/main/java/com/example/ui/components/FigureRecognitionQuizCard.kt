package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.FigureQuizMode
import com.example.domain.FigureQuizQuestion
import com.example.domain.FigureRecognitionQuizEngine
import com.example.domain.GeomancyFigure
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor

@Composable
fun FigureRecognitionQuizCard(
  figuresCatalog: List<GeomancyFigure>,
  masteredBinaries: Set<String>,
  onFigureMastered: (String) -> Unit,
  onQuizRoundCompleted: (score: Int, total: Int) -> Unit = { _, _ -> },
) {
  var selectedMode by remember { mutableStateOf(FigureQuizMode.MIXED) }
  var roundSize by remember { mutableIntStateOf(16) }
  var roundSeed by remember { mutableIntStateOf(1) }
  var currentIndex by remember { mutableIntStateOf(0) }
  var selectedOption by remember { mutableIntStateOf(-1) }
  var builtRows by remember { mutableStateOf(listOf(1, 1, 1, 1)) }
  var checked by remember { mutableStateOf(false) }
  var lastAnswerCorrect by remember { mutableStateOf(false) }
  var showHint by remember { mutableStateOf(false) }
  var score by remember { mutableIntStateOf(0) }
  var streak by remember { mutableIntStateOf(0) }
  var missedBinaries by remember { mutableStateOf<Set<String>>(emptySet()) }
  var finished by remember { mutableStateOf(false) }

  val questions = remember(selectedMode, roundSize, roundSeed, figuresCatalog) {
    FigureRecognitionQuizEngine.generateRound(
      mode = selectedMode,
      questionCount = roundSize,
      figuresCatalog = figuresCatalog,
      seed = roundSeed.toLong() * 31L + selectedMode.ordinal * 7L + roundSize,
    )
  }

  fun restartRound(newMode: FigureQuizMode = selectedMode, newSize: Int = roundSize) {
    selectedMode = newMode
    roundSize = newSize
    roundSeed++
    currentIndex = 0
    selectedOption = -1
    builtRows = listOf(1, 1, 1, 1)
    checked = false
    lastAnswerCorrect = false
    showHint = false
    score = 0
    streak = 0
    missedBinaries = emptySet()
    finished = false
  }

  val current: FigureQuizQuestion? = questions.getOrNull(currentIndex)
  val total = questions.size.coerceAtLeast(1)

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Mode d'épreuve & longueur de série",
          style = MaterialTheme.typography.titleMedium,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(FigureQuizMode.entries) { mode ->
            FilterChip(
              selected = selectedMode == mode,
              onClick = { restartRound(newMode = mode) },
              label = { Text(mode.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("quiz_mode_${mode.name.lowercase()}"),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterChip(
            selected = roundSize == 8,
            onClick = { restartRound(newSize = 8) },
            label = { Text("Série rapide (8)") },
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
          FilterChip(
            selected = roundSize == 16,
            onClick = { restartRound(newSize = 16) },
            label = { Text("Défi complet (16)") },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("quiz_size_16"),
          )
          Spacer(modifier = Modifier.weight(1f))
          OutlinedButton(
            onClick = { restartRound() },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("quiz_restart_button"),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Nouvelle série", modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    if (finished || current == null) {
      QuizSummaryCard(
        score = score,
        total = total,
        masteredBinaries = masteredBinaries,
        missedBinaries = missedBinaries,
        onRestartFull = { restartRound(newSize = 16) },
      )
    } else {
      val progressFraction = ((currentIndex + if (checked) 1 else 0).toFloat() / total.toFloat()).coerceIn(0f, 1f)
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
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
            Text(
              text = "Question ${currentIndex + 1} / $total",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Score : $score • Série : $streak • Maîtrisées : ${masteredBinaries.size}/16",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
          LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(999.dp)),
          )

          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = current.mode.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }

          Text(text = current.prompt, style = MaterialTheme.typography.titleMedium)

          if (current.mode == FigureQuizMode.GLYPH_TO_NAME ||
            current.mode == FigureQuizMode.ATTRIBUTES_M15 ||
            current.mode == FigureQuizMode.MEANING_AND_SYMBOLS
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(vertical = 16.dp),
              contentAlignment = Alignment.Center,
            ) {
              GeomancyFigureGlyph(
                rows = current.rows,
                width = 56.dp,
                height = 84.dp,
                showElementGuides = true,
              )
            }
          }

          if (current.mode == FigureQuizMode.TRACE_TACTILE) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(
                rows = builtRows,
                width = 48.dp,
                height = 72.dp,
                dotColor = MaterialTheme.colorScheme.primary,
                showElementGuides = true,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Votre tracé : ${builtRows.joinToString("-")}",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Total : ${builtRows.sum()} points — réglez les 4 étages puis validez.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            FourRowDotBuilder(
              rows = builtRows,
              enabled = !checked,
              onToggleRow = { rowIdx ->
                builtRows = builtRows.mapIndexed { idx, value ->
                  if (idx == rowIdx) if (value == 1) 2 else 1 else value
                }
              },
            )
          } else if (current.mode == FigureQuizMode.NAME_TO_GLYPH) {
            GlyphOptionsGrid(
              question = current,
              selectedOption = selectedOption,
              checked = checked,
              onSelectOption = { idx -> if (!checked) selectedOption = idx },
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              current.options.forEachIndexed { idx, option ->
                val isSelected = selectedOption == idx
                val isRight = idx == current.correctIndex
                val borderTint = when {
                  checked && isRight -> FavorableColor
                  checked && isSelected && !isRight -> DefavorableColor
                  isSelected -> MaterialTheme.colorScheme.primary
                  else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                }
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !checked) { selectedOption = idx }
                    .border(if (isSelected || (checked && isRight)) 2.dp else 1.dp, borderTint, RoundedCornerShape(14.dp))
                    .testTag("quiz_option_$idx"),
                  color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                ) {
                  Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(text = option.label, style = MaterialTheme.typography.titleSmall)
                    if (option.subLabel.isNotBlank()) {
                      Text(
                        text = option.subLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }

          if (!checked) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TextButton(
                onClick = { showHint = !showHint },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(if (showHint) "Masquer l'indice" else "Afficher un indice")
              }
              Button(
                onClick = {
                  val isCorrect = if (current.mode == FigureQuizMode.TRACE_TACTILE) {
                    FigureRecognitionQuizEngine.verifyTactileBuild(builtRows, current.targetBinary)
                  } else {
                    selectedOption == current.correctIndex
                  }
                  checked = true
                  lastAnswerCorrect = isCorrect
                  if (isCorrect) {
                    score++
                    streak++
                    onFigureMastered(current.targetBinary)
                  } else {
                    streak = 0
                    missedBinaries = missedBinaries + current.targetBinary
                  }
                },
                enabled = current.mode == FigureQuizMode.TRACE_TACTILE || selectedOption >= 0,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("quiz_verify_answer_button"),
              ) {
                Text("Vérifier")
              }
            }
            if (showHint) {
              Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = current.hintText,
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          } else {
            Surface(
              color = (if (lastAnswerCorrect) FavorableColor else DefavorableColor).copy(alpha = 0.14f),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .border(
                  1.dp,
                  (if (lastAnswerCorrect) FavorableColor else DefavorableColor).copy(alpha = 0.5f),
                  RoundedCornerShape(14.dp),
                ),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = if (lastAnswerCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                  contentDescription = if (lastAnswerCorrect) "Bonne réponse" else "Réponse incorrecte",
                  tint = if (lastAnswerCorrect) FavorableColor else DefavorableColor,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = if (lastAnswerCorrect) "Exact !" else "À revoir : ${current.figureName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (lastAnswerCorrect) FavorableColor else DefavorableColor,
                  )
                  Text(text = current.explanation, style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
            Button(
              onClick = {
                if (currentIndex + 1 < questions.size) {
                  currentIndex++
                  selectedOption = -1
                  builtRows = listOf(1, 1, 1, 1)
                  checked = false
                  showHint = false
                } else {
                  finished = true
                  onQuizRoundCompleted(score, total)
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("quiz_next_question_button"),
            ) {
              Text(if (currentIndex + 1 < questions.size) "Question suivante →" else "Voir le bilan des 16 figures")
            }
          }
        }
      }
    }
  }
}
