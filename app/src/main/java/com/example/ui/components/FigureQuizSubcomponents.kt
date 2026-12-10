package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.BeginnerGuidedCurriculum
import com.example.domain.FigureQuizQuestion
import com.example.domain.GeomanticFigure
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor

@Composable
internal fun FourRowDotBuilder(
  rows: List<Int>,
  enabled: Boolean = true,
  onToggleRow: (Int) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    BeginnerGuidedCurriculum.rowNames.forEachIndexed { idx, rowLabel ->
      val dots = rows.getOrElse(idx) { 1 }
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(enabled = enabled) { onToggleRow(idx) }
          .border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
          )
          .testTag("tactile_row_$idx"),
        color = if (dots == 1) {
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
          MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        },
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = rowLabel,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surface,
          ) {
            Text(
              text = if (dots == 1) "1 point  •" else "2 points  • •",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun GlyphOptionsGrid(
  question: FigureQuizQuestion,
  selectedOption: Int,
  checked: Boolean,
  onSelectOption: (Int) -> Unit,
) {
  val rowsOfPairs = question.options.chunked(2)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    rowsOfPairs.forEachIndexed { rowIdx, pair ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        pair.forEachIndexed { colIdx, opt ->
          val idx = rowIdx * 2 + colIdx
          val isSelected = selectedOption == idx
          val isRight = idx == question.correctIndex
          val borderColor = when {
            checked && isRight -> FavorableColor
            checked && isSelected && !isRight -> DefavorableColor
            isSelected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
          }
          Surface(
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .clickable(enabled = !checked) { onSelectOption(idx) }
              .border(if (isSelected || (checked && isRight)) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
              .testTag("quiz_option_$idx"),
            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              GeomancyFigureGlyph(
                rows = opt.rows,
                width = 44.dp,
                height = 66.dp,
                showElementGuides = true,
              )
              Text(
                text = if (checked) "${opt.label} (${opt.binaryCode})" else "Choix ${'A' + idx}",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun QuizSummaryCard(
  score: Int,
  total: Int,
  masteredBinaries: Set<String>,
  missedBinaries: Set<String>,
  onRestartFull: () -> Unit,
) {
  val passed = score * 100 >= total * 75
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, (if (passed) FavorableColor else MaterialTheme.colorScheme.primary).copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.WorkspacePremium,
          contentDescription = null,
          tint = if (passed) FavorableColor else MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(32.dp),
        )
        Column {
          Text(
            text = "Bilan de Reconnaissance : $score / $total",
            style = MaterialTheme.typography.titleLarge,
            color = if (passed) FavorableColor else MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "${masteredBinaries.size} / 16 figures reconnues sans erreur",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider()

      Text(
        text = "Tableau des 16 Figures",
        style = MaterialTheme.typography.titleSmall,
      )
      GeomanticFigure.standardSixteen.chunked(4).forEach { rowFigs ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          rowFigs.forEach { fig ->
            val mastered = fig.binaryCode in masteredBinaries
            val missed = fig.binaryCode in missedBinaries
            Surface(
              modifier = Modifier
                .weight(1f)
                .border(
                  1.dp,
                  when {
                    mastered -> FavorableColor.copy(alpha = 0.7f)
                    missed -> DefavorableColor.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                  },
                  RoundedCornerShape(10.dp),
                ),
              shape = RoundedCornerShape(10.dp),
              color = if (mastered) FavorableColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            ) {
              Column(
                modifier = Modifier.padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                GeomancyFigureGlyph(rows = fig.rows, width = 22.dp, height = 34.dp)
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

      Button(
        onClick = onRestartFull,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("quiz_summary_restart_button"),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(8.dp))
        Text("Relancer un Défi Complet (16 figures)")
      }
    }
  }
}
