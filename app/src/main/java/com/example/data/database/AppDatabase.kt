package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPromptDao {
    @Query("SELECT * FROM saved_prompts ORDER BY timestamp DESC")
    fun getAllPrompts(): Flow<List<SavedPrompt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: SavedPrompt): Long

    @Update
    suspend fun updatePrompt(prompt: SavedPrompt)

    @Query("DELETE FROM saved_prompts WHERE id = :id")
    suspend fun deletePromptById(id: Int)
}

@Dao
interface ProjectItemDao {
    @Query("SELECT * FROM projects ORDER BY timestamp DESC")
    fun getAllProjects(): Flow<List<ProjectItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectItem): Long

    @Update
    suspend fun updateProject(project: ProjectItem)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Int)
}

@Dao
interface ClonedVoiceDao {
    @Query("SELECT * FROM cloned_voices ORDER BY timestamp DESC")
    fun getAllVoices(): Flow<List<ClonedVoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoice(voice: ClonedVoice): Long

    @Query("DELETE FROM cloned_voices WHERE id = :id")
    suspend fun deleteVoiceById(id: Int)
}

@Dao
interface CreditTransactionDao {
    @Query("SELECT * FROM credit_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<CreditTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CreditTransaction): Long

    @Query("SELECT SUM(creditsChange) FROM credit_transactions")
    fun getCreditsSum(): Flow<Int?>
}

@Database(
    entities = [
        SavedPrompt::class,
        ProjectItem::class,
        ClonedVoice::class,
        CreditTransaction::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedPromptDao(): SavedPromptDao
    abstract fun projectItemDao(): ProjectItemDao
    abstract fun clonedVoiceDao(): ClonedVoiceDao
    abstract fun creditTransactionDao(): CreditTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_studio_pro_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
