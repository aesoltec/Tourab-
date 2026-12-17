package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.remote.SavedReadingDoc
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Date

@Entity(tableName = "cached_cloud_readings")
data class CachedReadingEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val title: String,
  val question: String,
  val questionHouse: Long,
  val taskinName: String,
  val castingMethod: String,
  val mothersBinaryJoined: String,
  val allHousesBinaryJoined: String,
  val judgeName: String,
  val sentenceName: String,
  val harmonyScore: Long,
  val summaryVerdict: String,
  val interpretationNotes: String,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
  val cachedAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface CachedReadingDao {
  @Query("SELECT * FROM cached_cloud_readings WHERE userId = :userId ORDER BY createdAtMillis DESC")
  fun observeReadingsForUser(userId: String): Flow<List<CachedReadingEntity>>

  @Query("SELECT COUNT(*) FROM cached_cloud_readings WHERE userId = :userId")
  fun observeCountForUser(userId: String): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReadings(readings: List<CachedReadingEntity>)

  @Query("DELETE FROM cached_cloud_readings WHERE userId = :userId")
  suspend fun clearUserCache(userId: String)

  @Query("DELETE FROM cached_cloud_readings WHERE id = :readingId")
  suspend fun deleteById(readingId: String)

  @Transaction
  suspend fun replaceUserCache(userId: String, readings: List<CachedReadingEntity>) {
    clearUserCache(userId)
    if (readings.isNotEmpty()) {
      insertReadings(readings)
    }
  }
}

class CachedReadingRepository(
  private val dao: CachedReadingDao,
) {
  fun observeCachedReadings(userId: String): Flow<List<SavedReadingDoc>> =
    if (userId.isBlank()) {
      flowOf(emptyList())
    } else {
      dao.observeReadingsForUser(userId).map { list -> list.map { it.toSavedReadingDoc() } }
    }

  fun observeCachedCount(userId: String): Flow<Int> =
    if (userId.isBlank()) flowOf(0) else dao.observeCountForUser(userId)

  suspend fun syncFromCloud(userId: String, docs: List<SavedReadingDoc>) {
    if (userId.isBlank()) return
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      val entities = docs.filter { it.id.isNotBlank() }.map { doc ->
        doc.toCachedEntity(fallbackUserId = userId, cachedAtMillis = now)
      }
      dao.replaceUserCache(userId, entities)
    }
  }

  suspend fun deleteCachedReading(readingId: String) {
    if (readingId.isBlank()) return
    withContext(Dispatchers.IO) {
      dao.deleteById(readingId)
    }
  }

  private fun SavedReadingDoc.toCachedEntity(
    fallbackUserId: String,
    cachedAtMillis: Long,
  ): CachedReadingEntity = CachedReadingEntity(
    id = id,
    userId = userId.ifBlank { fallbackUserId },
    title = title,
    question = question,
    questionHouse = questionHouse,
    taskinName = taskinName,
    castingMethod = castingMethod,
    mothersBinaryJoined = mothersBinary.joinToString(","),
    allHousesBinaryJoined = allHousesBinary.joinToString(","),
    judgeName = judgeName,
    sentenceName = sentenceName,
    harmonyScore = harmonyScore,
    summaryVerdict = summaryVerdict,
    interpretationNotes = interpretationNotes,
    createdAtMillis = createdAt?.toDate()?.time ?: cachedAtMillis,
    updatedAtMillis = updatedAt?.toDate()?.time ?: cachedAtMillis,
    cachedAtMillis = cachedAtMillis,
  )

  private fun CachedReadingEntity.toSavedReadingDoc(): SavedReadingDoc = SavedReadingDoc(
    id = id,
    userId = userId,
    title = title,
    question = question,
    questionHouse = questionHouse,
    taskinName = taskinName,
    castingMethod = castingMethod,
    mothersBinary = mothersBinaryJoined.split(",").map { it.trim() }.filter { it.length == 4 },
    allHousesBinary = allHousesBinaryJoined.split(",").map { it.trim() }.filter { it.length == 4 },
    judgeName = judgeName,
    sentenceName = sentenceName,
    harmonyScore = harmonyScore,
    summaryVerdict = summaryVerdict,
    interpretationNotes = interpretationNotes,
    createdAt = Timestamp(Date(createdAtMillis)),
    updatedAt = Timestamp(Date(updatedAtMillis)),
  )
}
