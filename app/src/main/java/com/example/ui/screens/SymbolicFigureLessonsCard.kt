package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticFigure
import com.example.domain.GeomanticNature
import com.example.domain.TaskinAnalyzer
import com.example.domain.TaskinType
import com.example.ui.components.ElementPill
import com.example.ui.components.GenderPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.NaturePill
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.StandardNaturePill
import com.example.ui.components.formatDotComposition
import com.example.ui.components.simpleElementHint
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor

@Composable
fun InteractiveSymbolicFiguresCard(
  figures: List<GeomancyFigure>,
  unlockedRankIndex: Int,
) {
  if (figures.isEmpty()) return

  var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
  var stageIndex by rememberSaveable { mutableIntStateOf(0) }
  var selectedHouse by rememberSaveable { mutableIntStateOf(1) }
  var selectedTaskinOrdinal by rememberSaveable { mutableIntStateOf(0) }
  var checkedFigureIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
  var lastSelectedAnswer by remember(selectedIndex, stageIndex) { mutableStateOf<String?>(null) }

  val safeIndex = selectedIndex.coerceIn(0, figures.lastIndex)
  val figure = figures[safeIndex]
  val stdFigure = remember(figure) { GeomanticFigure.fromCatalogFigure(figure) }
  val correspondence = remember(figure) { TaskinAnalyzer.manuscriptCorrespondence(figure.binaryCode) }

  val stageLabels = listOf(
    "1. Débutant",
    "2. Intermédiaire",
    "3. Maître",
  )

  val rankAlignmentLabel = when {
    unlockedRankIndex >= 5 -> "Parcours Maître atteint"
    unlockedRankIndex >= 2 -> "Parcours Intermédiaire atteint"
    else -> "Parcours Débutant"
  }

  val taskinChoices = remember {
    listOf(
      TaskinType.WEST_AFRICAN_BAMANANKAN,
      TaskinType.BAZDAH_DAIRAH,
      TaskinType.AL_BUROOJ_ZODIAC,
    )
  }
  val activeTaskin = taskinChoices[selectedTaskinOrdinal.coerceIn(0, taskinChoices.lastIndex)]

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
      .testTag("symbolic_lessons_card"),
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
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Filled.School,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Column {
            Text(
              text = "Leçons Symboliques des 16 Figures",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Progression Débutant → Maître • $rankAlignmentLabel",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Text(
          text = "${checkedFigureIds.size}/${figures.size}",
          style = MaterialTheme.typography.labelLarge,
          color = FavorableColor,
          fontWeight = FontWeight.Bold,
        )
      }

      LinearProgressIndicator(
        progress = { checkedFigureIds.size.toFloat() / figures.size.coerceAtLeast(1).toFloat() },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(999.dp)),
      )

      // Sélecteur des 16 figures
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(figures, key = { _, fig -> "sym_fig_${fig.id}" }) { idx, fig ->
          val isSelected = idx == safeIndex
          val isMastered = fig.id in checkedFigureIds
          FilterChip(
            selected = isSelected,
            onClick = { selectedIndex = idx },
            leadingIcon = if (isMastered) {
              {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = "Figure validée",
                  tint = FavorableColor,
                  modifier = Modifier.size(16.dp),
                )
              }
            } else {
              null
            },
            label = { Text("${idx + 1}. ${fig.traditionalName}") },
            modifier = Modifier.testTag("symbolic_figure_chip_${fig.id}"),
          )
        }
      }

      // Étapes Débutant -> Intermédiaire -> Maître
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(stageLabels) { idx, label ->
          FilterChip(
            selected = stageIndex == idx,
            onClick = { stageIndex = idx },
            label = { Text(label) },
            modifier = Modifier.testTag("symbolic_stage_$idx"),
          )
        }
      }

      // En-tête visuel de la figure étudiée
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(
            rows = figure.rows,
            width = 44.dp,
            height = 64.dp,
            showElementGuides = true,
          )
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "${safeIndex + 1}/16 • ${figure.traditionalName}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${figure.classicalName} • ${figure.bamanankanAliases}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Points : ${formatDotComposition(figure.rows)}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              ElementPill(element = figure.element)
              StandardNaturePill(nature = stdFigure.nature)
              NaturePill(nature = figure.nature)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              GenderPill(gender = figure.gender)
              SpiritRealmPill(spiritRealm = figure.spiritRealm)
            }
          }
        }
      }

      // Contenu pédagogique selon le niveau choisi
      when (stageIndex) {
        0 -> {
          val rowNames = listOf(
            "1er rang (Tête — Feu)",
            "2e rang (Poitrine — Air)",
            "3e rang (Ventre — Eau)",
            "4e rang (Pieds — Terre)",
          )
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Comprendre sa forme et son sens premier",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                figure.rows.forEachIndexed { rIdx, dots ->
                  val dotLabel = if (dots == 1) "1 point (impair / actif)" else "2 points (pair / posé)"
                  Text(
                    text = "• ${rowNames.getOrElse(rIdx) { "Rang ${rIdx + 1}" }} : $dotLabel",
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }
            Text(
              text = "Élément (${figure.element.label}) : ${simpleElementHint(figure.element)}.",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Medium,
            )
            Text(
              text = "Nature (${stdFigure.nature.label}) : ${stdFigure.nature.simpleExplanation}",
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              text = "Mots-clés : ${figure.keywords.joinToString(" • ")}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = figure.deepMeaning,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }

        1 -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Repères et signification dans les 12 Maisons",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Maison de repos : M${figure.restingHouse} • Planète : ${figure.planet} • Direction : ${figure.direction} • Couleur : ${figure.symbolColor}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Touchez une maison (M1 à M12) pour lire le message symbolique de ${figure.traditionalName} dans ce domaine de vie :",
              style = MaterialTheme.typography.bodySmall,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items((1..12).toList(), key = { "sym_house_$it" }) { h ->
                val isHouseSelected = selectedHouse == h
                Surface(
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { selectedHouse = h }
                    .testTag("symbolic_house_$h"),
                  color = if (isHouseSelected) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant
                  },
                ) {
                  Text(
                    text = "M$h",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isHouseSelected) {
                      MaterialTheme.colorScheme.onPrimary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
            }
            Surface(
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "En Maison M$selectedHouse : ${figure.houseRoles[selectedHouse] ?: figure.deepMeaning}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }

        else -> {
          val (taskinElem, taskinNote) = remember(activeTaskin, figure) {
            TaskinAnalyzer.figureElementInTaskin(activeTaskin, figure.binaryCode, figure.element)
          }
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Lecture Maître : Taskin, Manuscrit & Saraka",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Élément selon le Taskin :",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              itemsIndexed(taskinChoices, key = { _, t -> "sym_taskin_${t.name}" }) { idx, taskin ->
                val shortLabel = "${taskin.number}. ${taskin.title.substringAfter(". ").substringBefore(" (")}"
                FilterChip(
                  selected = selectedTaskinOrdinal == idx,
                  onClick = { selectedTaskinOrdinal = idx },
                  label = { Text(shortLabel) },
                )
              }
            }
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ElementPill(element = taskinElem)
                Text(
                  text = taskinNote,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.weight(1f),
                )
              }
            }
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "Manuscrit Al-Fulak al-Mashhun",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text("• Nom arabe : ${correspondence.arabicName}", style = MaterialTheme.typography.bodySmall)
                Text("• Lettres & Demeure lunaire : ${correspondence.abjadLettersAndManzil}", style = MaterialTheme.typography.bodySmall)
                Text("• Partie du corps : ${correspondence.bodyAnatomy}", style = MaterialTheme.typography.bodySmall)
                Text(
                  "• Rangs : Bamanankan M${correspondence.bazdahRank} • Abdah M${correspondence.abdahRank} • Ayqa'gh M${correspondence.ayqaghRank}",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
            Surface(
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Offrande conseillée (Saraka) : ${figure.traditionalSacrifice}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }

      HorizontalDivider()

      // Mini-défi interactif sur la figure affichée
      val testElement = safeIndex % 2 == 0
      val expectedAnswer = if (testElement) figure.element.label else stdFigure.nature.label
      val choices = if (testElement) {
        GeomancyElement.entries.map { it.label }
      } else {
        GeomanticNature.entries.map { it.label }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = if (testElement) {
            "Mini-défi : Quel est l'élément traditionnel de ${figure.traditionalName} ?"
          } else {
            "Mini-défi : Quelle est la nature de mouvement de ${figure.traditionalName} ?"
          },
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          choices.forEachIndexed { cIdx, opt ->
            val isChosen = lastSelectedAnswer == opt
            val isCorrect = opt == expectedAnswer
            Surface(
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  lastSelectedAnswer = opt
                  if (isCorrect) {
                    checkedFigureIds = checkedFigureIds + figure.id
                  }
                }
                .border(
                  width = 1.dp,
                  color = when {
                    isChosen && isCorrect -> FavorableColor
                    isChosen && !isCorrect -> DefavorableColor
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                  },
                  shape = RoundedCornerShape(10.dp),
                )
                .testTag("symbolic_quiz_opt_$cIdx"),
              color = when {
                isChosen && isCorrect -> FavorableColor.copy(alpha = 0.16f)
                isChosen && !isCorrect -> DefavorableColor.copy(alpha = 0.14f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
              },
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
              ) {
                Text(
                  text = opt,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }

        lastSelectedAnswer?.let { chosen ->
          val isCorrect = chosen == expectedAnswer
          val feedback = if (isCorrect) {
            if (testElement) {
              "Exact ! ${figure.traditionalName} appartient à l'élément ${figure.element.label} (${simpleElementHint(figure.element)})."
            } else {
              "Exact ! ${figure.traditionalName} est ${stdFigure.nature.label} : ${stdFigure.nature.simpleExplanation}"
            }
          } else {
            "Pas tout à fait : la bonne réponse pour ${figure.traditionalName} est $expectedAnswer."
          }
          Text(
            text = feedback,
            style = MaterialTheme.typography.bodySmall,
            color = if (isCorrect) FavorableColor else DefavorableColor,
          )
        }
      }

      // Navigation Précédent / Suivant entre les 16 figures
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { selectedIndex = (safeIndex - 1 + figures.size) % figures.size },
          modifier = Modifier
            .weight(1f)
            .testTag("symbolic_prev_figure"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Précédente")
        }
        OutlinedButton(
          onClick = { selectedIndex = (safeIndex + 1) % figures.size },
          modifier = Modifier
            .weight(1f)
            .testTag("symbolic_next_figure"),
        ) {
          Text("Suivante")
          Spacer(modifier = Modifier.size(6.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}
