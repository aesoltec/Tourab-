package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import com.example.domain.CeremonialStage
import com.example.domain.FigureRitualProfile
import com.example.domain.GeomancyRitualCatalog
import com.example.domain.RitualIntentCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Entity(tableName = "ceremonial_stages")
data class CeremonialStageEntity(
  @PrimaryKey val orderIndex: Int,
  val title: String,
  val traditionalLabel: String,
  val summary: String,
  val keyGesturesJoined: String,
)

@Entity(tableName = "ritual_guides")
data class RitualGuideEntity(
  @PrimaryKey val binaryCode: String,
  val figureId: Int,
  val canonicalName: String,
  val categoryName: String,
  val ritualTitle: String,
  val sacredDayAndHour: String,
  val ritualDirectionAndColor: String,
  val aromaticsAndElements: String,
  val sarakaOfferingsJoined: String,
  val ritualStepsJoined: String,
  val invocationTitle: String,
  val traditionalFormula: String,
  val propitiatoryInvocation: String,
  val cautionAndWisdom: String,
)

@Dao
interface RitualGuideDao {
  @Query("SELECT * FROM ritual_guides ORDER BY figureId ASC")
  fun observeAllRituals(): Flow<List<RitualGuideEntity>>

  @Query("SELECT * FROM ceremonial_stages ORDER BY orderIndex ASC")
  fun observeAllStages(): Flow<List<CeremonialStageEntity>>

  @Query("SELECT COUNT(*) FROM ritual_guides")
  fun observeRitualCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM ritual_guides")
  suspend fun countRituals(): Int

  @Query("SELECT COUNT(*) FROM ceremonial_stages")
  suspend fun countStages(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRituals(rituals: List<RitualGuideEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStages(stages: List<CeremonialStageEntity>)

  @Transaction
  suspend fun seedRitualDatabase(
    stages: List<CeremonialStageEntity>,
    rituals: List<RitualGuideEntity>,
  ) {
    insertStages(stages)
    insertRituals(rituals)
  }
}

class RitualGuideRepository(
  private val dao: RitualGuideDao,
) {
  private val seedMutex = Mutex()

  val allRituals: Flow<List<FigureRitualProfile>> =
    dao.observeAllRituals().map { list -> list.map { it.toDomain() } }

  val ceremonialStages: Flow<List<CeremonialStage>> =
    dao.observeAllStages().map { list -> list.map { it.toDomain() } }

  val cachedRitualCount: Flow<Int> = dao.observeRitualCount()

  suspend fun ensureSeeded() {
    seedMutex.withLock {
      withContext(Dispatchers.IO) {
        val ritualCount = dao.countRituals()
        val stageCount = dao.countStages()
        if (ritualCount >= 16 && stageCount >= 4) return@withContext
        val stages = GeomancyRitualCatalog.ceremonialProtocol.map { it.toEntity() }
        val rituals = GeomancyRitualCatalog.allRituals.map { it.toEntity() }
        dao.seedRitualDatabase(stages = stages, rituals = rituals)
      }
    }
  }

  private fun CeremonialStage.toEntity(): CeremonialStageEntity =
    CeremonialStageEntity(
      orderIndex = order,
      title = title,
      traditionalLabel = traditionalLabel,
      summary = summary,
      keyGesturesJoined = keyGestures.joinToString("\n"),
    )

  private fun CeremonialStageEntity.toDomain(): CeremonialStage =
    CeremonialStage(
      order = orderIndex,
      title = title,
      traditionalLabel = traditionalLabel,
      summary = summary,
      keyGestures = keyGesturesJoined.split("\n").filter { it.isNotBlank() },
    )

  private fun FigureRitualProfile.toEntity(): RitualGuideEntity =
    RitualGuideEntity(
      binaryCode = binaryCode,
      figureId = figureId,
      canonicalName = canonicalName,
      categoryName = category.name,
      ritualTitle = ritualTitle,
      sacredDayAndHour = sacredDayAndHour,
      ritualDirectionAndColor = ritualDirectionAndColor,
      aromaticsAndElements = aromaticsAndElements,
      sarakaOfferingsJoined = sarakaOfferings.joinToString("\n"),
      ritualStepsJoined = ritualSteps.joinToString("\n"),
      invocationTitle = invocationTitle,
      traditionalFormula = traditionalFormula,
      propitiatoryInvocation = propitiatoryInvocation,
      cautionAndWisdom = cautionAndWisdom,
    )

  private fun RitualGuideEntity.toDomain(): FigureRitualProfile =
    FigureRitualProfile(
      binaryCode = binaryCode,
      figureId = figureId,
      canonicalName = canonicalName,
      category = RitualIntentCategory.entries.firstOrNull { it.name == categoryName }
        ?: RitualIntentCategory.PROTECTION_APAISEMENT,
      ritualTitle = ritualTitle,
      sacredDayAndHour = sacredDayAndHour,
      ritualDirectionAndColor = ritualDirectionAndColor,
      aromaticsAndElements = aromaticsAndElements,
      sarakaOfferings = sarakaOfferingsJoined.split("\n").filter { it.isNotBlank() },
      ritualSteps = ritualStepsJoined.split("\n").filter { it.isNotBlank() },
      invocationTitle = invocationTitle,
      traditionalFormula = traditionalFormula,
      propitiatoryInvocation = propitiatoryInvocation,
      cautionAndWisdom = cautionAndWisdom,
    )
}
