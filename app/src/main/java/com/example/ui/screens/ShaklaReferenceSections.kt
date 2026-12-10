package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticNature
import com.example.domain.ShaklaGuide
import com.example.ui.components.ElementPill
import com.example.ui.components.GenderPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.StandardNaturePill

@Composable
fun ShaklaFoundationsAndThemeContent(
  onOpenCatalog: () -> Unit,
  onOpenCourse: () -> Unit,
) {
  var expandedId by rememberSaveable { mutableStateOf(ShaklaGuide.foundationSections.first().id) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("shakla_foundations_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Tout comprendre sur la méthode Shakla",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = "Appuyez sur chaque question pour lire la réponse claire tirée des manuscrits (définition, nombre, types, but, Tasakîn, procédé et avantages).",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    ShaklaGuide.foundationSections.forEach { section ->
      val isOpen = expandedId == section.id
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isOpen) {
          MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        } else {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(14.dp))
          .clickable { expandedId = if (isOpen) "" else section.id }
          .testTag("shakla_foundation_${section.id}"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = section.question,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f),
            )
            Icon(
              imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
              contentDescription = if (isOpen) "Réduire la section" else "Déplier la section",
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = section.shortAnswer,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
          )
          AnimatedVisibility(visible = isOpen) {
            Column(
              modifier = Modifier.padding(top = 4.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              HorizontalDivider()
              section.details.forEach { line ->
                Text(
                  text = line,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Insights,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = "Comment la Shakla influence la lecture d'un thème géomantique",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    ShaklaGuide.chartInfluenceRules.forEach { rule ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("shakla_influence_${rule.id}"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = rule.title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = rule.rule,
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "Exemple concret : ${rule.concreteExample}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenCatalog() },
      ) {
        Text(
          text = "Citer les 16 Shaklas →",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.padding(12.dp),
        )
      }
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenCourse() },
      ) {
        Text(
          text = "Suivre la formation (9 cours) →",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(12.dp),
        )
      }
    }
  }
}

@Composable
fun ShaklaSixteenCatalogContent(
  figures: List<GeomancyFigure>,
  byBinary: Map<String, GeomancyFigure>,
  onInspectInLab: (String) -> Unit,
) {
  var filterNature by rememberSaveable { mutableStateOf<GeomanticNature?>(null) }
  val allProfiles = remember { ShaklaGuide.allSixteenProfiles() }
  val visibleProfiles = remember(allProfiles, filterNature) {
    if (filterNature == null) allProfiles
    else allProfiles.filter { it.standardFigure.nature == filterNature }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("shakla_catalog_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Les ${ShaklaGuide.TOTAL_SHAKLAS} Shaklas complètes & leur effet sur le thème",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = "Chaque figure ci-dessous indique sa structure en points, sa voix, son contenant, son poids et son impact concret dans un tirage. Touchez une carte pour l'ouvrir dans l'Atelier.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      item {
        FilterChip(
          selected = filterNature == null,
          onClick = { filterNature = null },
          modifier = Modifier.minimumInteractiveComponentSize(),
          label = { Text("Toutes (16)") },
        )
      }
      items(GeomanticNature.entries) { nat ->
        val count = allProfiles.count { it.standardFigure.nature == nat }
        FilterChip(
          selected = filterNature == nat,
          onClick = { filterNature = if (filterNature == nat) null else nat },
          modifier = Modifier.minimumInteractiveComponentSize(),
          label = { Text("${nat.label} ($count)") },
        )
      }
    }

    visibleProfiles.forEachIndexed { idx, profile ->
      val std = profile.standardFigure
      val catalog = byBinary[std.binaryCode] ?: figures.firstOrNull { it.binaryCode == std.binaryCode }
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(14.dp))
          .clickable { onInspectInLab(std.binaryCode) }
          .testTag("shakla_catalog_item_${std.binaryCode}"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GeomancyFigureGlyph(rows = std.rows, width = 28.dp, height = 42.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "${std.restingHouse}. ${catalog?.traditionalName ?: std.traditionalName} (${std.binaryCode})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${catalog?.classicalName ?: std.classicalName} • ${profile.dotCount} pts",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Column(
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              ElementPill(std.element)
              StandardNaturePill(std.nature)
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                GenderPill(profile.gender)
                SpiritRealmPill(profile.spiritRealm)
              }
            }
          }

          Text(
            text = "${profile.temperamentTitle} • ${profile.voice.label} • ${profile.container.label}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
          )
          val portrait = remember(std.binaryCode) {
            com.example.domain.ShaklaPortraitsCatalog.forBinary(std.binaryCode)
          }
          Text(
            text = "Sur le thème : ${profile.chartInfluenceSummary}",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "Personne / Chose : ${portrait.personAppearance} • ${portrait.objectFormAndMaterial}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Tune,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "Taskin : ${profile.recommendedTaskinUse}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
      if (idx < visibleProfiles.lastIndex) {
        // lightweight breathing gap handled by Column spacedBy
      }
    }
  }
}
