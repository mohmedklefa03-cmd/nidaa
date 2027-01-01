package ly.nidaa.app.data.local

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

@Entity(
    tableName = "adhkar_progress",
    primaryKeys = ["dateKey", "dhikrId"]
)
data class AdhkarProgressEntity(
    val dateKey: String,
    val dhikrId: String,
    val currentCount: Int,
    val completed: Boolean
)

@Entity(tableName = "alarm_audit_log")
data class AlarmAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val eventType: String,
    val label: String,
    val triggerAtMillis: Long,
    val status: String
)

@Dao
interface AdhkarProgressDao {
    @Query("SELECT * FROM adhkar_progress WHERE dateKey = :dateKey")
    fun observeForDate(dateKey: String): Flow<List<AdhkarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AdhkarProgressEntity)

    @Query("DELETE FROM adhkar_progress WHERE dateKey = :dateKey AND dhikrId = :dhikrId")
    suspend fun resetOne(dateKey: String, dhikrId: String)

    @Query("DELETE FROM adhkar_progress WHERE dateKey = :dateKey AND dhikrId IN (:dhikrIds)")
    suspend fun resetCategory(dateKey: String, dhikrIds: List<String>)

    @Query("DELETE FROM adhkar_progress WHERE dateKey < :cutoffDateKey")
    suspend fun pruneOlderThan(cutoffDateKey: String)
}

@Dao
interface AlarmAuditLogDao {
    @Query("SELECT * FROM alarm_audit_log ORDER BY timestampMillis DESC LIMIT 30")
    fun observeLatest(): Flow<List<AlarmAuditLogEntity>>

    @Insert
    suspend fun insert(entry: AlarmAuditLogEntity)

    @Query(
        "DELETE FROM alarm_audit_log WHERE id NOT IN (" +
            "SELECT id FROM alarm_audit_log ORDER BY timestampMillis DESC LIMIT 30)"
    )
    suspend fun trimToLatest30()
}

@Database(
    entities = [AdhkarProgressEntity::class, AlarmAuditLogEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NidaaDatabase : RoomDatabase() {
    abstract fun adhkarProgressDao(): AdhkarProgressDao
    abstract fun alarmAuditLogDao(): AlarmAuditLogDao

    companion object {
        @Volatile
        private var instance: NidaaDatabase? = null

        fun getInstance(context: Context): NidaaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NidaaDatabase::class.java,
                    "nidaa_offline.db"
                ).build().also { instance = it }
            }
    }
}
