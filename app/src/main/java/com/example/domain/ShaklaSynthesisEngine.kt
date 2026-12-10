package com.example.domain

data class QuartetCascadeBranch(
  val element: GeomancyElement,
  val houses: List<Int>,
  val mxA: GeomancyFigure,
  val mxB: GeomancyFigure,
  val mxAB: GeomancyFigure,
)

data class ShaklaSynthesisReport(
  val feuBranch: QuartetCascadeBranch,
  val airBranch: QuartetCascadeBranch,
  val eauBranch: QuartetCascadeBranch,
  val terreBranch: QuartetCascadeBranch,
  val mxc1: GeomancyFigure,
  val mxc2: GeomancyFigure,
  val cascadeFinal16: GeomancyFigure,
  val sum15Check: GeomancyFigure,
  val rowDotTotals16: List<Int>,
  val rowParity16Figure: GeomancyFigure,
  val cascadeMathNote: String,
  val fourEssencesSynthesis: GeomancyFigure,
  val openDotCounts15: List<Int>,
  val openDotCounts16: List<Int>,
  val dominantOpenElementPortrait: GeomancyFigure,
  val dominantPortraitNote: String,
  val silsilaMothersDiag: GeomancyFigure,
  val silsilaInverseDaughters: GeomancyFigure,
  val awtad: GeomancyFigure,
  val maYali: GeomancyFigure,
  val sawaqit: GeomancyFigure,
  val khafifAwtad: GeomancyFigure,
  val thaqilAwtad: GeomancyFigure,
  val afrad: GeomancyFigure,
  val azwaj: GeomancyFigure,
  val prefersAfradOverAzwaj: Boolean,
  val basit: GeomancyFigure,
  val murakkab: GeomancyFigure,
  val aqibatAlRaml: GeomancyFigure,
  val aqibatAlSail: GeomancyFigure,
  val nutqAlRaml: GeomancyFigure,
  val dairaEst: GeomancyFigure,
  val dairaNord: GeomancyFigure,
  val dairaSud: GeomancyFigure,
  val dairaOuest: GeomancyFigure,
  val dairaCenter: GeomancyFigure,
  val inqilabQuartet: List<GeomancyFigure>,
  val bulughSecondaryMothers: List<GeomancyFigure>,
) {
  val quartetBranches: List<QuartetCascadeBranch>
    get() = listOf(feuBranch, airBranch, eauBranch, terreBranch)
}

object ShaklaSynthesisEngine {

  fun compute(
    chart: GeomancyChart,
    figuresByBinary: Map<String, GeomancyFigure>,
    fourEssences: FourEssencesReport,
  ): ShaklaSynthesisReport {
    fun house(num: Int): GeomancyFigure = chart.housesFigures.getValue(num)
    fun add(a: GeomancyFigure, b: GeomancyFigure): GeomancyFigure =
      GeomancyEngine.copulate(a, b, figuresByBinary)

    fun addAll(figs: List<GeomancyFigure>): GeomancyFigure =
      figs.reduce { acc, next -> add(acc, next) }

    fun extractRowAcross(houses: List<Int>, rowIndex: Int): GeomancyFigure {
      val rows = houses.map { h -> house(h).rows[rowIndex] }
      return figuresByBinary.getValue(GeomancyEngine.binaryFromRows(rows))
    }

    // 1. Elemental-Quartet Cascade (Request #9) & Mathematical Proof
    fun buildBranch(
      elem: GeomancyElement,
      h1: Int,
      h2: Int,
      h3: Int,
      h4: Int,
    ): QuartetCascadeBranch {
      val mxA = add(house(h1), house(h2))
      val mxB = add(house(h3), house(h4))
      val mxAB = add(mxA, mxB)
      return QuartetCascadeBranch(
        element = elem,
        houses = listOf(h1, h2, h3, h4),
        mxA = mxA,
        mxB = mxB,
        mxAB = mxAB,
      )
    }

    val feuBranch = buildBranch(GeomancyElement.FEU, 1, 5, 9, 13)
    val airBranch = buildBranch(GeomancyElement.AIR, 2, 6, 10, 14)
    val eauBranch = buildBranch(GeomancyElement.EAU, 3, 7, 11, 15)
    val terreBranch = buildBranch(GeomancyElement.TERRE, 4, 8, 12, 16)

    val mxc1 = add(feuBranch.mxAB, airBranch.mxAB)
    val mxc2 = add(eauBranch.mxAB, terreBranch.mxAB)
    val cascadeFinal16 = add(mxc1, mxc2)

    val sum15Check = addAll((1..15).map { house(it) })
    val rowDotTotals16 = (0..3).map { rIdx ->
      (1..16).sumOf { h -> house(h).rows[rIdx] }
    }
    val rowParity16Figure = figuresByBinary.getValue(
      GeomancyEngine.binaryFromRows(rowDotTotals16.map { total -> if (total % 2 != 0) 1 else 2 })
    )

    val cascadeMathNote =
      "Propriété mathématique vérifiée : comme M9..M15 proviennent des additions de M1..M8, " +
        "la somme des 15 premières maisons (M1⊕…⊕M15) vaut toujours ${sum15Check.traditionalName} (2222, élément neutre). " +
        "Par conséquent, additionner toutes les 16 maisons — en cascade élémentaire ou ligne par ligne (${rowDotTotals16.joinToString("/")}) — " +
        "redonne systématiquement M16 (${cascadeFinal16.traditionalName}). " +
        "En revanche, les 4 sommes partielles mxAB1..4 (Feu ${feuBranch.mxAB.traditionalName}, Air ${airBranch.mxAB.traditionalName}, " +
        "Eau ${eauBranch.mxAB.traditionalName}, Terre ${terreBranch.mxAB.traditionalName}), mxc1 (${mxc1.traditionalName}) et mxc2 (${mxc2.traditionalName}) " +
        "livrent une lecture différenciée de chaque élément."

    // 2. Four Pure Essences Synthesis (Al-Fulak al-Mashhun pp. 77-79, 304)
    val fourEssencesSynthesis = add(
      add(fourEssences.narAlNar, fourEssences.hawaAlHawa),
      add(fourEssences.maAlMa, fourEssences.turabAlTurab),
    )

    // 3. Dominant Open-Element Portrait (Sifat al-Matlub — Al-Fulak p. 246)
    val openDotCounts15 = (0..3).map { rIdx -> (1..15).count { h -> house(h).rows[rIdx] == 1 } }
    val openDotCounts16 = (0..3).map { rIdx -> (1..16).count { h -> house(h).rows[rIdx] == 1 } }
    // Over 15 houses, >= 8 open dots is strictly dominant (> 7.5), yielding zero ties
    val portraitRows = openDotCounts15.map { openCount -> if (openCount >= 8) 1 else 2 }
    val dominantOpenElementPortrait = figuresByBinary.getValue(GeomancyEngine.binaryFromRows(portraitRows))
    val dominantPortraitNote =
      "Méthode d'Al-Fulak al-Mashhun (p. 246) : on compte combien de fois chaque rangée reste ouverte (1 point) " +
        "dans M1..M15 : Feu ${openDotCounts15[0]}/15, Air ${openDotCounts15[1]}/15, Eau ${openDotCounts15[2]}/15, Terre ${openDotCounts15[3]}/15 " +
        "(sur 16 maisons : ${openDotCounts16.joinToString("/")}). Chaque étage atteignant 8/15 ou plus s'ouvre à 1 point, " +
        "formant la Shakla Portrait : ${dominantOpenElementPortrait.traditionalName} (${dominantOpenElementPortrait.binaryCode})."

    // 4. Silsila Diagonal & Inverse Extraction (Manba' p. 10; Al-Fulak pp. 132, 271)
    val silsilaMothersDiag = figuresByBinary.getValue(
      GeomancyEngine.binaryFromRows(listOf(house(1).rows[0], house(2).rows[1], house(3).rows[2], house(4).rows[3]))
    )
    val silsilaInversePartA = figuresByBinary.getValue(
      GeomancyEngine.binaryFromRows(listOf(house(1).rows[3], house(2).rows[2], house(3).rows[1], house(4).rows[0]))
    )
    val silsilaInversePartB = figuresByBinary.getValue(
      GeomancyEngine.binaryFromRows(listOf(house(5).rows[0], house(6).rows[1], house(7).rows[2], house(8).rows[3]))
    )
    val silsilaInverseDaughters = add(silsilaInversePartA, silsilaInversePartB)

    // 5. Awtad / Ma Yali / Sawaqit & Light/Heavy Pillars (Al-Fulak pp. 185, 248)
    val awtadHouses = listOf(1, 4, 7, 10)
    val awtad = addAll(awtadHouses.map { house(it) })
    val maYali = addAll(listOf(2, 5, 8, 11).map { house(it) })
    val sawaqit = addAll(listOf(3, 6, 9, 12).map { house(it) })
    val khafifAwtad = extractRowAcross(awtadHouses, 0)
    val thaqilAwtad = extractRowAcross(awtadHouses, 3)

    // 6. Afrad (Odd Houses) vs Azwaj (Even Houses) — Bulugh Bab 40 & Al-Fulak pp. 218-220
    val afrad = addAll(listOf(1, 3, 5, 7, 9, 11, 13, 15).map { house(it) })
    val azwaj = addAll(listOf(2, 4, 6, 8, 10, 12, 14, 16).map { house(it) })
    val prefersAfradOverAzwaj = (house(13).rows.sum() + house(14).rows.sum()) % 2 != 0

    // 7. Classical Pairs & Verdict Formulas (Al-Fulak pp. 91, 137, 247)
    val basit = add(house(1), house(5))
    val murakkab = add(house(9), house(12))
    val aqibatAlRaml = add(add(house(1), house(12)), add(house(8), house(9)))
    val aqibatAlSail = add(add(house(1), house(7)), add(house(5), house(10)))
    val nutqAlRaml = add(house(13), house(15))

    // 8. Da'irat al-Raml 4 Directions + Center (Al-Fulak pp. 187, 308 & img-5)
    val dairaEst = extractRowAcross(listOf(1, 2, 9, 13), 0)
    val dairaNord = extractRowAcross(listOf(3, 10, 11, 15), 3)
    val dairaSud = extractRowAcross(listOf(4, 5, 6, 16), 2)
    val dairaOuest = extractRowAcross(listOf(7, 8, 12, 14), 1)
    val dairaCenter = add(add(dairaEst, dairaNord), add(dairaSud, dairaOuest))

    // 9. Inqilab Pairs & Bulugh Bab 40 Secondary Mothers {M13, M10, M11, M14}
    val inqilabQuartet = (1..4).map { idx -> add(house(idx), house(idx + 4)) }
    val bulughSecondaryMothers = listOf(13, 10, 11, 14).map { house(it) }

    return ShaklaSynthesisReport(
      feuBranch = feuBranch,
      airBranch = airBranch,
      eauBranch = eauBranch,
      terreBranch = terreBranch,
      mxc1 = mxc1,
      mxc2 = mxc2,
      cascadeFinal16 = cascadeFinal16,
      sum15Check = sum15Check,
      rowDotTotals16 = rowDotTotals16,
      rowParity16Figure = rowParity16Figure,
      cascadeMathNote = cascadeMathNote,
      fourEssencesSynthesis = fourEssencesSynthesis,
      openDotCounts15 = openDotCounts15,
      openDotCounts16 = openDotCounts16,
      dominantOpenElementPortrait = dominantOpenElementPortrait,
      dominantPortraitNote = dominantPortraitNote,
      silsilaMothersDiag = silsilaMothersDiag,
      silsilaInverseDaughters = silsilaInverseDaughters,
      awtad = awtad,
      maYali = maYali,
      sawaqit = sawaqit,
      khafifAwtad = khafifAwtad,
      thaqilAwtad = thaqilAwtad,
      afrad = afrad,
      azwaj = azwaj,
      prefersAfradOverAzwaj = prefersAfradOverAzwaj,
      basit = basit,
      murakkab = murakkab,
      aqibatAlRaml = aqibatAlRaml,
      aqibatAlSail = aqibatAlSail,
      nutqAlRaml = nutqAlRaml,
      dairaEst = dairaEst,
      dairaNord = dairaNord,
      dairaSud = dairaSud,
      dairaOuest = dairaOuest,
      dairaCenter = dairaCenter,
      inqilabQuartet = inqilabQuartet,
      bulughSecondaryMothers = bulughSecondaryMothers,
    )
  }
}
