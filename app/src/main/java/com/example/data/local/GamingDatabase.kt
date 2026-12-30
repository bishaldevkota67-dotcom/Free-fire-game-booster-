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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "gaming_sessions")
data class GamingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameName: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val durationSeconds: Long,
    val startTempC: Float,
    val endTempC: Float,
    val startBatteryPct: Int,
    val endBatteryPct: Int,
    val avgRamPercent: Float
)

@Entity(tableName = "performance_samples")
data class PerformanceSampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestampMillis: Long,
    val ramPercent: Float,
    val batteryTempC: Float,
    val batteryPercent: Int,
    val pingMs: Int?
)

@Dao
interface GamingDao {
    @Query("SELECT * FROM gaming_sessions ORDER BY endedAtMillis DESC LIMIT 30")
    fun observeSessions(): Flow<List<GamingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GamingSessionEntity)

    @Query("DELETE FROM gaming_sessions WHERE id = :id")
    suspend fun deleteSession(id: Int)

    @Query("DELETE FROM gaming_sessions")
    suspend fun clearSessions()

    @Query("SELECT * FROM performance_samples ORDER BY timestampMillis DESC LIMIT 60")
    fun observeRecentSamples(): Flow<List<PerformanceSampleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSample(sample: PerformanceSampleEntity)

    @Query("DELETE FROM performance_samples WHERE id NOT IN (SELECT id FROM performance_samples ORDER BY timestampMillis DESC LIMIT 120)")
    suspend fun trimOldSamples()
}

@Database(
    entities = [GamingSessionEntity::class, PerformanceSampleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GamingDatabase : RoomDatabase() {
    abstract fun gamingDao(): GamingDao

    companion object {
        @Volatile
        private var INSTANCE: GamingDatabase? = null

        fun getInstance(context: Context): GamingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GamingDatabase::class.java,
                    "ff_turbo_booster.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}

class GamingRepository(private val dao: GamingDao) {
    val sessions: Flow<List<GamingSessionEntity>> = dao.observeSessions()
    val recentSamples: Flow<List<PerformanceSampleEntity>> = dao.observeRecentSamples()

    suspend fun saveSession(session: GamingSessionEntity) {
        dao.insertSession(session)
    }

    suspend fun deleteSession(id: Int) {
        dao.deleteSession(id)
    }

    suspend fun clearSessions() {
        dao.clearSessions()
    }

    suspend fun recordSample(sample: PerformanceSampleEntity) {
        dao.insertSample(sample)
        dao.trimOldSamples()
    }
}
