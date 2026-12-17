package com.example.domain

data class StructuredReadingNotes(
  val contextTags: List<String> = emptyList(),
  val castingContext: String = "",
  val spiritualReflection: String = "",
  val generalNotes: String = "",
) {
  fun isEmpty(): Boolean =
    contextTags.isEmpty() &&
      castingContext.isBlank() &&
      spiritualReflection.isBlank() &&
      generalNotes.isBlank()

  fun toFormattedString(maxLength: Int = 4000): String = format(this, maxLength)

  fun previewLine(): String {
    val parts = buildList {
      if (contextTags.isNotEmpty()) add(contextTags.joinToString(" · "))
      if (castingContext.isNotBlank()) add("Contexte : ${castingContext.trim()}")
      if (spiritualReflection.isNotBlank()) add("Réflexion : ${spiritualReflection.trim()}")
      if (generalNotes.isNotBlank()) add(generalNotes.trim())
    }
    return parts.joinToString(" | ")
  }

  companion object {
    val defaultContextTags: List<String> = listOf(
      "Prière / Méditation",
      "Aube / Matin",
      "Soir / Nuit",
      "Rêve / Signe",
      "Décision majeure",
      "Voyage",
      "Relations",
      "Travail / Commerce",
    )

    private const val HEADER_TAGS = "[Mots-clés contexte]"
    private const val HEADER_CONTEXT = "[Contexte du tirage]"
    private const val HEADER_SPIRITUAL = "[Réflexions spirituelles]"
    private const val HEADER_NOTES = "[Notes & Suites]"

    fun format(notes: StructuredReadingNotes, maxLength: Int = 4000): String {
      val sections = buildList {
        if (notes.contextTags.isNotEmpty()) {
          add("$HEADER_TAGS\n${notes.contextTags.joinToString(" • ")}")
        }
        if (notes.castingContext.isNotBlank()) {
          add("$HEADER_CONTEXT\n${notes.castingContext.trim()}")
        }
        if (notes.spiritualReflection.isNotBlank()) {
          add("$HEADER_SPIRITUAL\n${notes.spiritualReflection.trim()}")
        }
        if (notes.generalNotes.isNotBlank()) {
          add("$HEADER_NOTES\n${notes.generalNotes.trim()}")
        }
      }
      return sections.joinToString("\n\n").take(maxLength)
    }

    fun parse(raw: String): StructuredReadingNotes {
      val trimmed = raw.trim()
      if (trimmed.isEmpty()) return StructuredReadingNotes()

      val hasStructuredHeaders = trimmed.contains(HEADER_TAGS) ||
        trimmed.contains(HEADER_CONTEXT) ||
        trimmed.contains(HEADER_SPIRITUAL) ||
        trimmed.contains(HEADER_NOTES)

      if (!hasStructuredHeaders) {
        return StructuredReadingNotes(generalNotes = trimmed)
      }

      var currentSection: String? = null
      val tagsBuf = StringBuilder()
      val contextBuf = StringBuilder()
      val spiritualBuf = StringBuilder()
      val notesBuf = StringBuilder()

      trimmed.lineSequence().forEach { line ->
        when (line.trim()) {
          HEADER_TAGS -> currentSection = HEADER_TAGS
          HEADER_CONTEXT -> currentSection = HEADER_CONTEXT
          HEADER_SPIRITUAL -> currentSection = HEADER_SPIRITUAL
          HEADER_NOTES -> currentSection = HEADER_NOTES
          else -> {
            val target = when (currentSection) {
              HEADER_TAGS -> tagsBuf
              HEADER_CONTEXT -> contextBuf
              HEADER_SPIRITUAL -> spiritualBuf
              HEADER_NOTES -> notesBuf
              else -> notesBuf
            }
            if (target.isNotEmpty()) target.append('\n')
            target.append(line)
          }
        }
      }

      val parsedTags = tagsBuf.toString()
        .split("•", ",", "\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()

      return StructuredReadingNotes(
        contextTags = parsedTags,
        castingContext = contextBuf.toString().trim(),
        spiritualReflection = spiritualBuf.toString().trim(),
        generalNotes = notesBuf.toString().trim(),
      )
    }
  }
}
