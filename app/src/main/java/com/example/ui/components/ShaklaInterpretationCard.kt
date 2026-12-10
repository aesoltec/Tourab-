package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.ManbaHouseElements
import com.example.domain.ShaklaGuide
import com.example.domain.ShaklaPortraitsCatalog
import com.example.domain.ShaklaSynthesisReport

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShaklaInterpretationCard(
  focusLabel: String,
  figure: GeomancyFigure,
  houseContext: Int?,
  figuresByBinary: Map<String, GeomancyFigure>,
  housesByNumber: Map<Int, GeomancyHouse>,
  synthesis: ShaklaSynthesisReport,
) {
  val profile = remember(figure.binaryCode) { ShaklaGuide.analyze(figure.rows) }
  val portrait = remember(figure.binaryCode) { ShaklaPortraitsCatalog.forBinary(figure.binaryCode) }
  val nazarNutq = remember(figure.binaryCode, figuresByBinary) {
    if (figuresByBinary.size >= 16) GeomancyEngine.computeNazarNutq(figure, figuresByBinary) else null
  }
  val houseCheck = remember(houseContext, figure.binaryCode, housesByNumber) {
    houseContext?.let { ManbaHouseElements.verifyFigureInHouse(it, figure, housesByNumber) }
  }
  val mirrorFig = figuresByBinary[profile.mirrorBinary]
  val oppositeFig = figuresByBinary[profile.oppositeBinary]

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
      .testTag("shakla_full_interpretation_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = "Interprétation traditionnelle de la Shakla",
          tint = MaterialTheme.colorScheme.secondary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "4. Interprétation Complète — $focusLabel",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "${figure.traditionalName} (${figure.bamanankanAliases}) • ${portrait.arabicClassicalName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GeomancyFigureGlyph(
          rows = figure.rows,
          width = 46.dp,
          height = 68.dp,
          showElementGuides = true,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "${formatDotComposition(figure.rows)} (${figure.binaryCode}) • ${profile.dotWeightTitle}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ElementPill(figure.element)
            StandardNaturePill(profile.standardFigure.nature)
            NaturePill(figure.nature)
            GenderPill(figure.gender)
            SpiritRealmPill(figure.spiritRealm)
          }
          Text(
            text = "${profile.temperamentTitle} • ${profile.voice.label} • ${profile.container.label} • ${profile.rhythmPhaseLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (houseCheck != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("shakla_interp_house_check"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Croisement Maison M${houseCheck.spec.houseNumber} (Manbaʿ uṣūl ar-raml) : ${houseCheck.arabicInteractionTag}",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(text = houseCheck.summary, style = MaterialTheme.typography.bodySmall)
            val roleText = figure.houseRoles[houseCheck.spec.houseNumber]
            if (!roleText.isNullOrBlank()) {
              Text(
                text = "Sens traditionnel en M${houseCheck.spec.houseNumber} : $roleText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }
      } else {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Note de Synthèse ($focusLabel)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = synthesis.dominantPortraitNote,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }

      if (nazarNutq != null) {
        HorizontalDivider()
        Text(
          text = "Les 4 Actions Cachées & Symétries de la Shakla",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "• Naẓar (Regard / Feu) : ${nazarNutq.nazar.traditionalName} (${nazarNutq.nazar.binaryCode})\n" +
            "• Nuṭq (Parole / Air) : ${nazarNutq.nutq.traditionalName} (${nazarNutq.nutq.binaryCode})\n" +
            "• Ittiṣāl (Lien / Eau) : ${nazarNutq.ittisal.traditionalName} (${nazarNutq.ittisal.binaryCode})\n" +
            "• Infiṣāl (Clôture / Terre) : ${nazarNutq.infisal.traditionalName} (${nazarNutq.infisal.binaryCode})\n" +
            "• Miroir : ${mirrorFig?.traditionalName ?: profile.mirrorBinary} • " +
            "Opposée (Al-Aḍdād) : ${oppositeFig?.traditionalName ?: profile.oppositeBinary}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      HorizontalDivider()

      Text(
        text = "Description Traditionnelle (Personne, Chose & Direction — Ṣifāt)",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      InterpBlock("Signification & dynamique", "${figure.deepMeaning}\nImpact thème : ${profile.chartInfluenceSummary}")
      InterpBlock("Portrait physique (Ṣifat al-Insān)", portrait.personAppearance)
      InterpBlock("Caractère & Métiers", portrait.personCharacterAndRole)
      InterpBlock("Objet, Forme & Matière (Naʿt al-Ashyāʾ)", portrait.objectFormAndMaterial)
      InterpBlock("Direction, Lieu & Nature", portrait.naturePlaceDirection)

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Saraka & Conseil (${figure.symbolColor} • ${figure.direction}) : ${figure.traditionalSacrifice}",
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(10.dp),
        )
      }
    }
  }
}

@Composable
private fun InterpBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.secondary,
      fontWeight = FontWeight.Bold,
    )
    Text(text = body, style = MaterialTheme.typography.bodySmall)
  }
}
