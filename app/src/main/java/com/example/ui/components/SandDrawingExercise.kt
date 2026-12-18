package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticFigure
import com.example.domain.SandExerciseEngine
import com.example.domain.SandRowPhase
import com.example.domain.ThemeCalculator
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun SandDrawingExerciseCard(
  figures: List<GeomancyFigure>,
  onCompleteWithMothers: ((List<GeomancyFigure>, List<List<Int>>) -> Unit)? = null,
  actionLabel: String = "Ériger le Thème (16 Maisons)",
) {
  val haptic = LocalHapticFeedback.current
  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }
  val themeCalculator = remember { ThemeCalculator() }

  // 0..3 = Mères M1..M4, 4 = Synthèse des 4 Mères & Filles
  var currentStep by remember { mutableIntStateOf(0) }
  var activeRowIndex by remember { mutableIntStateOf(0) }

  // 16 lines: 4 mothers * 4 element lines
  val strokeCounts = remember { mutableStateListOf<Int>().apply { repeat(16) { add(0) } } }
  val rowPhases = remember {
    mutableStateListOf<SandRowPhase>().apply { repeat(16) { add(SandRowPhase.TRACING) } }
  }

  fun resetAll() {
    for (i in 0 until 16) {
      strokeCounts[i] = 0
      rowPhases[i] = SandRowPhase.TRACING
    }
    currentStep = 0
    activeRowIndex = 0
  }

  fun isMotherComplete(mIdx: Int): Boolean =
    (0..3).all { r -> rowPhases[mIdx * 4 + r] == SandRowPhase.VALIDATED }

  val validatedMothersCount = (0..3).count { isMotherComplete(it) }
  val totalValidatedRows = rowPhases.count { it == SandRowPhase.VALIDATED }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
        .testTag("sand_exercise_card"),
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
              text = "EXERCICE TRADITIONNEL SUR LE SABLE",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = "Traçage pas à pas des 4 Mères",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Icon(
            imageVector = Icons.Filled.Gesture,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(28.dp),
          )
        }

        LinearProgressIndicator(
          progress = { (totalValidatedRows / 16f).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp)),
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          itemsIndexed(listOf("M1", "M2", "M3", "M4", "Synthèse")) { idx, label ->
            val selected = currentStep == idx
            val done = if (idx < 4) isMotherComplete(idx) else validatedMothersCount == 4
            val unlocked = idx <= validatedMothersCount || idx == currentStep || (idx == 4 && validatedMothersCount == 4)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = unlocked || idx < 4) {
                  currentStep = idx
                  if (idx < 4) {
                    val firstPending = (0..3).firstOrNull { r -> rowPhases[idx * 4 + r] != SandRowPhase.VALIDATED } ?: 0
                    activeRowIndex = firstPending
                  }
                }
                .border(
                  width = if (selected) 2.dp else 1.dp,
                  color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    done -> FavorableColor.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                  },
                  shape = RoundedCornerShape(12.dp),
                )
                .testTag("sand_exercise_step_$idx"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (done) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Validé",
                    tint = FavorableColor,
                    modifier = Modifier.size(15.dp),
                  )
                }
                Text(text = label, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }

        if (currentStep < 4) {
          val prompt = SandExerciseEngine.motherPrompts[currentStep]
          val motherBase = currentStep * 4
          val activeFlat = motherBase + activeRowIndex
          val activeCount = strokeCounts[activeFlat]
          val activePhase = rowPhases[activeFlat]
          val reduction = remember(activeCount) {
            if (activeCount > 0) SandExerciseEngine.reduceStrokes(activeCount) else null
          }

          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = prompt.houseTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = prompt.traditionalGuidance,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          // Aperçu des 4 Mères (sens traditionnel droite -> gauche : M4 ← M3 ← M2 ← M1)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(3, 2, 1, 0).forEach { mIdx ->
              val isFocused = mIdx == currentStep
              val mComplete = isMotherComplete(mIdx)
              val rows = (0..3).map { r ->
                val flat = mIdx * 4 + r
                val c = strokeCounts[flat]
                when {
                  rowPhases[flat] == SandRowPhase.VALIDATED -> if (c % 2 != 0) 1 else 2
                  c > 0 && rowPhases[flat] == SandRowPhase.PAIR_REDUCTION -> if (c % 2 != 0) 1 else 2
                  else -> 0
                }
              }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isFocused) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    currentStep = mIdx
                    activeRowIndex = (0..3).firstOrNull { r ->
                      rowPhases[mIdx * 4 + r] != SandRowPhase.VALIDATED
                    } ?: 0
                  }
                  .border(
                    width = if (isFocused) 1.6.dp else 1.dp,
                    color = when {
                      mComplete -> FavorableColor.copy(alpha = 0.7f)
                      isFocused -> MaterialTheme.colorScheme.primary
                      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    },
                    shape = RoundedCornerShape(12.dp),
                  ),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text("M${mIdx + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  if (rows.all { it in 1..2 }) {
                    val (std, _) = SandExerciseEngine.resolveFigure(rows, byBinary)
                    GeomancyFigureGlyph(rows = std.rows, width = 20.dp, height = 30.dp, animateDots = true)
                    Text(
                      text = std.traditionalName,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  } else {
                    Text(
                      text = "${(0..3).count { rowPhases[mIdx * 4 + it] == SandRowPhase.VALIDATED }}/4",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                  }
                }
              }
            }
          }

          // Sélecteur des 4 lignes élémentaires (Feu, Air, Eau, Terre)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (0..3).forEach { rIdx ->
              val flat = motherBase + rIdx
              val count = strokeCounts[flat]
              val phase = rowPhases[flat]
              val isRowActive = rIdx == activeRowIndex
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isRowActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { activeRowIndex = rIdx }
                  .border(
                    width = if (isRowActive) 1.5.dp else 1.dp,
                    color = when {
                      phase == SandRowPhase.VALIDATED -> FavorableColor.copy(alpha = 0.65f)
                      isRowActive -> MaterialTheme.colorScheme.primary
                      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    },
                    shape = RoundedCornerShape(12.dp),
                  )
                  .testTag("sand_exercise_row_select_$rIdx"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = SandExerciseEngine.elementLineTitles[rIdx],
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isRowActive) FontWeight.Bold else FontWeight.Normal,
                  )
                  Text(
                    text = when {
                      phase == SandRowPhase.VALIDATED -> {
                        val rem = if (count % 2 != 0) 1 else 2
                        "Validée : $count traits → $rem point${if (rem == 2) "s" else ""} ✓"
                      }
                      count == 0 -> "À tracer"
                      phase == SandRowPhase.PAIR_REDUCTION -> "$count traits • Paires barrées"
                      else -> "$count trait(s) tracé(s)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (phase == SandRowPhase.VALIDATED) FavorableColor else MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }

          HorizontalDivider()

          Text(
            text = SandExerciseEngine.elementLineGuidance[activeRowIndex],
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          // Plateau de sable tactile interactif (traçage au doigt + représentation des paires)
          SandTrayCanvas(
            strokeCount = activeCount,
            showPaired = activePhase != SandRowPhase.TRACING,
            onStrokeDeposited = { added ->
              if (activePhase == SandRowPhase.VALIDATED) {
                rowPhases[activeFlat] = SandRowPhase.TRACING
              }
              val next = (strokeCounts[activeFlat] + added).coerceAtMost(24)
              if (next > strokeCounts[activeFlat]) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                strokeCounts[activeFlat] = next
              }
            },
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                if (activePhase == SandRowPhase.VALIDATED) {
                  rowPhases[activeFlat] = SandRowPhase.TRACING
                }
                if (strokeCounts[activeFlat] < 24) {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  strokeCounts[activeFlat] = strokeCounts[activeFlat] + 1
                }
              },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("sand_exercise_add_stroke"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.size(4.dp))
              Text("+1 trait", maxLines = 1)
            }
            OutlinedButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                rowPhases[activeFlat] = SandRowPhase.TRACING
                strokeCounts[activeFlat] = Random.nextInt(5, 14)
              },
              modifier = Modifier
                .weight(1.2f)
                .minimumInteractiveComponentSize()
                .testTag("sand_exercise_burst_strokes"),
            ) {
              Text("Rafale sable", maxLines = 1)
            }
            OutlinedButton(
              onClick = {
                strokeCounts[activeFlat] = 0
                rowPhases[activeFlat] = SandRowPhase.TRACING
              },
              enabled = activeCount > 0,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("sand_exercise_clear_row"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = "Effacer la ligne", modifier = Modifier.size(16.dp))
            }
          }

          AnimatedVisibility(
            visible = reduction != null && activePhase != SandRowPhase.TRACING,
            enter = fadeIn(tween(200)) + expandVertically(),
          ) {
            if (reduction != null) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("sand_exercise_reduction_summary"),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "Appariement de droite à gauche : ${reduction.groupedRepresentation}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = "${reduction.strokeCount} traits = ${reduction.pairCount} paire(s) barrée(s) → il reste ${reduction.remainderDots} point${if (reduction.remainderDots == 2) "s (Pair)" else " (Impair)"}.",
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (activePhase == SandRowPhase.TRACING) {
              Button(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  rowPhases[activeFlat] = SandRowPhase.PAIR_REDUCTION
                },
                enabled = activeCount > 0,
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("sand_exercise_reduce_pairs"),
              ) {
                Icon(Icons.Filled.ContentCut, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Barrer les paires (2 par 2)")
              }
            } else {
              Button(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  rowPhases[activeFlat] = SandRowPhase.VALIDATED
                  val nextPending = (0..3).firstOrNull { r ->
                    r > activeRowIndex && rowPhases[motherBase + r] != SandRowPhase.VALIDATED
                  } ?: (0..3).firstOrNull { r ->
                    rowPhases[motherBase + r] != SandRowPhase.VALIDATED
                  }
                  if (nextPending != null) {
                    activeRowIndex = nextPending
                  } else if (currentStep < 3) {
                    currentStep++
                    activeRowIndex = 0
                  } else {
                    currentStep = 4
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("sand_exercise_validate_row"),
              ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                val nextText = when {
                  (0..3).any { r -> r != activeRowIndex && rowPhases[motherBase + r] != SandRowPhase.VALIDATED } ->
                    "Valider & Ligne suivante"
                  currentStep < 3 -> "Valider Mère ${currentStep + 1} → Mère ${currentStep + 2}"
                  else -> "Valider Mère 4 → Synthèse"
                }
                Text(nextText)
              }
            }
          }
        } else {
          // Étape Synthèse : Les 4 Mères tracées + calcul des 4 Filles + Mizan
          val matrix = (0..3).map { m ->
            (0..3).map { r -> strokeCounts[m * 4 + r].coerceAtLeast(1) }
          }
          val stdMothers = matrix.map { rowCounts ->
            GeomanticFigure.fromRows(rowCounts.map { if (it % 2 != 0) 1 else 2 })
          }
          val completeTheme = remember(matrix) { themeCalculator.calculateTheme(stdMothers) }
          val totalPoints = stdMothers.sumOf { it.rows.sum() }
          val catalogMothers = stdMothers.mapNotNull { byBinary[it.binaryCode] }

          Text(
            text = "Vos 4 Mères tracées et les 4 Filles dérivées (de droite à gauche) :",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "8 • Filles (M8..M5) | Mères (M4..M1)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                (8 downTo 1).forEach { pos ->
                  val fig = completeTheme.houses.getValue(pos)
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                  ) {
                    Text(
                      text = "M$pos",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (pos <= 4) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    )
                    GeomancyFigureGlyph(
                      rows = fig.rows,
                      width = 16.dp,
                      height = 26.dp,
                      dotColor = if (pos <= 4) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    )
                  }
                }
              }
              Text(
                text = "Mizan des 4 Mères : $totalPoints points • Juge M15 : ${completeTheme.houses.getValue(15).traditionalName}",
                style = MaterialTheme.typography.labelMedium,
                color = FavorableColor,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { resetAll() },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("sand_exercise_restart"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.size(4.dp))
              Text("Recommencer")
            }
            if (onCompleteWithMothers != null && catalogMothers.size == 4) {
              Button(
                onClick = { onCompleteWithMothers(catalogMothers, matrix) },
                modifier = Modifier
                  .weight(1.4f)
                  .minimumInteractiveComponentSize()
                  .testTag("sand_exercise_cast_theme"),
              ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(actionLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SandTrayCanvas(
  strokeCount: Int,
  showPaired: Boolean,
  onStrokeDeposited: (Int) -> Unit,
) {
  val primaryGold = MaterialTheme.colorScheme.primary
  val accentAmber = MaterialTheme.colorScheme.secondary
  val trayDark = MaterialTheme.colorScheme.surfaceVariant
  val surfaceBg = MaterialTheme.colorScheme.surface

  val pairStrikeColor = MixteColor
  val remainderDotColor = FavorableColor

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(132.dp)
      .clip(RoundedCornerShape(16.dp))
      .border(1.5.dp, primaryGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
      .pointerInput(strokeCount, showPaired) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          var accumulatedDrag = 0f
          var strokesInGesture = 0
          var lastPos = down.position
          while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: break
            if (!change.pressed) {
              if (strokesInGesture == 0) {
                onStrokeDeposited(1)
              }
              break
            }
            val dist = hypot(
              (change.position.x - lastPos.x).toDouble(),
              (change.position.y - lastPos.y).toDouble(),
            ).toFloat()
            accumulatedDrag += dist
            lastPos = change.position
            if (accumulatedDrag >= 56f && strokesInGesture < 6) {
              accumulatedDrag = 0f
              strokesInGesture++
              onStrokeDeposited(1)
            }
          }
        }
      }
      .testTag("sand_exercise_canvas"),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(trayDark.copy(alpha = 0.85f), surfaceBg),
          center = Offset(size.width * 0.5f, size.height * 0.5f),
          radius = size.width * 0.8f,
        ),
      )

      // Subtle sand grain dots
      val grainCols = 14
      val grainRows = 4
      for (gx in 1..grainCols) {
        for (gy in 1..grainRows) {
          val x = (gx.toFloat() / (grainCols + 1)) * size.width
          val y = (gy.toFloat() / (grainRows + 1)) * size.height
          drawCircle(
            color = primaryGold.copy(alpha = 0.12f),
            radius = 2f,
            center = Offset(x, y),
          )
        }
      }

      if (strokeCount > 0) {
        val marginX = 24.dp.toPx()
        val usableWidth = (size.width - marginX * 2).coerceAtLeast(80f)
        val maxSlots = maxOf(strokeCount, 12)
        val slotStep = usableWidth / maxSlots
        val topY = size.height * 0.30f
        val botY = size.height * 0.72f
        val pairs = (strokeCount - if (strokeCount % 2 != 0) 1 else 2) / 2

        // Draw strokes from right to left (traditional geomantic direction)
        for (i in 0 until strokeCount) {
          val x = size.width - marginX - (i * slotStep) - slotStep * 0.5f
          val isInPair = showPaired && i < pairs * 2
          val strokeColor = when {
            !showPaired -> primaryGold
            isInPair -> accentAmber.copy(alpha = 0.45f)
            else -> remainderDotColor
          }
          drawLine(
            color = strokeColor,
            start = Offset(x + 4f, topY),
            end = Offset(x - 4f, botY),
            strokeWidth = if (isInPair) 4f else 6f,
            cap = StrokeCap.Round,
          )
        }

        // Cross out pairs two by two when in reduction phase
        if (showPaired && pairs > 0) {
          for (p in 0 until pairs) {
            val idxA = p * 2
            val idxB = p * 2 + 1
            val xA = size.width - marginX - (idxA * slotStep) - slotStep * 0.5f
            val xB = size.width - marginX - (idxB * slotStep) - slotStep * 0.5f
            val midY = (topY + botY) * 0.5f
            drawLine(
              color = pairStrikeColor,
              start = Offset(xB - 6f, midY + 8f),
              end = Offset(xA + 6f, midY - 8f),
              strokeWidth = 3.5f,
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }

    if (strokeCount == 0) {
      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "Touchez ou balayez le sable de droite à gauche",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "Chaque touche trace 1 trait dans le sable",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(8.dp),
      ) {
        Text(
          text = if (showPaired) {
            val rem = if (strokeCount % 2 != 0) 1 else 2
            "$strokeCount traits → $rem point${if (rem == 2) "s" else ""}"
          } else {
            "$strokeCount trait${if (strokeCount > 1) "s" else ""} (Droite ←)"
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}
