package com.companion.assist.data.local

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

@Entity(tableName = "draft_notes")
data class DraftNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "matchup_counters")
data class MatchupCounter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opponent: String,
    val counter: String,
    val reason: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sessions")
data class GameSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val wins: Int,
    val losses: Int,
    val note: String
)

@Entity(tableName = "remote_cache")
data class CachedData(
    @PrimaryKey val key: String,
    val json: String,
    val fetchedAt: Long
)

@Dao
interface CompanionDao {
    @Query("SELECT * FROM draft_notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<DraftNote>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: DraftNote)
    @Query("DELETE FROM draft_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("SELECT * FROM matchup_counters ORDER BY updatedAt DESC")
    fun observeCounters(): Flow<List<MatchupCounter>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCounter(counter: MatchupCounter)
    @Query("DELETE FROM matchup_counters WHERE id = :id")
    suspend fun deleteCounter(id: Long)

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun observeSessions(): Flow<List<GameSession>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: GameSession)

    @Query("SELECT * FROM remote_cache WHERE `key` = :key LIMIT 1")
    suspend fun getCache(key: String): CachedData?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCache(data: CachedData)
}

@Database(
    entities = [DraftNote::class, MatchupCounter::class, GameSession::class, CachedData::class],
    version = 1,
    exportSchema = false
)
abstract class CompanionDatabase : RoomDatabase() {
    abstract fun dao(): CompanionDao
    companion object {
        @Volatile private var instance: CompanionDatabase? = null
        fun get(context: Context): CompanionDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, CompanionDatabase::class.java, "brawl_companion.db"
            ).build().also { instance = it }
        }
    }
}
