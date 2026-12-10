package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.domain.CastingMethod
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyInterpretation
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_themes")
data class SavedThemeEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val question: String,
  val questionHouse: Int,
  val taskinName: String,
  val castingMethod: String,
  val mothersBinaryJoined: String,
  val allHousesBinaryJoined: String,
  val judgeName: String,
  val sentenceName: String,
  val harmonyScore: Int,
  val verdictTitle: String,
  val compactSummary: String,
  val interpretationNotes: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
) {
  fun mothersBinaryList(): List<String> =
    mothersBinaryJoined.split(",").map { it.trim() }.filter { it.length == 4 }

  fun allHousesBinaryList(): List<String> =
    allHousesBinaryJoined.split(",").map { it.trim() }.filter { it.length == 4 }
}

@Dao
interface SavedThemeDao {
  @Query("SELECT * FROM saved_themes ORDER BY createdAtMillis DESC")
  fun observeAllThemes(): Flow<List<SavedThemeEntity>>

  @Query(
    "SELECT * FROM saved_themes " +
      "WHERE title LIKE '%' || :query || '%' " +
      "OR question LIKE '%' || :query || '%' " +
      "OR judgeName LIKE '%' || :query || '%' " +
      "OR interpretationNotes LIKE '%' || :query || '%' " +
      "ORDER BY createdAtMillis DESC"
  )
  fun searchThemes(query: String): Flow<List<SavedThemeEntity>>

  @Query("SELECT * FROM saved_themes WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): SavedThemeEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTheme(theme: SavedThemeEntity): Long

  @Query("UPDATE saved_themes SET title = :newTitle WHERE id = :id")
  suspend fun renameTheme(id: Long, newTitle: String)

  @Query("UPDATE saved_themes SET interpretationNotes = :notes WHERE id = :id")
  suspend fun updateNotes(id: Long, notes: String)

  @Query("DELETE FROM saved_themes WHERE id = :id")
  suspend fun deleteById(id: Long)
}

class SavedThemeRepository(
  private val dao: SavedThemeDao,
) {
  val allThemes: Flow<List<SavedThemeEntity>> = dao.observeAllThemes()

  fun searchThemes(query: String): Flow<List<SavedThemeEntity>> =
    if (query.isBlank()) allThemes else dao.searchThemes(query.trim())

  suspend fun saveTheme(
    title: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    method: CastingMethod,
    interpretationNotes: String = "",
  ): Long {
    val cleanTitle = title.trim().ifBlank {
      interpretation.question.trim().ifBlank { "Thème M${interpretation.questionHouse}" }
    }
    val cleanNotes = interpretationNotes.trim().take(4000)
    val all16Codes = (1..16).mapNotNull { chart.housesFigures[it]?.binaryCode }.joinToString(",")
    val mothersCodes = chart.mothers.joinToString(",") { it.binaryCode }
    val entity = SavedThemeEntity(
      title = cleanTitle,
      question = interpretation.question.trim().ifBlank { "Consultation libre" },
      questionHouse = interpretation.questionHouse,
      taskinName = interpretation.taskinUsed.name,
      castingMethod = method.name,
      mothersBinaryJoined = mothersCodes,
      allHousesBinaryJoined = all16Codes,
      judgeName = chart.judge.traditionalName,
      sentenceName = chart.sentence.traditionalName,
      harmonyScore = interpretation.harmonyScore,
      verdictTitle = interpretation.verdictTitle,
      compactSummary = interpretation.compactSummary,
      interpretationNotes = cleanNotes,
      createdAtMillis = System.currentTimeMillis(),
    )
    return dao.insertTheme(entity)
  }

  suspend fun renameTheme(id: Long, newTitle: String) {
    val clean = newTitle.trim()
    if (clean.isNotEmpty()) {
      dao.renameTheme(id, clean)
    }
  }

  suspend fun updateNotes(id: Long, notes: String) {
    dao.updateNotes(id, notes.trim().take(4000))
  }

  suspend fun deleteTheme(id: Long) {
    dao.deleteById(id)
  }
}
