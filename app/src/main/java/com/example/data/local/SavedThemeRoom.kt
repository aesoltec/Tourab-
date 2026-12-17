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

enum class ThemeSyncStatus(val label: String) {
  LOCAL_ONLY("Local uniquement"),
  PENDING_SYNC("En attente de synchro"),
  SYNCED("Synchronisé Firestore"),
  ;

  companion object {
    fun fromName(raw: String): ThemeSyncStatus =
      entries.firstOrNull { it.name == raw } ?: LOCAL_ONLY
  }
}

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
  val cloudReadingId: String? = null,
  val syncStatus: String = ThemeSyncStatus.LOCAL_ONLY.name,
  val updatedAtMillis: Long = createdAtMillis,
) {
  fun mothersBinaryList(): List<String> =
    mothersBinaryJoined.split(",").map { it.trim() }.filter { it.length == 4 }

  fun allHousesBinaryList(): List<String> =
    allHousesBinaryJoined.split(",").map { it.trim() }.filter { it.length == 4 }

  fun resolvedSyncStatus(): ThemeSyncStatus = ThemeSyncStatus.fromName(syncStatus)
}

@Dao
interface SavedThemeDao {
  @Query("SELECT * FROM saved_themes ORDER BY createdAtMillis DESC")
  fun observeAllThemes(): Flow<List<SavedThemeEntity>>

  @Query("SELECT * FROM saved_themes ORDER BY createdAtMillis DESC")
  suspend fun getAllThemesOnce(): List<SavedThemeEntity>

  @Query("SELECT COUNT(*) FROM saved_themes WHERE syncStatus = 'PENDING_SYNC'")
  fun observePendingSyncCount(): Flow<Int>

  @Query("SELECT * FROM saved_themes WHERE syncStatus = 'PENDING_SYNC' ORDER BY createdAtMillis ASC")
  suspend fun getPendingSyncThemes(): List<SavedThemeEntity>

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

  @Query("SELECT * FROM saved_themes WHERE cloudReadingId = :cloudId LIMIT 1")
  suspend fun getByCloudReadingId(cloudId: String): SavedThemeEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTheme(theme: SavedThemeEntity): Long

  @Query("UPDATE saved_themes SET title = :newTitle, updatedAtMillis = :updatedAtMillis WHERE id = :id")
  suspend fun renameTheme(id: Long, newTitle: String, updatedAtMillis: Long = System.currentTimeMillis())

  @Query("UPDATE saved_themes SET interpretationNotes = :notes, updatedAtMillis = :updatedAtMillis WHERE id = :id")
  suspend fun updateNotes(id: Long, notes: String, updatedAtMillis: Long = System.currentTimeMillis())

  @Query("UPDATE saved_themes SET cloudReadingId = :cloudId, syncStatus = 'SYNCED', updatedAtMillis = :updatedAtMillis WHERE id = :id")
  suspend fun markSynced(id: Long, cloudId: String, updatedAtMillis: Long = System.currentTimeMillis())

  @Query("UPDATE saved_themes SET syncStatus = :status, updatedAtMillis = :updatedAtMillis WHERE id = :id")
  suspend fun updateSyncStatus(id: Long, status: String, updatedAtMillis: Long = System.currentTimeMillis())

  @Query(
    "UPDATE saved_themes " +
      "SET title = :title, question = :question, interpretationNotes = :notes, syncStatus = 'SYNCED', updatedAtMillis = :updatedAtMillis " +
      "WHERE id = :id"
  )
  suspend fun updateFromCloud(
    id: Long,
    title: String,
    question: String,
    notes: String,
    updatedAtMillis: Long,
  )

  @Query("DELETE FROM saved_themes WHERE id = :id")
  suspend fun deleteById(id: Long)
}

class SavedThemeRepository(
  private val dao: SavedThemeDao,
) {
  val allThemes: Flow<List<SavedThemeEntity>> = dao.observeAllThemes()
  val pendingSyncCount: Flow<Int> = dao.observePendingSyncCount()

  fun searchThemes(query: String): Flow<List<SavedThemeEntity>> =
    if (query.isBlank()) allThemes else dao.searchThemes(query.trim())

  suspend fun getById(id: Long): SavedThemeEntity? = dao.getById(id)

  suspend fun getAllThemesOnce(): List<SavedThemeEntity> = dao.getAllThemesOnce()

  suspend fun getPendingSyncThemes(): List<SavedThemeEntity> = dao.getPendingSyncThemes()

  suspend fun saveTheme(
    title: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    method: CastingMethod,
    interpretationNotes: String = "",
    cloudReadingId: String? = null,
    syncStatus: ThemeSyncStatus = ThemeSyncStatus.LOCAL_ONLY,
  ): Long {
    val cleanTitle = title.trim().ifBlank {
      interpretation.question.trim().ifBlank { "Thème M${interpretation.questionHouse}" }
    }
    val cleanNotes = interpretationNotes.trim().take(4000)
    val all16Codes = (1..16).mapNotNull { chart.housesFigures[it]?.binaryCode }.joinToString(",")
    val mothersCodes = chart.mothers.joinToString(",") { it.binaryCode }
    val now = System.currentTimeMillis()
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
      createdAtMillis = now,
      cloudReadingId = cloudReadingId,
      syncStatus = syncStatus.name,
      updatedAtMillis = now,
    )
    return dao.insertTheme(entity)
  }

  suspend fun renameTheme(id: Long, newTitle: String) {
    val clean = newTitle.trim().take(100)
    if (clean.isNotEmpty()) {
      dao.renameTheme(id, clean, System.currentTimeMillis())
    }
  }

  suspend fun updateNotes(id: Long, notes: String) {
    dao.updateNotes(id, notes.trim().take(4000), System.currentTimeMillis())
  }

  suspend fun markSynced(id: Long, cloudReadingId: String) {
    dao.markSynced(id, cloudReadingId, System.currentTimeMillis())
  }

  suspend fun markSyncStatus(id: Long, status: ThemeSyncStatus) {
    dao.updateSyncStatus(id, status.name, System.currentTimeMillis())
  }

  suspend fun updateLinkedThemeFromCloud(
    cloudReadingId: String,
    title: String,
    question: String,
    notes: String,
    remoteUpdatedAtMillis: Long,
  ) {
    val existing = dao.getByCloudReadingId(cloudReadingId) ?: return
    if (existing.resolvedSyncStatus() == ThemeSyncStatus.PENDING_SYNC) return
    val resolvedTitle = title.trim().ifBlank { question.trim() }.take(100)
    val resolvedQuestion = question.trim().take(240).ifBlank { existing.question }
    val resolvedNotes = notes.trim().take(4000)
    if (resolvedTitle != existing.title || resolvedQuestion != existing.question || resolvedNotes != existing.interpretationNotes) {
      if (remoteUpdatedAtMillis >= existing.updatedAtMillis || existing.resolvedSyncStatus() == ThemeSyncStatus.SYNCED) {
        dao.updateFromCloud(
          id = existing.id,
          title = resolvedTitle,
          question = resolvedQuestion,
          notes = resolvedNotes,
          updatedAtMillis = maxOf(remoteUpdatedAtMillis, existing.updatedAtMillis),
        )
      }
    }
  }

  suspend fun deleteTheme(id: Long) {
    dao.deleteById(id)
  }
}
