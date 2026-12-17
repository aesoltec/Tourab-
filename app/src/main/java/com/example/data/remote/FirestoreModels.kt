package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProgressDoc(
  val userId: String = "",
  val displayName: String = "",
  val currentRankIndex: Long = 0L,
  val xp: Long = 0L,
  val completedModuleIds: List<String> = emptyList(),
  val passedQuizRanks: List<Long> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedReadingDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val question: String = "",
  val questionHouse: Long = 1L,
  val taskinName: String = "WEST_AFRICAN_BAMANANKAN",
  val castingMethod: String = "QUICK_CAST",
  val mothersBinary: List<String> = emptyList(),
  val allHousesBinary: List<String> = emptyList(),
  val judgeName: String = "",
  val sentenceName: String = "",
  val harmonyScore: Long = 50L,
  val summaryVerdict: String = "",
  val interpretationNotes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PersonalNoteDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val content: String = "",
  val category: String = "SPIRITUEL",
  val linkedFigureBinary: String = "",
  val linkedReadingTitle: String = "",
  val pinned: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

