package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.domain.AcademicRank
import com.example.domain.CastingMethod
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyInterpretation
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserGeomancyRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Connexion Google requise pour accéder à Firestore.")
  }

  fun observeProgress(userId: String): Flow<UserProgressDoc> = flow {
    if (userId.isBlank()) {
      emit(UserProgressDoc())
      return@flow
    }
    val path = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(UserProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
              ?: UserProgressDoc(userId = userId)
          } else {
            UserProgressDoc(
              userId = userId,
              displayName = auth.currentUser?.displayName?.take(100) ?: "Apprenti",
            )
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  fun observeReadings(userId: String): Flow<List<SavedReadingDoc>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/readings"
    emitAll(
      db.collection("users").document(userId).collection("readings")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            SavedReadingDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Session utilisateur modifiée." }
      val docRef = db.collection("users").document(uid)
      val snap = docRef.get().await()
      if (!snap.exists()) {
        val safeName = displayName.trim().take(100).ifBlank { "Apprenti" }
        val payload = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "currentRankIndex" to 0L,
          "xp" to 0L,
          "completedModuleIds" to emptyList<String>(),
          "passedQuizRanks" to emptyList<Long>(),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun recordModuleCompleted(
    userId: String,
    moduleId: String,
    xpDelta: Int,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val docRef = db.collection("users").document(uid)
      val snap = docRef.get().await()
      if (!snap.exists()) {
        val safeName = auth.currentUser?.displayName?.trim()?.take(100).orEmpty().ifBlank { "Apprenti" }
        docRef.set(
          mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "currentRankIndex" to 0L,
            "xp" to xpDelta.toLong().coerceIn(0L, 100000L),
            "completedModuleIds" to listOf(moduleId),
            "passedQuizRanks" to emptyList<Long>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        val current = snap.toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
        if (moduleId !in current.completedModuleIds && current.completedModuleIds.size < 40) {
          val updatedModules = (current.completedModuleIds + moduleId).take(40)
          val updatedXp = (current.xp + xpDelta).coerceIn(0L, 100000L)
          docRef.update(
            mapOf(
              "completedModuleIds" to updatedModules,
              "xp" to updatedXp,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun recordQuizPassed(
    userId: String,
    rank: AcademicRank,
    xpBonus: Int = 80,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val docRef = db.collection("users").document(uid)
      val snap = docRef.get().await()
      val current = if (snap.exists()) {
        snap.toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
      } else {
        val safeName = auth.currentUser?.displayName?.trim()?.take(100).orEmpty().ifBlank { "Apprenti" }
        docRef.set(
          mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "currentRankIndex" to 0L,
            "xp" to 0L,
            "completedModuleIds" to emptyList<String>(),
            "passedQuizRanks" to emptyList<Long>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
        UserProgressDoc(userId = uid, displayName = safeName)
      }

      val rankLong = rank.index.toLong()
      val newPassed = if (rankLong in current.passedQuizRanks) {
        current.passedQuizRanks
      } else {
        (current.passedQuizRanks + rankLong).take(10)
      }
      val nextRank = maxOf(current.currentRankIndex, (rank.index + 1).coerceAtMost(6).toLong())
      val newXp = (current.xp + if (rankLong in current.passedQuizRanks) 10L else xpBonus.toLong())
        .coerceIn(0L, 100000L)

      docRef.update(
        mapOf(
          "passedQuizRanks" to newPassed,
          "currentRankIndex" to nextRank,
          "xp" to newXp,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveReading(
    userId: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    castingMethod: CastingMethod,
    customTitle: String = "",
    interpretationNotes: String = "",
    existingReadingId: String? = null,
  ): Result<String> {
    var docPath = "users/$userId/readings"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val collection = db.collection("users").document(uid).collection("readings")
      val docRef = if (!existingReadingId.isNullOrBlank()) {
        collection.document(existingReadingId)
      } else {
        collection.document()
      }
      docPath = docRef.path

      val safeQuestion = interpretation.question.trim().take(240).ifBlank { "Consultation générale" }
      val safeTitle = customTitle.trim().take(100).ifBlank { safeQuestion.take(100) }
      val safeNotes = interpretationNotes.trim().take(4000)
      val safeHouse = interpretation.questionHouse.coerceIn(1, 12).toLong()
      val mothers = chart.mothers.map { it.binaryCode }
      val all16 = (1..16).mapNotNull { chart.housesFigures[it]?.binaryCode }
      require(mothers.size == 4 && all16.size == 16) { "16 maisons requises." }

      val payload = mapOf(
        "userId" to uid,
        "title" to safeTitle,
        "question" to safeQuestion,
        "questionHouse" to safeHouse,
        "taskinName" to interpretation.taskinUsed.name.take(64),
        "castingMethod" to castingMethod.name,
        "mothersBinary" to mothers,
        "allHousesBinary" to all16,
        "judgeName" to chart.judge.traditionalName.take(64),
        "sentenceName" to chart.sentence.traditionalName.take(64),
        "harmonyScore" to interpretation.harmonyScore.coerceIn(0, 100).toLong(),
        "summaryVerdict" to interpretation.compactSummary.take(3000),
        "interpretationNotes" to safeNotes,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveReadingFromLocalData(
    userId: String,
    title: String,
    question: String,
    questionHouse: Int,
    taskinName: String,
    castingMethod: String,
    mothersBinary: List<String>,
    allHousesBinary: List<String>,
    judgeName: String,
    sentenceName: String,
    harmonyScore: Int,
    summaryVerdict: String,
    interpretationNotes: String,
  ): Result<String> {
    var docPath = "users/$userId/readings"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val docRef = db.collection("users").document(uid).collection("readings").document()
      docPath = docRef.path

      val safeQuestion = question.trim().take(240).ifBlank { "Consultation générale" }
      val safeTitle = title.trim().take(100).ifBlank { safeQuestion.take(100) }
      val safeNotes = interpretationNotes.trim().take(4000)
      val safeHouse = questionHouse.coerceIn(1, 12).toLong()
      val safeMethod = CastingMethod.fromName(castingMethod).name
      require(mothersBinary.size == 4) { "4 figures mères requises." }

      val payload = buildMap<String, Any> {
        put("userId", uid)
        put("title", safeTitle)
        put("question", safeQuestion)
        put("questionHouse", safeHouse)
        put("taskinName", taskinName.take(64).ifBlank { "WEST_AFRICAN_BAMANANKAN" })
        put("castingMethod", safeMethod)
        put("mothersBinary", mothersBinary)
        if (allHousesBinary.size == 16) {
          put("allHousesBinary", allHousesBinary)
        }
        put("judgeName", judgeName.take(64).ifBlank { "Juge" })
        put("sentenceName", sentenceName.take(64).ifBlank { "Sentence" })
        put("harmonyScore", harmonyScore.coerceIn(0, 100).toLong())
        put("summaryVerdict", summaryVerdict.take(3000).ifBlank { safeTitle })
        put("interpretationNotes", safeNotes)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateReadingNotes(
    userId: String,
    readingId: String,
    title: String,
    question: String,
    interpretationNotes: String,
  ): Result<Unit> {
    val docPath = "users/$userId/readings/$readingId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      require(readingId.isNotBlank())
      val safeQuestion = question.trim().take(240).ifBlank { "Consultation générale" }
      val safeTitle = title.trim().take(100).ifBlank { safeQuestion.take(100) }
      val safeNotes = interpretationNotes.trim().take(4000)
      db.collection("users").document(uid).collection("readings").document(readingId)
        .update(
          mapOf(
            "title" to safeTitle,
            "question" to safeQuestion,
            "interpretationNotes" to safeNotes,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteReading(userId: String, readingId: String): Result<Unit> {
    val docPath = "users/$userId/readings/$readingId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      require(readingId.isNotBlank())
      db.collection("users").document(uid).collection("readings").document(readingId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observePersonalNotes(userId: String): Flow<List<PersonalNoteDoc>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/notes"
    emitAll(
      db.collection("users").document(userId).collection("notes")
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            PersonalNoteDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun upsertPersonalNote(
    userId: String,
    noteId: String,
    title: String,
    content: String,
    category: String,
    linkedFigureBinary: String,
    linkedReadingTitle: String,
    pinned: Boolean,
  ): Result<String> {
    val safeId = noteId.trim().ifBlank { db.collection("users").document(userId).collection("notes").document().id }
    val docPath = "users/$userId/notes/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val safeTitle = title.trim().take(120).ifBlank { "Réflexion géomantique" }
      val safeContent = content.trim().take(5000).ifBlank { safeTitle }
      val safeCategory = if (category in setOf("SPIRITUEL", "CONSULTATION", "REVE", "SARAKA", "ETUDE")) category else "SPIRITUEL"
      val safeBinary = linkedFigureBinary.trim().let { if (it.length == 4) it else "" }
      val safeReadingTitle = linkedReadingTitle.trim().take(100)

      val docRef = db.collection("users").document(uid).collection("notes").document(safeId)
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists()) {
        val createPayload = mapOf(
          "userId" to uid,
          "title" to safeTitle,
          "content" to safeContent,
          "category" to safeCategory,
          "linkedFigureBinary" to safeBinary,
          "linkedReadingTitle" to safeReadingTitle,
          "pinned" to pinned,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(createPayload).await()
      } else {
        val updatePayload = mapOf(
          "title" to safeTitle,
          "content" to safeContent,
          "category" to safeCategory,
          "linkedFigureBinary" to safeBinary,
          "linkedReadingTitle" to safeReadingTitle,
          "pinned" to pinned,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(updatePayload).await()
      }
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deletePersonalNote(userId: String, noteId: String): Result<Unit> {
    val docPath = "users/$userId/notes/$noteId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      require(noteId.isNotBlank())
      db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
