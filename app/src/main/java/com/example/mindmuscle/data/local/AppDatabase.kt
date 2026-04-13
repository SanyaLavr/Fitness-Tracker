package com.example.mindmuscle.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mindmuscle.data.local.dao.ChatDao
import com.example.mindmuscle.data.local.dao.HabitDao
import com.example.mindmuscle.data.local.dao.NutritionDao
import com.example.mindmuscle.data.local.dao.ProgressPhotoDao
import com.example.mindmuscle.data.local.dao.UserDao
import com.example.mindmuscle.data.local.dao.WeightLogDao
import com.example.mindmuscle.data.local.dao.WorkoutDao
import com.example.mindmuscle.data.local.entities.ChatMessageEntity
import com.example.mindmuscle.data.local.entities.FoodEntryEntity
import com.example.mindmuscle.data.local.entities.HabitCompletionEntity
import com.example.mindmuscle.data.local.entities.HabitEntity
import com.example.mindmuscle.data.local.entities.MacroTargetEntity
import com.example.mindmuscle.data.local.entities.ProgressPhotoEntity
import com.example.mindmuscle.data.local.entities.SetEntryEntity
import com.example.mindmuscle.data.local.entities.UserEntity
import com.example.mindmuscle.data.local.entities.WeightLogEntity
import com.example.mindmuscle.data.local.entities.WorkoutExerciseEntity
import com.example.mindmuscle.data.local.entities.WorkoutSessionEntity

@Database(
    entities = [
        UserEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        WorkoutSessionEntity::class,
        WorkoutExerciseEntity::class,
        SetEntryEntity::class,
        FoodEntryEntity::class,
        MacroTargetEntity::class,
        ChatMessageEntity::class,
        ProgressPhotoEntity::class,
        WeightLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun habitDao(): HabitDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun chatDao(): ChatDao
    abstract fun progressPhotoDao(): ProgressPhotoDao
    abstract fun weightLogDao(): WeightLogDao

    companion object {
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `progress_photos` (
                      `photoId` TEXT NOT NULL,
                      `userId` TEXT NOT NULL,
                      `filePath` TEXT NOT NULL,
                      `dayStartMillis` INTEGER NOT NULL,
                      `createdAt` INTEGER NOT NULL,
                      PRIMARY KEY(`photoId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_progress_photos_userId` ON `progress_photos` (`userId`)")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_progress_photos_userId_dayStartMillis` ON `progress_photos` (`userId`, `dayStartMillis`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `weight_log` (
                      `entryId` TEXT NOT NULL,
                      `userId` TEXT NOT NULL,
                      `dayStartMillis` INTEGER NOT NULL,
                      `weightKg` REAL NOT NULL,
                      PRIMARY KEY(`entryId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_weight_log_userId` ON `weight_log` (`userId`)")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_weight_log_userId_dayStartMillis` ON `weight_log` (`userId`, `dayStartMillis`)"
                )
            }
        }

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_messages` (
                      `messageId` TEXT NOT NULL,
                      `userId` TEXT NOT NULL,
                      `role` TEXT NOT NULL,
                      `content` TEXT NOT NULL,
                      `timestamp` INTEGER NOT NULL,
                      `sessionId` TEXT NOT NULL,
                      PRIMARY KEY(`messageId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_userId` ON `chat_messages` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_timestamp` ON `chat_messages` (`timestamp`)")
            }
        }
    }
}
