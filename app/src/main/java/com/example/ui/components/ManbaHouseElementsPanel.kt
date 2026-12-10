package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.domain.ElementalMatchLevel
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.ManbaHouseElements
import com.example.domain.ManbaHouseFigureCheck
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import com.example.ui.theme.NeutreColor

@Composable
fun ManbaHouseElementsPanel(
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  activeChart: GeomancyChart? = null,
  modifier: Modifier = Modifier,
) {
  val housesMap = remember(houses) { houses.associateBy { it.number } }
  val audit = remember { ManbaHouseElements.auditAll16Houses() }

  var showFullAudit by rememberSaveable { mutableStateOf(false) }
  var selectedHouseNum by rememberSaveable { mutableIntStateOf(1) }
  var selectedFigureBinary by rememberSaveable(figures.size) {
    mutableStateOf(
      activeChart?.housesFigures?.get(1)?.binaryCode
        ?: figures.firstOrNull()?.binaryCode
        ?: "1121",
    )
  }

  val selectedFigure = remember(selectedFigureBinary, figures, activeChart, selectedHouseNum) {
    figures.firstOrNull { it.binaryCode == selectedFigureBinary }
      ?: activeChart?.housesFigures?.get(selectedHouseNum)
      ?: figures.firstOrNull()
  }

  val currentHouseCheck = remember(selectedHouseNum, selectedFigure, housesMap) {
    selectedFigure?.let { ManbaHouseElements.verifyFigureInHouse(selectedHouseNum, it, housesMap) }
  }

  val chartAudit = remember(activeChart, housesMap) {
    activeChart?.let { ManbaHouseElements.verifyChartCompatibility(it, housesMap) }
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
      .testTag("manba_house_elements_panel"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Verified,
          contentDescription = "Vérification des 16 maisons selon Manbaʿ uṣūl ar-raml",
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Éléments & Vérification des 16 Maisons",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Source : Manbaʿ uṣūl ar-raml (al-Durra al-bahiyya, at-Ṭūkhī — p. 4 & p. 10)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 4 Elemental Quartets Grid (2x2)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ManbaQuartetCard(
            element = GeomancyElement.FEU,
            houses = audit.fireHouses,
            subtitle = "Nāriyya • Jour/Léger\nNār an-Nār (Tête)",
            selectedHouse = selectedHouseNum,
            onPickHouse = { h ->
              selectedHouseNum = h
              activeChart?.housesFigures?.get(h)?.binaryCode?.let { selectedFigureBinary = it }
            },
            modifier = Modifier.weight(1f),
          )
          ManbaQuartetCard(
            element = GeomancyElement.AIR,
            houses = audit.airHouses,
            subtitle = "Hawāʾiyya • Jour/Léger\nHawāʾ al-Hawāʾ (Poitrine)",
            selectedHouse = selectedHouseNum,
            onPickHouse = { h ->
              selectedHouseNum = h
              activeChart?.housesFigures?.get(h)?.binaryCode?.let { selectedFigureBinary = it }
            },
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ManbaQuartetCard(
            element = GeomancyElement.EAU,
            houses = audit.waterHouses,
            subtitle = "Māʾiyya • Nuit/Lourd\nMāʾ al-Māʾ (Ventre)",
            selectedHouse = selectedHouseNum,
            onPickHouse = { h ->
              selectedHouseNum = h
              activeChart?.housesFigures?.get(h)?.binaryCode?.let { selectedFigureBinary = it }
            },
            modifier = Modifier.weight(1f),
          )
          ManbaQuartetCard(
            element = GeomancyElement.TERRE,
            houses = audit.earthHouses,
            subtitle = "Turābiyya • Nuit/Lourd\nTurāb at-Turāb (Pieds)",
            selectedHouse = selectedHouseNum,
            onPickHouse = { h ->
              selectedHouseNum = h
              activeChart?.housesFigures?.get(h)?.binaryCode?.let { selectedFigureBinary = it }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Balance Verification Button & Expandable Report
      Button(
        onClick = { showFullAudit = !showFullAudit },
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("manba_verify_balance_btn"),
      ) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = if (showFullAudit) "Masquer le rapport d'équilibre 4×4" else "Vérifier l'équilibre 4×4 des 16 maisons",
          modifier = Modifier.padding(start = 8.dp),
        )
      }

      AnimatedVisibility(visible = showFullAudit) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FavorableColor.copy(alpha = 0.12f),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, FavorableColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .testTag("manba_balance_audit_report"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = if (audit.isStrictlyBalanced) {
                "CONTRÔLE VALIDÉ : Équilibre Strict 16/16 conforme à Manbaʿ uṣūl ar-raml"
              } else {
                "Anomalie détectée dans la répartition"
              },
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = FavorableColor,
            )
            Text(text = audit.verificationSummary, style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Text(
              text = "• Forces : Awtād (1,4,7,10 = Présent) • Mā Yālī (2,5,8,11 = Futur) • Sawāqiṭ (3,6,9,12 = Passé) • Zawāʾid (13,14,15,16 = Témoins, Juge & Sentence).\n" +
                "• Concordance Taskin Bamanankan : ${if (audit.matchesBamanankanCycle) "100 % aligné sur (M−1) mod 4" else "Divergence"}.\n" +
                "• Thème au repos : 24 points par quatuor (M1–M4 = 24, M5–M8 = 24, M9–M12 = 24, M13–M16 = 24).",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Active chart compatibility summary (when a chart is present)
      if (chartAudit != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("manba_active_chart_audit"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Vérification Élémentaire du Thème Actif (16 Maisons)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(text = chartAudit.summary, style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      HorizontalDivider()

      // Interactive Verifier: Pick House M1..M16 + Pick Figure -> Check Manba' Harmony
      Text(
        text = "Vérificateur Interactif : Maison × Figure",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Sélectionnez une maison (M1–M16) et une Shakla pour vérifier l'accord élémentaire (Nār fī Nār, Amitié, Inimitié) et la règle M15.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items((1..16).toList()) { h ->
          val hElem = ManbaHouseElements.elementForHouse(h)
          val tint = elementColor(hElem)
          FilterChip(
            selected = selectedHouseNum == h,
            onClick = {
              selectedHouseNum = h
              activeChart?.housesFigures?.get(h)?.binaryCode?.let { selectedFigureBinary = it }
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("manba_house_chip_$h"),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = tint.copy(alpha = 0.22f),
              selectedLabelColor = tint,
            ),
            label = { Text("M$h (${hElem.label.take(1)})") },
          )
        }
      }

      if (activeChart != null) {
        val chartFig = activeChart.housesFigures.getValue(selectedHouseNum)
        OutlinedButton(
          onClick = { selectedFigureBinary = chartFig.binaryCode },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("manba_sync_chart_house_btn"),
        ) {
          Text("Charger la figure du thème en M$selectedHouseNum : ${chartFig.traditionalName}")
        }
      }

      if (figures.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(figures, key = { "manba_fig_${it.binaryCode}" }) { fig ->
            val selected = selectedFigure?.binaryCode == fig.binaryCode
            FilterChip(
              selected = selected,
              onClick = { selectedFigureBinary = fig.binaryCode },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("manba_fig_chip_${fig.binaryCode}"),
              label = { Text("${fig.traditionalName} (${fig.element.label.take(1)})", maxLines = 1) },
            )
          }
        }
      }

      if (currentHouseCheck != null) {
        HouseFigureVerificationResultCard(check = currentHouseCheck)
      }
    }
  }
}

@Composable
private fun ManbaQuartetCard(
  element: GeomancyElement,
  houses: List<Int>,
  subtitle: String,
  selectedHouse: Int,
  onPickHouse: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tint = elementColor(element)
  val icon = when (element) {
    GeomancyElement.FEU -> Icons.Filled.LocalFireDepartment
    GeomancyElement.AIR -> Icons.Filled.Air
    GeomancyElement.EAU -> Icons.Filled.WaterDrop
    GeomancyElement.TERRE -> Icons.Filled.Terrain
  }
  val hasSelected = selectedHouse in houses

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = tint.copy(alpha = if (hasSelected) 0.16f else 0.09f),
    modifier = modifier
      .border(
        width = if (hasSelected) 1.5.dp else 1.dp,
        color = tint.copy(alpha = if (hasSelected) 0.7f else 0.35f),
        shape = RoundedCornerShape(14.dp),
      )
      .testTag("manba_quartet_${element.name.lowercase()}"),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = element.label,
          tint = tint,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "${element.label} (4)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = tint,
        )
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        houses.forEach { h ->
          val active = h == selectedHouse
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (active) tint else MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .clickable { onPickHouse(h) }
              .testTag("manba_quartet_house_$h"),
          ) {
            Text(
              text = "M$h",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (active) MaterialTheme.colorScheme.onPrimary else tint,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HouseFigureVerificationResultCard(check: ManbaHouseFigureCheck) {
  val statusTint = when {
    !check.isM15Valid -> DefavorableColor
    check.matchLevel == ElementalMatchLevel.IDENTICAL -> FavorableColor
    check.matchLevel == ElementalMatchLevel.FRIENDSHIP -> FavorableColor
    check.matchLevel == ElementalMatchLevel.TRANSITION -> MixteColor
    else -> DefavorableColor
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = statusTint.copy(alpha = 0.11f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, statusTint.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
      .testTag("manba_verification_result"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GeomancyFigureGlyph(rows = check.figure.rows, width = 26.dp, height = 38.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "${check.spec.traditionalTitle}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${check.arabicInteractionTag} • ${check.spec.pillar.label}",
            style = MaterialTheme.typography.labelSmall,
            color = statusTint,
            fontWeight = FontWeight.Bold,
          )
        }
        Icon(
          imageVector = if (check.isM15Valid && check.matchLevel != ElementalMatchLevel.ENMITY) {
            Icons.Filled.CheckCircle
          } else {
            Icons.Filled.Warning
          },
          contentDescription = check.matchLevel.label,
          tint = statusTint,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ElementPill(check.spec.manbaElement)
        ElementPill(check.figure.element)
        GenderPill(check.figure.gender)
        SpiritRealmPill(check.figure.spiritRealm)
      }

      Text(
        text = check.summary,
        style = MaterialTheme.typography.bodySmall,
      )

      Text(
        text = "Maison : ${if (check.spec.isLightDay) "Jour / Léger (Khafīf)" else "Nuit / Lourd (Thaqīl)"} • " +
          "${check.spec.houseGender.label} • Essence : ${check.spec.pureEssenceLabel} • " +
          "Accord genre : ${if (check.genderMatch) "Oui" else "Mixte"} • " +
          "Accord diurne/nocturne : ${if (check.dayNightMatch) "Oui" else "Contraste"}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
