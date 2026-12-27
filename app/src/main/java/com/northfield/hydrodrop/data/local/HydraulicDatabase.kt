package com.northfield.hydrodrop.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.hydrodrop.domain.HydraulicJobInput
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "hydraulic_jobs")
data class HydraulicJobEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val payloadJson: String,
    val totalWsfu: Double,
    val totalDfu: Double,
    val recommendedSizeLabel: String,
    val updatedAtEpochMs: Long,
    val syncedAtEpochMs: Long = 0L,
)

@Dao
interface HydraulicJobDao {
    @Query("SELECT * FROM hydraulic_jobs ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<HydraulicJobEntity>>

    @Query("SELECT * FROM hydraulic_jobs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HydraulicJobEntity?

    @Upsert
    suspend fun upsert(entity: HydraulicJobEntity)

    @Query("DELETE FROM hydraulic_jobs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM hydraulic_jobs")
    suspend fun count(): Int
}

@Database(
    entities = [HydraulicJobEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class HydroDropDatabase : RoomDatabase() {
    abstract fun jobDao(): HydraulicJobDao

    companion object {
        @Volatile
        private var instance: HydroDropDatabase? = null

        fun getInstance(context: Context): HydroDropDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HydroDropDatabase::class.java,
                    "hydrodrop.db",
                ).build().also { instance = it }
            }
        }
    }
}

object JobJsonCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(input: HydraulicJobInput): String = json.encodeToString(input)

    fun decode(raw: String): HydraulicJobInput? = runCatching {
        json.decodeFromString<HydraulicJobInput>(raw)
    }.getOrNull()
}
