package com.example.data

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

// --- 1. User Profile Entity ---
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val level: Int = 1,
    val xp: Int = 0,
    val streak: Int = 0,
    val lastActiveDate: String = "",
    val title: String = "Intern",
    
    // Quant DNA scores (0.0 to 100.0)
    val speedScore: Float = 50f,
    val probabilityScore: Float = 50f,
    val statisticsScore: Float = 50f,
    val codingScore: Float = 50f,
    val marketIntuitionScore: Float = 50f,
    val mathReasoningScore: Float = 50f,
    val riskThinkingScore: Float = 50f
)

// --- 2. Mistake Log Entity ---
@Entity(tableName = "mistake_log")
data class MistakeLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String, // "Mental Math", "Probability", "Statistics", "Coding", "Finance"
    val subTopic: String, // e.g., "Variance vs StdDev", "Bayes Theorem", "Option Payoff"
    val question: String,
    val userAnswer: String,
    val correctAnswer: String,
    val explanation: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- 3. Daily Progress Entity ---
@Entity(tableName = "daily_progress")
data class DailyProgress(
    @PrimaryKey val id: Int = 1,
    val date: String = "", // YYYY-MM-DD
    val mathCompleted: Int = 0,       // target: 5
    val probCompleted: Int = 0,       // target: 5
    val statsCompleted: Int = 0,      // target: 5
    val codingCompleted: Int = 0,     // target: 5
    val financeCompleted: Int = 0     // target: 5
)

// --- DAO Interface ---
@Dao
interface QuantDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // Mistake Logs
    @Query("SELECT * FROM mistake_log ORDER BY timestamp DESC")
    fun getMistakeLogsFlow(): Flow<List<MistakeLog>>

    @Query("SELECT * FROM mistake_log ORDER BY timestamp DESC LIMIT 10")
    suspend fun getRecentMistakes(): List<MistakeLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeLog)

    @Query("DELETE FROM mistake_log WHERE id = :id")
    suspend fun deleteMistakeById(id: Int)

    @Query("DELETE FROM mistake_log")
    suspend fun clearAllMistakes()

    // Daily Progress
    @Query("SELECT * FROM daily_progress WHERE id = 1 LIMIT 1")
    fun getDailyProgressFlow(): Flow<DailyProgress?>

    @Query("SELECT * FROM daily_progress WHERE id = 1 LIMIT 1")
    suspend fun getDailyProgress(): DailyProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyProgress(progress: DailyProgress)
}

// --- App Database ---
@Database(entities = [UserProfile::class, MistakeLog::class, DailyProgress::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quantDao(): QuantDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quant_gym_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
