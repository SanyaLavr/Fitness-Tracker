package com.example.mindmuscle

import android.app.Application
import com.example.mindmuscle.data.local.LegacyPrefsMigrator
import com.example.mindmuscle.domain.repository.AuthRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltAndroidApp
class MindMuscleApplication : Application() {

    @Inject
    lateinit var legacyPrefsMigrator: LegacyPrefsMigrator

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate() {
        super.onCreate()
        runBlocking(Dispatchers.IO) {
            legacyPrefsMigrator.migrateIfNeeded()
            authRepository.refreshCache()
        }
    }
}
