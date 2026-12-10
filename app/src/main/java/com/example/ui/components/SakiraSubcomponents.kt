package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyChart
import com.example.domain.SakiraEngine
import com.example.domain.SakiraFocusCategory
import com.example.domain.SakiraPairResult
import com.example.domain.SakiraQuartetGroup
import com.example.domain.SakiraReport
import com.example.ui.theme.FavorableColor

@Composable
fun SakiraEligibleHousesGrid(
  chart: GeomancyChart,
  report: SakiraReport,
  selectedCategory: SakiraFocusCategory,
  onSelectCategory: (SakiraFocusCategory) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "1. Les 10 Maisons éligibles à la Sakira",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(SakiraFocusCategory.entries) { category ->
          FilterChip(
            selected = selectedCategory == category,
            onClick = { onSelectCategory(category) },
            label = { Text(category.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
        }
      }
      Text(
        text = selectedCategory.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      report.eligibleHouses.chunked(5).forEach { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          row.forEach { houseNum ->
            val fig = chart.housesFigures.getValue(houseNum)
            val isPriority = houseNum in selectedCategory.priorityHouses
            val isKatina = houseNum == report.katinaPointerHouse
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = when {
                isKatina -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                isPriority -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
              },
              modifier = Modifier
                .weight(1f)
                .border(
                  1.dp,
                  when {
                    isKatina -> MaterialTheme.colorScheme.secondary
                    isPriority -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                  },
                  RoundedCornerShape(12.dp),
                ),
            ) {
              Column(
                modifier = Modifier.padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = if (isKatina) "${SakiraEngine.roman(houseNum)}★" else SakiraEngine.roman(houseNum),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isKatina) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                )
                GeomancyFigureGlyph(rows = fig.rows, width = 18.dp, height = 26.dp)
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

      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Pointeur Katina (rangs impairs Feu+Eau sur les 10 maisons = ${report.oddPointsAcrossTenHouses} pts) → Maison ${SakiraEngine.roman(report.katinaPointerHouse)} (${report.katinaPointerFigure.traditionalName}). Maisons hors Sakira : ${report.ineligibleHouses.joinToString(", ") { SakiraEngine.roman(it) }}.",
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(10.dp),
        )
      }
    }
  }
}

@Composable
fun SakiraMajeureSection(report: SakiraReport) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
      .testTag("sakira_majeure_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Filled.Stars, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "2. Sakira Majeure (Maisons deux par deux)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Les 10 maisons sont accouplées 2 à 2 (5 paires), puis copulées pour révéler le « signe qui ne ment jamais ».",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      report.majorPairs.forEach { pair ->
        PairRowBanner(pair = pair)
      }

      HorizontalDivider()

      val majSign = report.sakiraMajeureSign
      AnimatedContent(
        targetState = majSign,
        transitionSpec = {
          (fadeIn(tween(280)) + scaleIn(
            initialScale = 0.92f,
            animationSpec = spring(dampingRatio = 0.68f),
          )) togetherWith fadeOut(tween(180))
        },
        label = "sakira_majeure_sign_anim",
      ) { sign ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = FavorableColor.copy(alpha = 0.12f),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, FavorableColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .testTag("sakira_majeure_result"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(rows = sign.rows, width = 36.dp, height = 52.dp, animateDots = true)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "SIGNE DE SAKIRA MAJEURE : ${sign.traditionalName.uppercase()} (${sign.binaryCode})",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = FavorableColor,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  ElementPill(sign.element)
                  NaturePill(sign.nature)
                  GenderPill(sign.gender)
                }
              }
            }
            Text(
              text = report.prescribedSarakaMajeure,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }
    }
  }
}

@Composable
fun SakiraMoyenneSection(
  groups: List<SakiraQuartetGroup>,
  selectedIndex: Int,
  onSelectGroup: (Int) -> Unit,
) {
  val activeGroup = groups[selectedIndex.coerceIn(0, groups.lastIndex)]
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
      .testTag("sakira_moyenne_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "3. Sakira Moyenne (Groupes de Quatre)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "3 regroupements quaternaires : 1er groupe (Foroba Sakira commune) et 2e/3e groupes (Sakiras secrètes).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(groups.indices.toList()) { idx ->
          val grp = groups[idx]
          FilterChip(
            selected = idx == selectedIndex,
            onClick = { onSelectGroup(idx) },
            label = { Text(grp.traditionTag, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("sakira_moyenne_chip_$idx"),
          )
        }
      }

      AnimatedContent(
        targetState = activeGroup,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        label = "sakira_moyenne_group_anim",
      ) { grp ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(text = grp.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            text = grp.domainDescription,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          PairRowBanner(pair = grp.pairA)
          PairRowBanner(pair = grp.pairB)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(rows = grp.groupFigure.rows, width = 30.dp, height = 44.dp, animateDots = true)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Résultante : ${grp.groupFigure.traditionalName} (${grp.groupFigure.binaryCode})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(text = grp.prescribedSaraka, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PairRowBanner(pair: SakiraPairResult) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GeomancyFigureGlyph(rows = pair.resultFigure.rows, width = 22.dp, height = 32.dp)
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${pair.label} → ${pair.resultFigure.traditionalName} (${pair.resultFigure.binaryCode})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "${pair.firstFigure.traditionalName} ⊕ ${pair.secondFigure.traditionalName} • ${pair.domainNote}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      ElementPill(pair.resultFigure.element)
    }
  }
}
