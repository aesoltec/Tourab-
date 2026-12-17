package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.remote.PersonalNoteDoc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

enum class PersonalNoteCategory(val label: String) {
  SPIRITUEL("Spirituel"),
  CONSULTATION("Consultation"),
  REVE("Rêve / Signe"),
  SARAKA("Saraka / Offrande"),
  ETUDE("Étude"),
  ;

  companion object {
    fun fromName(raw: String): PersonalNoteCategory =
      entries.firstOrNull { it.name == raw } ?: SPIRITUEL
  }
}

@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
  @PrimaryKey val localId: String,
  val userId: String = "",
  val title: String,
  val content: String,
  val category: String = PersonalNoteCategory.SPIRITUEL.name,
  val linkedFigureBinary: String = "",
  val linkedReadingTitle: String = "",
  val pinned: Boolean = false,
  val syncStatus: String = ThemeSyncStatus.LOCAL_ONLY.name,
  val pendingDelete: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  fun resolvedCategory(): PersonalNoteCategory = PersonalNoteCategory.fromName(category)
  fun resolvedSyncStatus(): ThemeSyncStatus = ThemeSyncStatus.fromName(syncStatus)
}

@Dao
interface PersonalNoteDao {
  @Query("SELECT * FROM personal_notes WHERE pendingDelete = 0 ORDER BY pinned DESC, updatedAtMillis DESC")
  fun observeActiveNotes(): Flow<List<PersonalNoteEntity>>

  @Query("SELECT COUNT(*) FROM personal_notes WHERE syncStatus = 'PENDING_SYNC' OR pendingDelete = 1")
  fun observePendingSyncCount(): Flow<Int>

  @Query("SELECT * FROM personal_notes WHERE localId = :localId LIMIT 1")
  suspend fun getById(localId: String): PersonalNoteEntity?

  @Query("SELECT * FROM personal_notes WHERE pendingDelete = 0 AND (syncStatus = 'PENDING_SYNC' OR syncStatus = 'LOCAL_ONLY') ORDER BY updatedAtMillis ASC")
  suspend fun getPendingOrLocalNotes(): List<PersonalNoteEntity>

  @Query("SELECT * FROM personal_notes WHERE pendingDelete = 0 AND syncStatus = 'PENDING_SYNC' ORDER BY updatedAtMillis ASC")
  suspend fun getPendingPushNotes(): List<PersonalNoteEntity>

  @Query("SELECT * FROM personal_notes WHERE pendingDelete = 1 ORDER BY updatedAtMillis ASC")
  suspend fun getPendingDeleteNotes(): List<PersonalNoteEntity>

  @Query("SELECT * FROM personal_notes WHERE pendingDelete = 0 AND syncStatus = 'SYNCED' AND userId = :userId")
  suspend fun getSyncedNotesForUser(userId: String): List<PersonalNoteEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(note: PersonalNoteEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(notes: List<PersonalNoteEntity>)

  @Query("UPDATE personal_notes SET userId = :userId, syncStatus = 'SYNCED', updatedAtMillis = :updatedAtMillis WHERE localId = :localId")
  suspend fun markSynced(localId: String, userId: String, updatedAtMillis: Long = System.currentTimeMillis())

  @Query("UPDATE personal_notes SET pendingDelete = 1, syncStatus = 'PENDING_SYNC', updatedAtMillis = :updatedAtMillis WHERE localId = :localId")
  suspend fun markPendingDelete(localId: String, updatedAtMillis: Long = System.currentTimeMillis())

  @Query("DELETE FROM personal_notes WHERE localId = :localId")
  suspend fun deleteById(localId: String)

  @Transaction
  suspend fun applyRemoteSnapshot(
    upserts: List<PersonalNoteEntity>,
    deleteIds: List<String>,
  ) {
    if (upserts.isNotEmpty()) upsertAll(upserts)
    deleteIds.forEach { deleteById(it) }
  }
}

class PersonalNoteRepository(
  private val dao: PersonalNoteDao,
) {
  val activeNotes: Flow<List<PersonalNoteEntity>> = dao.observeActiveNotes()
  val pendingSyncCount: Flow<Int> = dao.observePendingSyncCount()

  suspend fun saveOrUpdateNote(
    existingId: String?,
    userId: String,
    title: String,
    content: String,
    category: PersonalNoteCategory,
    linkedFigureBinary: String,
    linkedReadingTitle: String,
    pinned: Boolean,
    markPendingIfSignedIn: Boolean = true,
  ): PersonalNoteEntity = withContext(Dispatchers.IO) {
    val cleanTitle = title.trim().take(120).ifBlank { "Réflexion géomantique" }
    val cleanContent = content.trim().take(5000)
    val existing = existingId?.let { dao.getById(it) }
    val now = System.currentTimeMillis()
    val resolvedId = existing?.localId ?: UUID.randomUUID().toString().replace("-", "").take(24)
    val nextStatus = when {
      userId.isNotBlank() && markPendingIfSignedIn -> ThemeSyncStatus.PENDING_SYNC.name
      userId.isBlank() -> ThemeSyncStatus.LOCAL_ONLY.name
      else -> existing?.syncStatus ?: ThemeSyncStatus.LOCAL_ONLY.name
    }
    val entity = PersonalNoteEntity(
      localId = resolvedId,
      userId = userId.ifBlank { existing?.userId.orEmpty() },
      title = cleanTitle,
      content = cleanContent,
      category = category.name,
      linkedFigureBinary = linkedFigureBinary.trim().take(4),
      linkedReadingTitle = linkedReadingTitle.trim().take(100),
      pinned = pinned,
      syncStatus = nextStatus,
      pendingDelete = false,
      createdAtMillis = existing?.createdAtMillis ?: now,
      updatedAtMillis = now,
    )
    dao.upsert(entity)
    entity
  }

  suspend fun togglePinned(localId: String, hasSignedInAccount: Boolean): PersonalNoteEntity? = withContext(Dispatchers.IO) {
    val existing = dao.getById(localId) ?: return@withContext null
    val updated = existing.copy(
      pinned = !existing.pinned,
      syncStatus = if (hasSignedInAccount) ThemeSyncStatus.PENDING_SYNC.name else existing.syncStatus,
      updatedAtMillis = System.currentTimeMillis(),
    )
    dao.upsert(updated)
    updated
  }

  suspend fun markDeleted(localId: String, hasSignedInAccount: Boolean): Boolean = withContext(Dispatchers.IO) {
    val existing = dao.getById(localId) ?: return@withContext false
    if (hasSignedInAccount && existing.syncStatus == ThemeSyncStatus.SYNCED.name) {
      dao.markPendingDelete(localId, System.currentTimeMillis())
      true // needs remote delete
    } else {
      dao.deleteById(localId)
      false
    }
  }

  suspend fun getPendingPushNotes(): List<PersonalNoteEntity> = withContext(Dispatchers.IO) {
    dao.getPendingPushNotes()
  }

  suspend fun getAllUnsyncedNotes(): List<PersonalNoteEntity> = withContext(Dispatchers.IO) {
    dao.getPendingOrLocalNotes()
  }

  suspend fun getPendingDeleteNotes(): List<PersonalNoteEntity> = withContext(Dispatchers.IO) {
    dao.getPendingDeleteNotes()
  }

  suspend fun markSynced(localId: String, userId: String) = withContext(Dispatchers.IO) {
    dao.markSynced(localId, userId, System.currentTimeMillis())
  }

  suspend fun hardDelete(localId: String) = withContext(Dispatchers.IO) {
    dao.deleteById(localId)
  }

  suspend fun mergeFromRemote(userId: String, remoteDocs: List<PersonalNoteDoc>) = withContext(Dispatchers.IO) {
    if (userId.isBlank()) return@withContext
    val upserts = mutableListOf<PersonalNoteEntity>()
    val remoteIds = remoteDocs.map { it.id }.toSet()

    for (doc in remoteDocs) {
      if (doc.id.isBlank()) continue
      val local = dao.getById(doc.id)
      if (local != null && (local.pendingDelete || local.syncStatus == ThemeSyncStatus.PENDING_SYNC.name)) {
        continue
      }
      val remoteCreated = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis()
      val remoteUpdated = doc.updatedAt?.toDate()?.time ?: remoteCreated
      upserts += PersonalNoteEntity(
        localId = doc.id,
        userId = doc.userId.ifBlank { userId },
        title = doc.title,
        content = doc.content,
        category = doc.category,
        linkedFigureBinary = doc.linkedFigureBinary,
        linkedReadingTitle = doc.linkedReadingTitle,
        pinned = doc.pinned,
        syncStatus = ThemeSyncStatus.SYNCED.name,
        pendingDelete = false,
        createdAtMillis = local?.createdAtMillis ?: remoteCreated,
        updatedAtMillis = remoteUpdated,
      )
    }

    val existingSynced = dao.getSyncedNotesForUser(userId)
    val deletedRemotelyIds = existingSynced
      .filter { it.localId !in remoteIds }
      .map { it.localId }

    dao.applyRemoteSnapshot(upserts = upserts, deleteIds = deletedRemotelyIds)
  }
}
