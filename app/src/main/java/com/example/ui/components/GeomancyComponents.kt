package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FigureNature
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.ElementAirColor
import com.example.ui.theme.ElementEauColor
import com.example.ui.theme.ElementFeuColor
import com.example.ui.theme.ElementTerreColor
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import com.example.ui.theme.NeutreColor

@Composable
fun GeomancyFigureGlyph(
  rows: List<Int>,
  modifier: Modifier = Modifier,
  width: Dp = 44.dp,
  height: Dp = 64.dp,
  dotColor: Color = MaterialTheme.colorScheme.secondary,
  showElementGuides: Boolean = false,
) {
  val safeRows = if (rows.size == 4) rows else listOf(1, 2, 1, 2)
  val guideColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
  Canvas(
    modifier = modifier.size(width = width, height = height)
  ) {
    val rowStep = size.height / 4f
    val dotRadius = (minOf(size.width, size.height) * 0.115f).coerceIn(3f, 16f)
    val leftX = size.width * 0.30f
    val rightX = size.width * 0.70f
    val centerX = size.width * 0.50f

    safeRows.forEachIndexed { index, count ->
      val cy = rowStep * index + rowStep / 2f
      if (showElementGuides) {
        drawLine(
          color = guideColor,
          start = Offset(0f, cy),
          end = Offset(size.width, cy),
          strokeWidth = 1.5f,
        )
      }
      if (count == 1) {
        drawCircle(
          color = dotColor,
          radius = dotRadius,
          center = Offset(centerX, cy),
        )
      } else {
        drawCircle(
          color = dotColor,
          radius = dotRadius,
          center = Offset(leftX, cy),
        )
        drawCircle(
          color = dotColor,
          radius = dotRadius,
          center = Offset(rightX, cy),
        )
      }
    }
  }
}

fun elementColor(element: GeomancyElement): Color = when (element) {
  GeomancyElement.FEU -> ElementFeuColor
  GeomancyElement.AIR -> ElementAirColor
  GeomancyElement.EAU -> ElementEauColor
  GeomancyElement.TERRE -> ElementTerreColor
}

fun natureColor(nature: FigureNature): Color = when (nature) {
  FigureNature.FAVORABLE -> FavorableColor
  FigureNature.DEFAVORABLE -> DefavorableColor
  FigureNature.MIXTE -> MixteColor
  FigureNature.NEUTRE -> NeutreColor
}

@Composable
fun ElementPill(
  element: GeomancyElement,
  modifier: Modifier = Modifier,
) {
  val tint = elementColor(element)
  Box(
    modifier = modifier
      .background(tint.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
      .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = element.label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = FontWeight.Bold,
    )
  }
}

fun standardNatureColor(nature: com.example.domain.GeomanticNature): Color = when (nature) {
  com.example.domain.GeomanticNature.FIXE -> MixteColor
  com.example.domain.GeomanticNature.MOBILE -> ElementAirColor
  com.example.domain.GeomanticNature.ENTRANT -> FavorableColor
  com.example.domain.GeomanticNature.SORTANT -> DefavorableColor
}

fun simpleElementHint(element: GeomancyElement): String = when (element) {
  GeomancyElement.FEU -> "Élan & action"
  GeomancyElement.AIR -> "Souffle & échange"
  GeomancyElement.EAU -> "Émotion & fluide"
  GeomancyElement.TERRE -> "Stable & concret"
}

fun formatDotComposition(rows: List<Int>): String =
  rows.joinToString(" · ")

@Composable
fun StandardNaturePill(
  nature: com.example.domain.GeomanticNature,
  modifier: Modifier = Modifier,
) {
  val tint = standardNatureColor(nature)
  Box(
    modifier = modifier
      .background(tint.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
      .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = nature.label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun GenderPill(
  gender: com.example.domain.FigureGender,
  modifier: Modifier = Modifier,
) {
  val tint = if (gender == com.example.domain.FigureGender.MALE) {
    MaterialTheme.colorScheme.tertiary
  } else {
    MaterialTheme.colorScheme.primary
  }
  Box(
    modifier = modifier
      .background(tint.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
      .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
      .padding(horizontal = 9.dp, vertical = 3.5.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = gender.label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun SpiritRealmPill(
  spiritRealm: com.example.domain.FigureSpiritRealm,
  modifier: Modifier = Modifier,
) {
  val tint = if (spiritRealm == com.example.domain.FigureSpiritRealm.HUMAINE) {
    MaterialTheme.colorScheme.secondary
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }
  Box(
    modifier = modifier
      .background(tint.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
      .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
      .padding(horizontal = 9.dp, vertical = 3.5.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = spiritRealm.label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun NaturePill(
  nature: FigureNature,
  modifier: Modifier = Modifier,
) {
  val tint = natureColor(nature)
  Row(
    modifier = modifier
      .background(tint.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
      .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = nature.label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = FontWeight.Bold,
    )
  }
}

/**
 * Pyramide traditionnelle 8 / 4 / 2 / 2 :
 * - Rangée 1 (8) : Mères (1..4) & Filles (5..8)
 * - Rangée 2 (4) : Nièces (9..12)
 * - Rangée 3 (2) : Témoins (13, 14)
 * - Rangée 4 (2) : Juge (15) & Sentence (16)
 */
@Composable
fun TakhtBoard8422(
  figuresByPosition: Map<Int, GeomancyFigure>,
  rightToLeft: Boolean = true,
  targetPosition: Int? = null,
  positionPrefix: String = "M",
  tagPrefix: String = "takht_pos",
  tierLabels: List<String> = listOf(
    "8 • Mères & Filles (1–8)",
    "4 • Nièces (9–12)",
    "2 • Témoins (13–14)",
    "2 • Juge (15) & Sentence (16)",
  ),
  onSelectPosition: (Int, GeomancyFigure) -> Unit,
) {
  if (figuresByPosition.size < 16) return

  val row8FirstHalf = if (rightToLeft) listOf(8, 7, 6, 5) else listOf(1, 2, 3, 4)
  val row8SecondHalf = if (rightToLeft) listOf(4, 3, 2, 1) else listOf(5, 6, 7, 8)
  val row4 = if (rightToLeft) listOf(12, 11, 10, 9) else listOf(9, 10, 11, 12)
  val row2a = if (rightToLeft) listOf(14, 13) else listOf(13, 14)
  val row2b = if (rightToLeft) listOf(16, 15) else listOf(15, 16)

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Rangée 1 : 8 figures
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = tierLabels.getOrElse(0) { "8 • Base (1–8)" },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        row8FirstHalf.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          TakhtCell(
            position = pos,
            label = "$positionPrefix$pos",
            figure = fig,
            isTarget = pos == targetPosition,
            isApex = false,
            compact = true,
            tag = "${tagPrefix}_$pos",
            modifier = Modifier.weight(1f),
            onClick = { onSelectPosition(pos, fig) },
          )
        }
        Box(
          modifier = Modifier
            .width(2.dp)
            .height(48.dp)
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        )
        row8SecondHalf.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          TakhtCell(
            position = pos,
            label = "$positionPrefix$pos",
            figure = fig,
            isTarget = pos == targetPosition,
            isApex = false,
            compact = true,
            tag = "${tagPrefix}_$pos",
            modifier = Modifier.weight(1f),
            onClick = { onSelectPosition(pos, fig) },
          )
        }
      }
    }

    // Rangée 2 : 4 figures
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = tierLabels.getOrElse(1) { "4 • Nièces (9–12)" },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        row4.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
          ) {
            TakhtCell(
              position = pos,
              label = "$positionPrefix$pos",
              figure = fig,
              isTarget = pos == targetPosition,
              isApex = false,
              compact = false,
              tag = "${tagPrefix}_$pos",
              modifier = Modifier.fillMaxWidth(0.86f),
              onClick = { onSelectPosition(pos, fig) },
            )
          }
        }
      }
    }

    // Rangée 3 : 2 figures (Témoins)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = tierLabels.getOrElse(2) { "2 • Témoins (13–14)" },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        row2a.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
          ) {
            TakhtCell(
              position = pos,
              label = "$positionPrefix$pos",
              figure = fig,
              isTarget = pos == targetPosition,
              isApex = false,
              compact = false,
              tag = "${tagPrefix}_$pos",
              modifier = Modifier.fillMaxWidth(0.68f),
              onClick = { onSelectPosition(pos, fig) },
            )
          }
        }
      }
    }

    // Rangée 4 : 2 figures (Juge M15 & Sentence M16)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = tierLabels.getOrElse(3) { "2 • Juge (15) & Sentence (16)" },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
      ) {
        row2b.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          TakhtCell(
            position = pos,
            label = "$positionPrefix$pos",
            figure = fig,
            isTarget = pos == targetPosition,
            isApex = true,
            compact = false,
            tag = "${tagPrefix}_$pos",
            modifier = Modifier.width(104.dp),
            onClick = { onSelectPosition(pos, fig) },
          )
        }
      }
    }
  }
}

@Composable
private fun TakhtCell(
  position: Int,
  label: String,
  figure: GeomancyFigure,
  isTarget: Boolean,
  isApex: Boolean,
  compact: Boolean,
  tag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val borderColor = when {
    isTarget -> MaterialTheme.colorScheme.primary
    isApex -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
  }
  val bgColor = when {
    isTarget -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
    isApex -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
  }

  Surface(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .heightIn(min = if (compact) 68.dp else 72.dp)
      .clip(RoundedCornerShape(if (compact) 9.dp else 12.dp))
      .clickable(onClick = onClick)
      .border(
        width = if (isTarget || isApex) 1.5.dp else 1.dp,
        color = borderColor,
        shape = RoundedCornerShape(if (compact) 9.dp else 12.dp),
      )
      .testTag(tag),
    color = bgColor,
  ) {
    Column(
      modifier = Modifier.padding(
        vertical = if (compact) 5.dp else 7.dp,
        horizontal = if (compact) 2.dp else 5.dp,
      ),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = if (isTarget) "$label★" else label,
        fontSize = if (compact) 9.sp else 11.sp,
        lineHeight = if (compact) 11.sp else 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
      GeomancyFigureGlyph(
        rows = figure.rows,
        width = if (compact) 18.dp else 24.dp,
        height = if (compact) 28.dp else 36.dp,
      )
      Text(
        text = figure.traditionalName,
        fontSize = if (compact) 8.5.sp else 10.5.sp,
        lineHeight = if (compact) 10.sp else 13.sp,
        letterSpacing = if (compact) (-0.3).sp else 0.sp,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
