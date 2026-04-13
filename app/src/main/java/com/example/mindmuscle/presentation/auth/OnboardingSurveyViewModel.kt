package com.example.mindmuscle.presentation.auth

import androidx.lifecycle.ViewModel
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.repository.AuthRepository
import com.example.mindmuscle.domain.usecase.nutrition.SaveMacroTargetUseCase
import com.example.mindmuscle.domain.util.MacroCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class OnboardingSurveyViewModel @Inject constructor(
    val authRepository: AuthRepository,
    private val saveMacroTarget: SaveMacroTargetUseCase
) : ViewModel() {

    fun completeSurvey(profile: UserProfile) {
        runBlocking(Dispatchers.IO) {
            authRepository.saveProfile(profile)
            saveMacroTarget(MacroCalculator.calculate(profile))
            authRepository.setSurveyCompleted(true)
        }
    }

    fun completeSkippedNoUser() {
        runBlocking(Dispatchers.IO) {
            authRepository.setSurveyCompleted(true)
        }
    }

    fun completeSkippedWithEmptyProfile(profile: UserProfile) {
        runBlocking(Dispatchers.IO) {
            authRepository.saveProfile(profile)
            saveMacroTarget(MacroCalculator.calculate(profile))
            authRepository.setSurveyCompleted(true)
        }
    }
}
