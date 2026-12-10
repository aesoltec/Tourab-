package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.ManbaHouseElements
import com.example.domain.ShaklaSynthesisReport
import com.example.ui.theme.FavorableColor

@Composable
fun ShaklaMothersEditorCard(
  mothers: List<GeomancyFigure>,
  allFigures: List<GeomancyFigure>,
  hasActiveStudioChart: Boolean,
  onToggleDot: (motherIndex: Int, rowIndex: Int) -> Unit,
  onPickMotherFigure: (motherIndex: Int, figure: GeomancyFigure) -> Unit,
  onRandomize: () -> Unit,
  onLoadFromStudio: () -> Unit,
  onApplyToStudio: () -> Unit,
) {
  val rowElemLabels = listOf("Feu", "Air", "Eau", "Terre")
  val rowElements = listOf(
    GeomancyElement.FEU,
    GeomancyElement.AIR,
    GeomancyElement.EAU,
    GeomancyElement.TERRE,
  )

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
      .testTag("shakla_mothers_editor_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "1. Saisie des 4 Mères (M1 à M4)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "Touchez un étage (Feu, Air, Eau, Terre) pour basculer 1 ↔ 2 points, ou choisissez directement une figure par Mère.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        mothers.forEachIndexed { mIdx, mother ->
          var menuOpen by remember(mIdx) { mutableStateOf(false) }
          val mElem = ManbaHouseElements.elementForHouse(mIdx + 1)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
            modifier = Modifier
              .weight(1f)
              .border(1.dp, elementColor(mElem).copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
          ) {
            Column(
              modifier = Modifier.padding(6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "M${mIdx + 1} • ${mElem.label.take(3)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = elementColor(mElem),
              )
              mother.rows.forEachIndexed { rIdx, dotVal ->
                val tint = elementColor(rowElements[rIdx])
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = tint.copy(alpha = if (dotVal == 1) 0.18f else 0.08f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleDot(mIdx, rIdx) }
                    .testTag("shakla_m${mIdx + 1}_row_$rIdx"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = rowElemLabels[rIdx].take(1),
                      style = MaterialTheme.typography.labelSmall,
                      color = tint,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = if (dotVal == 1) "•" else "• •",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
              Box {
                TextButton(
                  onClick = { menuOpen = true },
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("shakla_pick_mother_${mIdx + 1}"),
                ) {
                  Text(
                    text = mother.traditionalName,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                DropdownMenu(
                  expanded = menuOpen,
                  onDismissRequest = { menuOpen = false },
                ) {
                  allFigures.forEach { fig ->
                    DropdownMenuItem(
                      text = { Text("${fig.traditionalName} (${fig.binaryCode})") },
                      onClick = {
                        menuOpen = false
                        onPickMotherFigure(mIdx, fig)
                      },
                    )
                  }
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onRandomize,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("shakla_randomize_mothers_btn"),
        ) {
          Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
          Text("Aléatoire", modifier = Modifier.padding(start = 6.dp), maxLines = 1)
        }
        if (hasActiveStudioChart) {
          OutlinedButton(
            onClick = onLoadFromStudio,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("shakla_load_active_btn"),
          ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Text("Thème actif", modifier = Modifier.padding(start = 6.dp), maxLines = 1)
          }
        }
        Button(
          onClick = onApplyToStudio,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("shakla_apply_to_studio_btn"),
        ) {
          Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
          Text("Vers Atelier", modifier = Modifier.padding(start = 6.dp), maxLines = 1)
        }
      }
    }
  }
}

@Composable
fun ShaklaDaughtersDerivationCard(
  chart: GeomancyChart,
  selectedFocusKey: String,
  onSelectHouseFocus: (Int) -> Unit,
) {
  val rowSpecs = listOf(
    Triple(0, "Ligne 1 (Feu / Têtes)", 5),
    Triple(1, "Ligne 2 (Air / Poitrines)", 6),
    Triple(2, "Ligne 3 (Eau / Ventres)", 7),
    Triple(3, "Ligne 4 (Terre / Pieds)", 8),
  )
  val rowElements = listOf(
    GeomancyElement.FEU,
    GeomancyElement.AIR,
    GeomancyElement.EAU,
    GeomancyElement.TERRE,
  )

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
      .testTag("shakla_daughters_derivation_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.GridView,
          contentDescription = "Construction des 4 Filles",
          tint = MaterialTheme.colorScheme.secondary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "2. Extraction des 4 Figures Filles (Banāt : M5 à M8)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Chaque Fille assemble horizontalement un même étage des 4 Mères (M1 → M4) de haut en bas. Touchez une Fille pour l'interpréter.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      rowSpecs.forEach { (rIdx, rowTitle, daughterHouse) ->
        val daughter = chart.housesFigures.getValue(daughterHouse)
        val elem = rowElements[rIdx]
        val tint = elementColor(elem)
        val isSelected = selectedFocusKey == "M$daughterHouse"
        val extractedDots = (1..4).map { m -> chart.housesFigures.getValue(m).rows[rIdx] }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .border(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) tint else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
              shape = RoundedCornerShape(14.dp),
            )
            .clickable { onSelectHouseFocus(daughterHouse) }
            .testTag("shakla_daughter_card_m$daughterHouse"),
        ) {
          AnimatedContent(
            targetState = daughter,
            transitionSpec = {
              (fadeIn(tween(260)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.72f),
              )) togetherWith fadeOut(tween(180))
            },
            label = "daughter_reveal_m$daughterHouse",
          ) { shownDaughter ->
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(
                rows = shownDaughter.rows,
                width = 26.dp,
                height = 38.dp,
                animateDots = true,
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Fille ${daughterHouse - 4} (M$daughterHouse • Maison ${elem.label}) : ${shownDaughter.traditionalName}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "$rowTitle : ${extractedDots.joinToString(" · ")} → ${shownDaughter.binaryCode}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              ElementPill(shownDaughter.element)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ShaklaFinalCalculationCard(
  chart: GeomancyChart,
  fourEssences: FourEssencesReport,
  synthesis: ShaklaSynthesisReport,
  selectedFocusKey: String,
  onSelectFocus: (key: String, figure: GeomancyFigure, houseContext: Int?) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
      .testTag("shakla_final_calculation_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.AccountTree,
          contentDescription = "Calcul des Nièces, Témoins, Juge et Figure Finale F",
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "3. Dérivation Complète & Figure Finale (F)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Nièces (M9–12), Témoins (M13–14), Juge (M15), Sentence (M16) et Cascade élémentaire vers F.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Nieces row
      Text(
        text = "Nièces / Petites-Filles (M9 à M12) :",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
          9 to "M1⊕M2",
          10 to "M3⊕M4",
          11 to "M5⊕M6",
          12 to "M7⊕M8",
        ).forEach { (pos, formula) ->
          val fig = chart.housesFigures.getValue(pos)
          CompactDerivedChip(
            title = "M$pos ($formula)",
            figure = fig,
            selected = selectedFocusKey == "M$pos",
            tag = "shakla_derived_m$pos",
            modifier = Modifier.weight(1f),
            onClick = { onSelectFocus("M$pos", fig, pos) },
          )
        }
      }

      // Witnesses & Judge & Sentence
      Text(
        text = "Témoins (M13–M14), Juge (M15) & Sentence (M16) :",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
          13 to "M13 (9⊕10)",
          14 to "M14 (11⊕12)",
          15 to "M15 Juge",
          16 to "M16 (15⊕1)",
        ).forEach { (pos, label) ->
          val fig = chart.housesFigures.getValue(pos)
          CompactDerivedChip(
            title = label,
            figure = fig,
            selected = selectedFocusKey == "M$pos",
            tag = "shakla_derived_m$pos",
            modifier = Modifier.weight(1f),
            onClick = { onSelectFocus("M$pos", fig, pos) },
          )
        }
      }

      // M15 Parity validation banner
      val m15Points = chart.judge.rows.sum()
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = FavorableColor.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = FavorableColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Juge M15 = ${chart.judge.traditionalName} ($m15Points pts pairs • Figure Humaine conforme à la règle M15).",
            style = MaterialTheme.typography.labelSmall,
            color = FavorableColor,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      HorizontalDivider()

      // Cascade M1-M16 -> F
      Text(
        text = "Cascade Élémentaire M1–M16 → Figure Finale (F)",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          synthesis.quartetBranches.take(2).forEachIndexed { idx, branch ->
            CompactDerivedChip(
              title = "mxAB${idx + 1} (${branch.element.label})",
              figure = branch.mxAB,
              selected = selectedFocusKey == "mxAB${idx + 1}",
              tag = "shakla_mxab_${idx + 1}",
              modifier = Modifier.weight(1f),
              onClick = { onSelectFocus("mxAB${idx + 1}", branch.mxAB, null) },
            )
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          synthesis.quartetBranches.drop(2).forEachIndexed { idx, branch ->
            val n = idx + 3
            CompactDerivedChip(
              title = "mxAB$n (${branch.element.label})",
              figure = branch.mxAB,
              selected = selectedFocusKey == "mxAB$n",
              tag = "shakla_mxab_$n",
              modifier = Modifier.weight(1f),
              onClick = { onSelectFocus("mxAB$n", branch.mxAB, null) },
            )
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          CompactDerivedChip(
            title = "mxc1 (Feu⊕Air)",
            figure = synthesis.mxc1,
            selected = selectedFocusKey == "mxc1",
            tag = "shakla_mxc1",
            modifier = Modifier.weight(1f),
            onClick = { onSelectFocus("mxc1", synthesis.mxc1, null) },
          )
          CompactDerivedChip(
            title = "mxc2 (Eau⊕Terre)",
            figure = synthesis.mxc2,
            selected = selectedFocusKey == "mxc2",
            tag = "shakla_mxc2",
            modifier = Modifier.weight(1f),
            onClick = { onSelectFocus("mxc2", synthesis.mxc2, null) },
          )
        }
      }

      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.ArrowDownward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
      }

      val finalF = synthesis.cascadeFinal16
      val isFSelected = selectedFocusKey == "FINAL_F"
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isFSelected) {
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
          MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        },
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .border(
            width = if (isFSelected) 2.dp else 1.dp,
            color = if (isFSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            shape = RoundedCornerShape(16.dp),
          )
          .clickable { onSelectFocus("FINAL_F", finalF, 16) }
          .testTag("shakla_final_f_card"),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(rows = finalF.rows, width = 34.dp, height = 50.dp)
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "Figure Finale (F) = ${finalF.traditionalName} (${finalF.binaryCode})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "mxc1⊕mxc2 = M16 • Lignes (M1..16) : ${synthesis.rowDotTotals16.joinToString(" / ")} → ${synthesis.rowParity16Figure.traditionalName}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          ElementPill(finalF.element)
        }
      }

      // Traditional Non-Canceling Final Figures (Al-Fulak / Manba')
      Text(
        text = "Autres Figures Finales Traditionnelles (Sans Annulation M1..15) :",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CompactDerivedChip(
          title = "Portrait Ṣifāt",
          figure = synthesis.dominantOpenElementPortrait,
          selected = selectedFocusKey == "PORTRAIT",
          tag = "shakla_alt_portrait",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("PORTRAIT", synthesis.dominantOpenElementPortrait, null) },
        )
        CompactDerivedChip(
          title = "4 Essences",
          figure = synthesis.fourEssencesSynthesis,
          selected = selectedFocusKey == "ESSENCES",
          tag = "shakla_alt_essences",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("ESSENCES", synthesis.fourEssencesSynthesis, null) },
        )
        CompactDerivedChip(
          title = "Awtād",
          figure = synthesis.awtad,
          selected = selectedFocusKey == "AWTAD",
          tag = "shakla_alt_awtad",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("AWTAD", synthesis.awtad, null) },
        )
        CompactDerivedChip(
          title = "ʿĀqiba",
          figure = synthesis.aqibatAlRaml,
          selected = selectedFocusKey == "AQIBA",
          tag = "shakla_alt_aqiba",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("AQIBA", synthesis.aqibatAlRaml, null) },
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CompactDerivedChip(
          title = "Nār an-Nār",
          figure = fourEssences.narAlNar,
          selected = selectedFocusKey == "NAR",
          tag = "shakla_alt_nar",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("NAR", fourEssences.narAlNar, null) },
        )
        CompactDerivedChip(
          title = "Hawāʾ al-Hawāʾ",
          figure = fourEssences.hawaAlHawa,
          selected = selectedFocusKey == "HAWA",
          tag = "shakla_alt_hawa",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("HAWA", fourEssences.hawaAlHawa, null) },
        )
        CompactDerivedChip(
          title = "Māʾ al-Māʾ",
          figure = fourEssences.maAlMa,
          selected = selectedFocusKey == "MA",
          tag = "shakla_alt_ma",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("MA", fourEssences.maAlMa, null) },
        )
        CompactDerivedChip(
          title = "Turāb at-Turāb",
          figure = fourEssences.turabAlTurab,
          selected = selectedFocusKey == "TURAB",
          tag = "shakla_alt_turab",
          modifier = Modifier.weight(1f),
          onClick = { onSelectFocus("TURAB", fourEssences.turabAlTurab, null) },
        )
      }
    }
  }
}

@Composable
private fun CompactDerivedChip(
  title: String,
  figure: GeomancyFigure,
  selected: Boolean,
  tag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    },
    animationSpec = tween(220),
    label = "derived_chip_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    },
    animationSpec = tween(220),
    label = "derived_chip_border",
  )
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(12.dp))
      .border(1.dp, borderColor, RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    AnimatedContent(
      targetState = figure,
      transitionSpec = {
        (fadeIn(tween(240)) + scaleIn(initialScale = 0.88f)) togetherWith
          (fadeOut(tween(160)) + scaleOut(targetScale = 0.92f))
      },
      label = "derived_chip_anim",
    ) { shown ->
      Column(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        GeomancyFigureGlyph(rows = shown.rows, width = 18.dp, height = 26.dp, animateDots = true)
        Text(
          text = shown.traditionalName,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
