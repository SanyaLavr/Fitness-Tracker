package com.example.mindmuscle.di

import android.content.Context
import androidx.room.Room
import com.example.mindmuscle.data.local.AppDatabase
import com.example.mindmuscle.data.local.dao.ChatDao
import com.example.mindmuscle.data.local.dao.HabitDao
import com.example.mindmuscle.data.local.dao.NutritionDao
import com.example.mindmuscle.data.local.dao.ProgressPhotoDao
import com.example.mindmuscle.data.local.dao.UserDao
import com.example.mindmuscle.data.local.dao.WeightLogDao
import com.example.mindmuscle.data.local.dao.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "mindmuscle_db")
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideHabitDao(db: AppDatabase): HabitDao = db.habitDao()

    @Provides
    fun provideWorkoutDao(db: AppDatabase): WorkoutDao = db.workoutDao()

    @Provides
    fun provideNutritionDao(db: AppDatabase): NutritionDao = db.nutritionDao()

    @Provides
    fun provideChatDao(db: AppDatabase): ChatDao = db.chatDao()

    @Provides
    fun provideProgressPhotoDao(db: AppDatabase): ProgressPhotoDao = db.progressPhotoDao()

    @Provides
    fun provideWeightLogDao(db: AppDatabase): WeightLogDao = db.weightLogDao()
}
