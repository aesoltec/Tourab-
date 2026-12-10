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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.FourEssencesReport
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.QuartetCascadeBranch
import com.example.domain.ShaklaPortraitsCatalog
import com.example.domain.ShaklaSynthesisReport

private enum class SynthesisCardTab(val label: String, val tag: String) {
  CASCADE("Cascade & Lignes (M1–16)", "shakla_synth_tab_cascade"),
  ORIGINALS("Shaklas Originales", "shakla_synth_tab_originals"),
  PORTRAIT("Portrait (Personne / Chose)", "shakla_synth_tab_portrait"),
}

@Composable
fun ShaklaSynthesisCard(
  chart: GeomancyChart,
  figures: List<GeomancyFigure>,
  fourEssences: FourEssencesReport,
  synthesis: ShaklaSynthesisReport,
  onCastFourEssences: () -> Unit,
  onCastBulughSecondary: () -> Unit,
) {
  var activeTabIdx by rememberSaveable { mutableIntStateOf(0) }
  var selectedPortraitBinary by rememberSaveable(synthesis.dominantOpenElementPortrait.binaryCode) {
    mutableStateOf(synthesis.dominantOpenElementPortrait.binaryCode)
  }
  var selectedPortraitContext by rememberSaveable(synthesis.dominantOpenElementPortrait.binaryCode) {
    mutableStateOf("Portrait Dominant (Éléments Ouverts)")
  }

  val tabs = SynthesisCardTab.entries
  val activeTab = tabs[activeTabIdx.coerceIn(0, tabs.lastIndex)]

  val inspectPortrait: (String, GeomancyFigure) -> Unit = { sourceLabel, figure ->
    selectedPortraitBinary = figure.binaryCode
    selectedPortraitContext = sourceLabel
    activeTabIdx = SynthesisCardTab.PORTRAIT.ordinal
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f), RoundedCornerShape(20.dp))
      .testTag("shakla_synthesis_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.AccountTree,
          contentDescription = "Synthèses et combinaisons Shakla",
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Shaklas de Synthèse & Portrait (Ṣifāt)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Cascade élémentaire M1–M16, méthodes des manuscrits (Essences, Awtād, Afrād, ʿĀqiba) & description d'une personne ou chose.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(tabs) { idx, tab ->
          val icon = when (tab) {
            SynthesisCardTab.CASCADE -> Icons.Filled.AccountTree
            SynthesisCardTab.ORIGINALS -> Icons.Filled.AutoAwesome
            SynthesisCardTab.PORTRAIT -> Icons.Filled.Face
          }
          FilterChip(
            selected = activeTab == tab,
            onClick = { activeTabIdx = idx },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag(tab.tag),
            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium, maxLines = 1) },
          )
        }
      }

      HorizontalDivider()

      when (activeTab) {
        SynthesisCardTab.CASCADE -> CascadeSection(
          synthesis = synthesis,
          onSelectPortrait = inspectPortrait,
        )
        SynthesisCardTab.ORIGINALS -> OriginalsSection(
          fourEssences = fourEssences,
          synthesis = synthesis,
          onSelectPortrait = inspectPortrait,
          onCastFourEssences = onCastFourEssences,
          onCastBulughSecondary = onCastBulughSecondary,
        )
        SynthesisCardTab.PORTRAIT -> PortraitSection(
          chart = chart,
          figures = figures,
          fourEssences = fourEssences,
          synthesis = synthesis,
          selectedBinary = selectedPortraitBinary,
          selectedContext = selectedPortraitContext,
          onPickSource = { label, fig ->
            selectedPortraitBinary = fig.binaryCode
            selectedPortraitContext = label
          },
        )
      }
    }
  }
}

@Composable
private fun CascadeSection(
  synthesis: ShaklaSynthesisReport,
  onSelectPortrait: (String, GeomancyFigure) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "1. Cascade par Quatuors Élémentaires (mxAB1..4 → mxc1/2 → F)",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
    )

    synthesis.quartetBranches.forEachIndexed { idx, branch ->
      CascadeBranchRow(
        index = idx + 1,
        branch = branch,
        onSelectResult = { onSelectPortrait("Quart ${branch.element.label} (mxAB${idx + 1})", branch.mxAB) },
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MiniShaklaChip(
        label = "mxc1 (Feu⊕Air)",
        figure = synthesis.mxc1,
        modifier = Modifier.weight(1f),
        onClick = { onSelectPortrait("mxc1 (Feu⊕Air)", synthesis.mxc1) },
      )
      MiniShaklaChip(
        label = "mxc2 (Eau⊕Terre)",
        figure = synthesis.mxc2,
        modifier = Modifier.weight(1f),
        onClick = { onSelectPortrait("mxc2 (Eau⊕Terre)", synthesis.mxc2) },
      )
    }

    val rowLabels = listOf("Feu (L1)", "Air (L2)", "Eau (L3)", "Terre (L4)")
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable { onSelectPortrait("Totale M1–M16 (F = M16)", synthesis.cascadeFinal16) }
        .testTag("shakla_cascade_final"),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(rows = synthesis.cascadeFinal16.rows, width = 30.dp, height = 44.dp)
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Figure Finale F = mxc1 ⊕ mxc2 = ${synthesis.cascadeFinal16.traditionalName} (${synthesis.cascadeFinal16.binaryCode})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Somme par ligne (M1..M16) : " +
                synthesis.rowDotTotals16.mapIndexed { i, total ->
                  val parity = if (total % 2 != 0) "1" else "2"
                  "${rowLabels[i]}=$total→$parity"
                }.joinToString(" • "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Filled.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = synthesis.cascadeMathNote,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }
  }
}

@Composable
private fun CascadeBranchRow(
  index: Int,
  branch: QuartetCascadeBranch,
  onSelectResult: () -> Unit,
) {
  val h = branch.houses
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onSelectResult)
      .testTag("shakla_cascade_branch_$index"),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GeomancyFigureGlyph(rows = branch.mxAB.rows, width = 24.dp, height = 36.dp)
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "${branch.element.label} • mxAB$index : ${branch.mxAB.traditionalName} (${branch.mxAB.binaryCode})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "mxA (M${h[0]}⊕M${h[1]}) = ${branch.mxA.traditionalName}  |  mxB (M${h[2]}⊕M${h[3]}) = ${branch.mxB.traditionalName}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun OriginalsSection(
  fourEssences: FourEssencesReport,
  synthesis: ShaklaSynthesisReport,
  onSelectPortrait: (String, GeomancyFigure) -> Unit,
  onCastFourEssences: () -> Unit,
  onCastBulughSecondary: () -> Unit,
) {
  val open15 = synthesis.openDotCounts15
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Touchez n'importe quelle Shakla extraite pour ouvrir son Portrait (Personne / Objet).",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    // Dominant Open-Element Portrait (Al-Fulak p. 246)
    val domPortrait = synthesis.dominantOpenElementPortrait
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable { onSelectPortrait("Portrait Éléments Ouverts (Al-Fulak p. 246)", domPortrait) }
        .testTag("shakla_dominant_portrait_box"),
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GeomancyFigureGlyph(rows = domPortrait.rows, width = 30.dp, height = 44.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "Portrait par Éléments Ouverts (Ṣifat al-Maṭlūb) : ${domPortrait.traditionalName}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Rangs à 1 pt (M1..15) : Feu ${open15[0]}/15 • Air ${open15[1]}/15 • Eau ${open15[2]}/15 • Terre ${open15[3]}/15 (seuil ≥ 8)",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    }

    // Four Pure Essences + Synthesis
    Text(
      text = "Les 4 Essences Pures & Synthèse (Manbaʿ / Al-Fulak pp. 77–79, 304)",
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("Nār (Feu)", fourEssences.narAlNar, Modifier.weight(1f)) {
        onSelectPortrait("Essence Feu (Nār al-Nār)", fourEssences.narAlNar)
      }
      MiniShaklaChip("Hawāʾ (Air)", fourEssences.hawaAlHawa, Modifier.weight(1f)) {
        onSelectPortrait("Essence Air (Hawāʾ al-Hawāʾ)", fourEssences.hawaAlHawa)
      }
      MiniShaklaChip("Māʾ (Eau)", fourEssences.maAlMa, Modifier.weight(1f)) {
        onSelectPortrait("Essence Eau (Māʾ al-Māʾ)", fourEssences.maAlMa)
      }
      MiniShaklaChip("Turāb (Terre)", fourEssences.turabAlTurab, Modifier.weight(1f)) {
        onSelectPortrait("Essence Terre (Turāb al-Turāb)", fourEssences.turabAlTurab)
      }
    }
    MiniShaklaChip(
      label = "Synthèse des 4 Essences : (Nār⊕Hawāʾ) ⊕ (Māʾ⊕Turāb)",
      figure = synthesis.fourEssencesSynthesis,
      modifier = Modifier.fillMaxWidth(),
    ) {
      onSelectPortrait("Synthèse des 4 Essences Pures", synthesis.fourEssencesSynthesis)
    }

    // Awtad / Ma Yali / Sawaqit + Light/Heavy
    Text(
      text = "Piliers Temporels & Légers/Lourds (Al-Fulak pp. 185, 248)",
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("Awtād (Présent)", synthesis.awtad, Modifier.weight(1f)) {
        onSelectPortrait("Awtād (M1⊕M4⊕M7⊕M10)", synthesis.awtad)
      }
      MiniShaklaChip("Mā Yālī (Futur)", synthesis.maYali, Modifier.weight(1f)) {
        onSelectPortrait("Mā Yālī (M2⊕M5⊕M8⊕M11)", synthesis.maYali)
      }
      MiniShaklaChip("Sawāqiṭ (Passé)", synthesis.sawaqit, Modifier.weight(1f)) {
        onSelectPortrait("Sawāqiṭ (M3⊕M6⊕M9⊕M12)", synthesis.sawaqit)
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("Khafīf (Feu Awtād)", synthesis.khafifAwtad, Modifier.weight(1f)) {
        onSelectPortrait("Khafīf (Têtes Awtād)", synthesis.khafifAwtad)
      }
      MiniShaklaChip("Thaqīl (Terre Awtād)", synthesis.thaqilAwtad, Modifier.weight(1f)) {
        onSelectPortrait("Thaqīl (Pieds Awtād)", synthesis.thaqilAwtad)
      }
    }

    // Silsila, Afrad/Azwaj & Verdict Formulas
    Text(
      text = "Silsila, Afrād/Azwāj & ʿĀqiba (Bulūgh & Al-Fulak pp. 91, 137, 219, 271)",
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("Silsila Mères", synthesis.silsilaMothersDiag, Modifier.weight(1f)) {
        onSelectPortrait("Silsila Diagonale (M1..M4)", synthesis.silsilaMothersDiag)
      }
      MiniShaklaChip("Silsila Inverse", synthesis.silsilaInverseDaughters, Modifier.weight(1f)) {
        onSelectPortrait("Silsila Inverse (M1..M8)", synthesis.silsilaInverseDaughters)
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip(
        label = if (synthesis.prefersAfradOverAzwaj) "Afrād ★ (Impaires)" else "Afrād (Impaires)",
        figure = synthesis.afrad,
        modifier = Modifier.weight(1f),
      ) { onSelectPortrait("Afrād (Maisons Impaires)", synthesis.afrad) }
      MiniShaklaChip(
        label = if (!synthesis.prefersAfradOverAzwaj) "Azwāj ★ (Paires)" else "Azwāj (Paires)",
        figure = synthesis.azwaj,
        modifier = Modifier.weight(1f),
      ) { onSelectPortrait("Azwāj (Maisons Paires)", synthesis.azwaj) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("ʿĀqibat al-Raml", synthesis.aqibatAlRaml, Modifier.weight(1f)) {
        onSelectPortrait("ʿĀqibat al-Raml", synthesis.aqibatAlRaml)
      }
      MiniShaklaChip("ʿĀqibat al-Sāʾil", synthesis.aqibatAlSail, Modifier.weight(1f)) {
        onSelectPortrait("ʿĀqibat al-Sāʾil", synthesis.aqibatAlSail)
      }
      MiniShaklaChip("Nuṭq (M13⊕M15)", synthesis.nutqAlRaml, Modifier.weight(1f)) {
        onSelectPortrait("Nuṭq al-Raml", synthesis.nutqAlRaml)
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("Basīṭ (M1⊕M5)", synthesis.basit, Modifier.weight(1f)) {
        onSelectPortrait("Basīṭ (M1⊕M5)", synthesis.basit)
      }
      MiniShaklaChip("Murakkab (M9⊕M12)", synthesis.murakkab, Modifier.weight(1f)) {
        onSelectPortrait("Murakkab (M9⊕M12)", synthesis.murakkab)
      }
    }

    // Da'irat al-Raml 4 Directions
    Text(
      text = "Dāʾirat al-Raml — 4 Directions & Centre (Al-Fulak p. 308 & img-5)",
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      MiniShaklaChip("Est (Feu)", synthesis.dairaEst, Modifier.weight(1f)) {
        onSelectPortrait("Dāʾira Est (Feu)", synthesis.dairaEst)
      }
      MiniShaklaChip("Nord (Eau/Baḥr)", synthesis.dairaNord, Modifier.weight(1f)) {
        onSelectPortrait("Dāʾira Nord", synthesis.dairaNord)
      }
      MiniShaklaChip("Sud (Terre/Qibla)", synthesis.dairaSud, Modifier.weight(1f)) {
        onSelectPortrait("Dāʾira Sud", synthesis.dairaSud)
      }
      MiniShaklaChip("Ouest (Air)", synthesis.dairaOuest, Modifier.weight(1f)) {
        onSelectPortrait("Dāʾira Ouest", synthesis.dairaOuest)
      }
    }
    MiniShaklaChip("Centre Dāʾira : (Est⊕Nord)⊕(Sud⊕Ouest)", synthesis.dairaCenter, Modifier.fillMaxWidth()) {
      onSelectPortrait("Centre de la Dāʾira", synthesis.dairaCenter)
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = onCastFourEssences,
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("cast_four_essences_button"),
      ) {
        Text("Thème 4 Essences", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      OutlinedButton(
        onClick = onCastBulughSecondary,
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("cast_bulugh_secondary_button"),
      ) {
        Text("Thème Bulūgh", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
private fun PortraitSection(
  chart: GeomancyChart,
  figures: List<GeomancyFigure>,
  fourEssences: FourEssencesReport,
  synthesis: ShaklaSynthesisReport,
  selectedBinary: String,
  selectedContext: String,
  onPickSource: (String, GeomancyFigure) -> Unit,
) {
  val sources = remember(chart, synthesis, fourEssences) {
    listOf(
      "Portrait Éléments Ouverts" to synthesis.dominantOpenElementPortrait,
      "Awtād (Objet/Présent)" to synthesis.awtad,
      "ʿĀqibat al-Raml" to synthesis.aqibatAlRaml,
      "ʿĀqibat al-Sāʾil" to synthesis.aqibatAlSail,
      "Silsila Mères" to synthesis.silsilaMothersDiag,
      "Afrād (Impaires)" to synthesis.afrad,
      "Azwāj (Paires)" to synthesis.azwaj,
      "M1 (Demandeur)" to chart.housesFigures.getValue(1),
      "M7 (Autre personne)" to chart.housesFigures.getValue(7),
      "mxAB1 (Feu)" to synthesis.feuBranch.mxAB,
      "mxAB2 (Air)" to synthesis.airBranch.mxAB,
      "mxAB3 (Eau)" to synthesis.eauBranch.mxAB,
      "mxAB4 (Terre)" to synthesis.terreBranch.mxAB,
      "Synthèse Essences" to synthesis.fourEssencesSynthesis,
      "Centre Dāʾira" to synthesis.dairaCenter,
      "M15 (Juge)" to chart.judge,
      "M16 (Sentence)" to chart.sentence,
    )
  }
  val activeFigure = figures.firstOrNull { it.binaryCode == selectedBinary }
    ?: sources.firstOrNull { it.second.binaryCode == selectedBinary }?.second
    ?: synthesis.dominantOpenElementPortrait
  val portrait = remember(activeFigure.binaryCode) {
    ShaklaPortraitsCatalog.forBinary(activeFigure.binaryCode)
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Choisissez quelle Shakla du thème décrit la personne ou la chose recherchée :",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      itemsIndexed(sources) { _, (label, fig) ->
        FilterChip(
          selected = label == selectedContext && fig.binaryCode == activeFigure.binaryCode,
          onClick = { onPickSource(label, fig) },
          modifier = Modifier.minimumInteractiveComponentSize(),
          label = { Text("$label (${fig.traditionalName})", style = MaterialTheme.typography.labelSmall) },
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("shakla_portrait_detail"),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(rows = activeFigure.rows, width = 34.dp, height = 50.dp)
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "$selectedContext → ${activeFigure.traditionalName} (${activeFigure.binaryCode})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = portrait.arabicClassicalName,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              ElementPill(activeFigure.element)
              GenderPill(activeFigure.gender)
              SpiritRealmPill(activeFigure.spiritRealm)
            }
          }
        }
        HorizontalDivider()
        PortraitRow("Apparence physique (Ṣifat al-Insān)", portrait.personAppearance)
        PortraitRow("Caractère & Métiers", portrait.personCharacterAndRole)
        PortraitRow("Objet, Forme & Matière (Naʿt al-Ashyāʾ)", portrait.objectFormAndMaterial)
        PortraitRow("Direction, Lieu & Nature", portrait.naturePlaceDirection)
      }
    }
  }
}

@Composable
private fun PortraitRow(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
    )
    Text(text = body, style = MaterialTheme.typography.bodySmall)
  }
}

@Composable
private fun MiniShaklaChip(
  label: String,
  figure: GeomancyFigure,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      GeomancyFigureGlyph(rows = figure.rows, width = 20.dp, height = 30.dp)
      Text(
        text = figure.traditionalName,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.size(0.dp))
    }
  }
}
