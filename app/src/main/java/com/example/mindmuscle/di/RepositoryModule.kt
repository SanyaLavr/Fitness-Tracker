package com.example.mindmuscle.di

import com.example.mindmuscle.data.repository.AuthRepositoryImpl
import com.example.mindmuscle.data.repository.HabitRepositoryImpl
import com.example.mindmuscle.data.repository.NutritionRepositoryImpl
import com.example.mindmuscle.data.repository.ProgressPhotoRepositoryImpl
import com.example.mindmuscle.data.repository.WorkoutRepositoryImpl
import com.example.mindmuscle.domain.repository.AuthRepository
import com.example.mindmuscle.domain.repository.HabitRepository
import com.example.mindmuscle.domain.repository.NutritionRepository
import com.example.mindmuscle.domain.repository.ProgressPhotoRepository
import com.example.mindmuscle.domain.repository.WorkoutRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutRepository(impl: WorkoutRepositoryImpl): WorkoutRepository

    @Binds
    @Singleton
    abstract fun bindNutritionRepository(impl: NutritionRepositoryImpl): NutritionRepository

    @Binds
    @Singleton
    abstract fun bindProgressPhotoRepository(impl: ProgressPhotoRepositoryImpl): ProgressPhotoRepository
}
