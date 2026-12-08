package com.example.domain

/**
 * Résultat complet d'un thème géomantique de 16 maisons :
 * 4 figures Mères (M1 à M4) et les 12 figures dérivées (M5 à M16).
 */
data class CompleteTheme(
  val mothers: List<GeomanticFigure>,
  val daughters: List<GeomanticFigure>,
  val nieces: List<GeomanticFigure>,
  val rightWitness: GeomanticFigure,
  val leftWitness: GeomanticFigure,
  val judge: GeomanticFigure,
  val sentence: GeomanticFigure,
  val derivedFigures: List<GeomanticFigure>,
  val houses: Map<Int, GeomanticFigure>,
)

/**
 * Calcule les 12 figures dérivées (M5 à M16) à partir des 4 figures Mères (M1 à M4)
 * pour constituer le thème complet des 16 maisons selon les règles traditionnelles :
 * - M5 à M8 (les 4 Filles) : lecture horizontale des rangées de M1 à M4
 * - M9 à M12 (les 4 Nièces) : addition deux à deux de M1 à M8
 * - M13 et M14 (les 2 Témoins) : addition des Nièces (M9+M10 et M11+M12)
 * - M15 (le Juge) : addition des 2 Témoins (M13+M14)
 * - M16 (la Parole finale) : addition du Juge et de la 1re Mère (M15+M1)
 */
class ThemeCalculator(
  private val catalog: List<GeomanticFigure> = GeomanticFigure.standardSixteen,
) {
  private val byBinary: Map<String, GeomanticFigure> = catalog.associateBy { it.binaryCode }

  /**
   * Additionne deux figures rangée par rangée :
   * 1 + 1 = 2 (pair), 2 + 2 = 2 (pair), 1 + 2 = 1 (impair).
   */
  fun combineRows(firstRows: List<Int>, secondRows: List<Int>): List<Int> {
    require(firstRows.size == 4 && secondRows.size == 4) {
      "Chaque figure doit avoir 4 rangées."
    }
    return (0..3).map { index ->
      val total = firstRows[index] + secondRows[index]
      if (total % 2 == 0) 2 else 1
    }
  }

  fun combineFigures(first: GeomanticFigure, second: GeomanticFigure): GeomanticFigure {
    val rows = combineRows(first.rows, second.rows)
    val code = rows.joinToString("") { it.toString() }
    return byBinary[code] ?: GeomanticFigure.fromRows(rows)
  }

  /**
   * Prend exactement 4 figures Mères (M1 à M4) et génère les 12 figures dérivées (M5 à M16)
   * pour former le thème complet des 16 maisons.
   */
  fun calculateTheme(mothers: List<GeomanticFigure>): CompleteTheme {
    require(mothers.size == 4) { "Il faut exactement 4 figures Mères (M1 à M4) pour calculer le thème." }

    val m1 = mothers[0]
    val m2 = mothers[1]
    val m3 = mothers[2]
    val m4 = mothers[3]

    // M5 à M8 (les 4 Filles) : on assemble les 4 rangées de même niveau des Mères M1 à M4
    val daughters = (0..3).map { rowIdx ->
      val transposedRows = listOf(
        m1.rows[rowIdx],
        m2.rows[rowIdx],
        m3.rows[rowIdx],
        m4.rows[rowIdx],
      )
      val code = transposedRows.joinToString("") { it.toString() }
      byBinary[code] ?: GeomanticFigure.fromRows(transposedRows)
    }

    val m5 = daughters[0]
    val m6 = daughters[1]
    val m7 = daughters[2]
    val m8 = daughters[3]

    // M9 à M12 (les 4 Nièces)
    val m9 = combineFigures(m1, m2)
    val m10 = combineFigures(m3, m4)
    val m11 = combineFigures(m5, m6)
    val m12 = combineFigures(m7, m8)
    val nieces = listOf(m9, m10, m11, m12)

    // M13 et M14 (Témoin droit et Témoin gauche)
    val m13 = combineFigures(m9, m10)
    val m14 = combineFigures(m11, m12)

    // M15 (le Juge) et M16 (la Parole finale)
    val m15 = combineFigures(m13, m14)
    val m16 = combineFigures(m15, m1)

    val derived = daughters + nieces + listOf(m13, m14, m15, m16)
    val allHouses = linkedMapOf(
      1 to m1, 2 to m2, 3 to m3, 4 to m4,
      5 to m5, 6 to m6, 7 to m7, 8 to m8,
      9 to m9, 10 to m10, 11 to m11, 12 to m12,
      13 to m13, 14 to m14, 15 to m15, 16 to m16,
    )

    return CompleteTheme(
      mothers = mothers,
      daughters = daughters,
      nieces = nieces,
      rightWitness = m13,
      leftWitness = m14,
      judge = m15,
      sentence = m16,
      derivedFigures = derived,
      houses = allHouses,
    )
  }

  /**
   * Génère les 12 codes binaires dérivés (M5 à M16) à partir de 4 rangées de Mères.
   */
  fun deriveBinaryCodes(mothersRows: List<List<Int>>): List<String> {
    val mothers = mothersRows.map { GeomanticFigure.fromRows(it) }
    return calculateTheme(mothers).derivedFigures.map { it.binaryCode }
  }
}
