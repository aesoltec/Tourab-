package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.example.domain.FigureNature
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Entity(tableName = "geomancy_figures")
data class FigureEntity(
  @PrimaryKey val id: Int,
  val restingHouse: Int,
  val traditionalName: String,
  val bamanankanAliases: String,
  val classicalName: String,
  val binaryCode: String,
  val row1Feu: Int,
  val row2Air: Int,
  val row3Eau: Int,
  val row4Terre: Int,
  val element: String,
  val polarity: String,
  val nature: String,
  val direction: String,
  val planet: String,
  val symbolColor: String,
  val keywordsJoined: String,
  val deepMeaning: String,
  val traditionalSacrifice: String,
)

@Entity(tableName = "geomancy_houses")
data class HouseEntity(
  @PrimaryKey val number: Int,
  val traditionalName: String,
  val domain: String,
  val element: String,
  val description: String,
)

@Entity(
  tableName = "figure_house_roles",
  primaryKeys = ["figureId", "houseNumber"],
)
data class FigureHouseRoleEntity(
  val figureId: Int,
  val houseNumber: Int,
  val interpretation: String,
)

@Dao
interface GeomancyDao {
  @Query("SELECT * FROM geomancy_figures ORDER BY restingHouse ASC")
  fun observeAllFigures(): Flow<List<FigureEntity>>

  @Query("SELECT * FROM geomancy_houses ORDER BY number ASC")
  fun observeAllHouses(): Flow<List<HouseEntity>>

  @Query("SELECT * FROM figure_house_roles")
  fun observeAllHouseRoles(): Flow<List<FigureHouseRoleEntity>>

  @Query("SELECT * FROM figure_house_roles WHERE figureId = :figureId ORDER BY houseNumber ASC")
  fun observeRolesForFigure(figureId: Int): Flow<List<FigureHouseRoleEntity>>

  @Query("SELECT * FROM figure_house_roles WHERE figureId = :figureId AND houseNumber = :houseNumber LIMIT 1")
  suspend fun getRoleForFigureInHouse(figureId: Int, houseNumber: Int): FigureHouseRoleEntity?

  @Query("SELECT COUNT(*) FROM geomancy_figures")
  suspend fun countFigures(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFigures(figures: List<FigureEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHouses(houses: List<HouseEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHouseRoles(roles: List<FigureHouseRoleEntity>)

  @Transaction
  suspend fun seedDatabase(
    figures: List<FigureEntity>,
    houses: List<HouseEntity>,
    roles: List<FigureHouseRoleEntity>,
  ) {
    insertHouses(houses)
    insertFigures(figures)
    insertHouseRoles(roles)
  }
}

@Database(
  entities = [FigureEntity::class, HouseEntity::class, FigureHouseRoleEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class GeomancyRoomDatabase : RoomDatabase() {
  abstract fun geomancyDao(): GeomancyDao

  companion object {
    @Volatile private var INSTANCE: GeomancyRoomDatabase? = null

    fun getInstance(context: Context): GeomancyRoomDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          GeomancyRoomDatabase::class.java,
          "geomancy_sahel_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}

class GeomancyCatalogRepository(
  private val context: Context,
  private val dao: GeomancyDao = GeomancyRoomDatabase.getInstance(context).geomancyDao(),
) {
  private val seedMutex = Mutex()
  @Volatile private var cachedJsonPreview: String? = null

  suspend fun ensureSeeded() {
    seedMutex.withLock {
      if (dao.countFigures() >= 16) return
      withContext(Dispatchers.IO) {
        val rawJson = context.assets.open("geomancy_16_figures.json").bufferedReader().use { it.readText() }
        cachedJsonPreview = rawJson
        val root = JSONObject(rawJson)

        val houseJsonArray = root.getJSONArray("houses")
        val houses = buildList {
          for (i in 0 until houseJsonArray.length()) {
            val obj = houseJsonArray.getJSONObject(i)
            add(
              HouseEntity(
                number = obj.getInt("number"),
                traditionalName = obj.getString("traditionalName"),
                domain = obj.getString("domain"),
                element = obj.getString("element"),
                description = obj.getString("description"),
              )
            )
          }
        }

        val figuresJsonArray = root.getJSONArray("figures")
        val figures = mutableListOf<FigureEntity>()
        val roles = mutableListOf<FigureHouseRoleEntity>()

        for (i in 0 until figuresJsonArray.length()) {
          val obj = figuresJsonArray.getJSONObject(i)
          val id = obj.getInt("id")
          val rowsArr = obj.getJSONArray("rows")
          val keywordsArr = obj.getJSONArray("keywords")
          val keywordsList = buildList {
            for (k in 0 until keywordsArr.length()) add(keywordsArr.getString(k))
          }

          figures.add(
            FigureEntity(
              id = id,
              restingHouse = obj.getInt("restingHouse"),
              traditionalName = obj.getString("traditionalName"),
              bamanankanAliases = obj.getString("bamanankanAliases"),
              classicalName = obj.getString("classicalName"),
              binaryCode = obj.getString("binaryCode"),
              row1Feu = rowsArr.getInt(0),
              row2Air = rowsArr.getInt(1),
              row3Eau = rowsArr.getInt(2),
              row4Terre = rowsArr.getInt(3),
              element = obj.getString("element"),
              polarity = obj.getString("polarity"),
              nature = obj.getString("nature"),
              direction = obj.getString("direction"),
              planet = obj.getString("planet"),
              symbolColor = obj.getString("symbolColor"),
              keywordsJoined = keywordsList.joinToString("|"),
              deepMeaning = obj.getString("deepMeaning"),
              traditionalSacrifice = obj.getString("traditionalSacrifice"),
            )
          )

          val rolesObj = obj.getJSONObject("houseRoles")
          for (h in 1..12) {
            roles.add(
              FigureHouseRoleEntity(
                figureId = id,
                houseNumber = h,
                interpretation = rolesObj.getString(h.toString()),
              )
            )
          }
        }

        dao.seedDatabase(figures = figures, houses = houses, roles = roles)
      }
    }
  }

  fun observeFiguresWithRoles(): Flow<List<GeomancyFigure>> =
    combine(dao.observeAllFigures(), dao.observeAllHouseRoles()) { figures, allRoles ->
      val rolesByFigure = allRoles.groupBy { it.figureId }
      figures.map { entity ->
        val roleMap = rolesByFigure[entity.id]
          ?.associate { it.houseNumber to it.interpretation }
          ?: emptyMap()
        entity.toDomain(roleMap)
      }
    }

  fun observeHouses(): Flow<List<GeomancyHouse>> =
    dao.observeAllHouses().map { list -> list.map { it.toDomain() } }

  suspend fun readRawDatabaseJson(): String =
    cachedJsonPreview ?: withContext(Dispatchers.IO) {
      context.assets.open("geomancy_16_figures.json").bufferedReader().use { it.readText() }
        .also { cachedJsonPreview = it }
    }

  private fun FigureEntity.toDomain(roles: Map<Int, String>): GeomancyFigure =
    GeomancyFigure(
      id = id,
      restingHouse = restingHouse,
      traditionalName = traditionalName,
      bamanankanAliases = bamanankanAliases,
      classicalName = classicalName,
      binaryCode = binaryCode,
      rows = listOf(row1Feu, row2Air, row3Eau, row4Terre),
      element = GeomancyElement.fromLabel(element),
      polarity = polarity,
      nature = FigureNature.fromLabel(nature),
      direction = direction,
      planet = planet,
      symbolColor = symbolColor,
      keywords = keywordsJoined.split("|").filter { it.isNotBlank() },
      deepMeaning = deepMeaning,
      traditionalSacrifice = traditionalSacrifice,
      houseRoles = roles,
    )

  private fun HouseEntity.toDomain(): GeomancyHouse =
    GeomancyHouse(
      number = number,
      traditionalName = traditionalName,
      domain = domain,
      element = GeomancyElement.fromLabel(element),
      description = description,
    )
}
