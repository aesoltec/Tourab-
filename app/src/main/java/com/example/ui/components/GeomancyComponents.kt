package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.FigureNature
import com.example.domain.GeomancyElement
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
  animateDots: Boolean = false,
) {
  val safeRows = if (rows.size == 4) rows else listOf(1, 2, 1, 2)
  val guideColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
  val dotReveal = remember(animateDots) { Animatable(if (animateDots) 0f else 4f) }

  LaunchedEffect(safeRows, animateDots) {
    if (!animateDots) {
      dotReveal.snapTo(4f)
    } else {
      dotReveal.snapTo(0f)
      dotReveal.animateTo(
        targetValue = 4f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      )
    }
  }

  Canvas(
    modifier = modifier.size(width = width, height = height)
  ) {
    val rowStep = size.height / 4f
    val baseRadius = (minOf(size.width, size.height) * 0.115f).coerceIn(3f, 16f)
    val leftX = size.width * 0.30f
    val rightX = size.width * 0.70f
    val centerX = size.width * 0.50f
    val revealProgress = dotReveal.value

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
      val rowScale = (revealProgress - index).coerceIn(0f, 1f)
      val dotRadius = baseRadius * rowScale
      if (dotRadius > 0.2f) {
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
