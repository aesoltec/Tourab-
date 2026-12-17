package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.HouseComparisonEntry
import com.example.domain.KeyPillarComparison
import com.example.domain.SynastryReport
import com.example.domain.ThemeCandidate

@Composable
fun SynastryThemeSlotCard(
  slotLabel: String,
  selectedTitle: String,
  motherCodes: List<String>,
  figures: List<GeomancyFigure>,
  figuresByBinary: Map<String, GeomancyFigure>,
  candidates: List<ThemeCandidate>,
  tagPrefix: String,
  onSelectCandidate: (ThemeCandidate) -> Unit,
  onUpdateMothers: (List<String>) -> Unit,
  onRandomize: () -> Unit,
) {
  var showCandidateMenu by remember { mutableStateOf(false) }
  var editingMotherIndex by remember { mutableStateOf<Int?>(null) }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = slotLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = selectedTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box {
            OutlinedButton(
              onClick = { showCandidateMenu = true },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("${tagPrefix}_pick_saved"),
            ) {
              Text("Choisir")
            }
            DropdownMenu(
              expanded = showCandidateMenu,
              onDismissRequest = { showCandidateMenu = false },
            ) {
              if (candidates.isEmpty()) {
                DropdownMenuItem(
                  text = { Text("Aucun thème enregistré") },
                  onClick = { showCandidateMenu = false },
                )
              } else {
                candidates.forEach { candidate ->
                  DropdownMenuItem(
                    text = {
                      Column {
                        Text(candidate.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                          text = "${candidate.sourceTag} • ${candidate.subtitle}",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    },
                    onClick = {
                      showCandidateMenu = false
                      onSelectCandidate(candidate)
                    },
                  )
                }
              }
            }
          }
          OutlinedButton(
            onClick = onRandomize,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("${tagPrefix}_randomize"),
          ) {
            Icon(Icons.Filled.Casino, contentDescription = "Tirer 4 Mères au sort", modifier = Modifier.size(16.dp))
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        motherCodes.take(4).forEachIndexed { idx, code ->
          val fig = figuresByBinary[code]
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clickable { editingMotherIndex = idx }
              .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
              .testTag("${tagPrefix}_mother_${idx + 1}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = "M${idx + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
              )
              if (fig != null) {
                GeomancyFigureGlyph(rows = fig.rows, width = 20.dp, height = 30.dp)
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
    }
  }

  val mIdx = editingMotherIndex
  if (mIdx != null) {
    AlertDialog(
      onDismissRequest = { editingMotherIndex = null },
      title = { Text("Choisir la Mère M${mIdx + 1} ($slotLabel)") },
      text = {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          items(figures, key = { it.binaryCode }) { fig ->
            Surface(
              color = if (fig.binaryCode == motherCodes.getOrNull(mIdx)) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable {
                  val updated = motherCodes.toMutableList()
                  if (mIdx in updated.indices) {
                    updated[mIdx] = fig.binaryCode
                    onUpdateMothers(updated)
                  }
                  editingMotherIndex = null
                },
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                GeomancyFigureGlyph(rows = fig.rows, width = 22.dp, height = 32.dp)
                Column(modifier = Modifier.weight(1f)) {
                  Text(fig.traditionalName, style = MaterialTheme.typography.titleSmall)
                  Text(fig.classicalName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                ElementPill(fig.element)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { editingMotherIndex = null }) { Text("Fermer") }
      },
    )
  }
}

@Composable
fun SynastryOverviewHeroCard(report: SynastryReport) {
  val toneColor = natureColor(report.verdictTone)
  val animatedSweep by animateFloatAsState(
    targetValue = (report.compatibilityScore / 100f) * 360f,
    animationSpec = tween(durationMillis = 650),
    label = "synastry_score_sweep",
  )
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val unionJudge = report.unionChart.judge
  val unionSentence = report.unionChart.sentence

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.2.dp, toneColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
      .testTag("synastry_overview_hero"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier.size(86.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.size(86.dp)) {
            val stroke = Stroke(width = 18f, cap = StrokeCap.Round)
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = stroke,
            )
            drawArc(
              color = toneColor,
              startAngle = -90f,
              sweepAngle = animatedSweep,
              useCenter = false,
              style = stroke,
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${report.compatibilityScore}%",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = toneColor,
            )
            Text(
              text = "Synastrie",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = report.verdictTitle,
            style = MaterialTheme.typography.titleMedium,
            color = toneColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Axe : ${report.focus.label} • ${report.exactHouseMatches.size}/16 maisons identiques",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = report.verdictSummary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        UnionAnchorBadge(
          role = "Juge d'Union U15",
          figure = unionJudge,
          modifier = Modifier.weight(1f),
        )
        UnionAnchorBadge(
          role = "Parole d'Union U16",
          figure = unionSentence,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun UnionAnchorBadge(
  role: String,
  figure: GeomancyFigure,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GeomancyFigureGlyph(rows = figure.rows, width = 22.dp, height = 34.dp)
      Column(modifier = Modifier.weight(1f)) {
        Text(text = role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        Text(
          text = figure.traditionalName,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${figure.element.label} • ${figure.nature.label}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun SynastryPillarsAndInsightsCard(report: SynastryReport) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f), RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
          text = "Piliers Comparés & Miroirs Croisés",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      report.pillarComparisons.forEach { pillar ->
        PillarComparisonRow(pillar)
      }

      if (report.crossMirrors.isNotEmpty()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Text(
          text = "Résonances & Miroirs entre A et B",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
        )
        report.crossMirrors.forEach { mirror ->
          Text(
            text = "• $mirror",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
      Text(
        text = "Points forts de l'alliance",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      report.strengths.forEach { item ->
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
          Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp).padding(top = 2.dp),
          )
          Text(text = item, style = MaterialTheme.typography.bodySmall)
        }
      }

      Text(
        text = "Points de vigilance",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
      )
      report.cautions.forEach { item ->
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
          Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp).padding(top = 2.dp),
          )
          Text(text = item, style = MaterialTheme.typography.bodySmall)
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Text("Synthèse & Saraka d'Harmonie", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          }
          Text(text = report.adviceAndSaraka, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }
}

@Composable
private fun PillarComparisonRow(pillar: KeyPillarComparison) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(text = pillar.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MiniFigureBadge(label = pillar.labelA, figure = pillar.figureA, modifier = Modifier.weight(1f))
        Text(
          text = "⊕",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
        MiniFigureBadge(label = pillar.labelB, figure = pillar.figureB, modifier = Modifier.weight(1f))
        Text(
          text = "=",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
        MiniFigureBadge(label = "Synthèse", figure = pillar.synthesisFigure, modifier = Modifier.weight(1f))
      }
      Text(
        text = "${pillar.relationTitle} — ${pillar.commentary}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun MiniFigureBadge(
  label: String,
  figure: GeomancyFigure,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
      .padding(6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    GeomancyFigureGlyph(rows = figure.rows, width = 18.dp, height = 26.dp)
    Text(text = figure.traditionalName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
fun SynastryElementBalanceCard(report: SynastryReport) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f), RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Équilibre des 4 Éléments (32 Maisons combinées)",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      GeomancyElement.entries.forEach { elem ->
        val countA = report.elementCountsA[elem] ?: 0
        val countB = report.elementCountsB[elem] ?: 0
        val total = report.combinedElementCounts[elem] ?: 0
        val tint = elementColor(elem)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(text = elem.label, style = MaterialTheme.typography.labelLarge, color = tint)
            Text(
              text = "A: $countA • B: $countB • Total: $total/32",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          LinearProgressIndicator(
            progress = { (total / 16f).coerceIn(0f, 1f) },
            color = tint,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
          )
        }
      }
    }
  }
}

@Composable
fun SynastryHouseComparisonRow(entry: HouseComparisonEntry) {
  val borderColor = if (entry.isExactMatch) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
  }
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (entry.isExactMatch) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.26f)
      } else {
        MaterialTheme.colorScheme.surface
      },
    ),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "M${entry.houseNumber} • ${entry.houseName}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (entry.isExactMatch) "Identique (${entry.pairHarmonyPoints}%)" else "${entry.pairHarmonyPoints}%",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (entry.isExactMatch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MiniFigureBadge(label = "Thème A", figure = entry.figureA, modifier = Modifier.weight(1f))
        MiniFigureBadge(label = "Thème B", figure = entry.figureB, modifier = Modifier.weight(1f))
        MiniFigureBadge(label = "Union U${entry.houseNumber}", figure = entry.unionFigure, modifier = Modifier.weight(1f))
      }
      Text(
        text = "${entry.elementalRelationTitle} — ${entry.elementalRelationDetail}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
