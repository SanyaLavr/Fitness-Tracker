package com.example.mindmuscle.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.mindmuscle.domain.model.UserData
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.repository.AuthRepository
import com.example.mindmuscle.domain.usecase.nutrition.SaveMacroTargetUseCase
import com.example.mindmuscle.domain.util.MacroCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    val authRepository: AuthRepository,
    private val saveMacroTarget: SaveMacroTargetUseCase
) : ViewModel() {

    fun persistProfileEdit(
        name: String,
        age: Int?,
        heightCm: Float?,
        weightKg: Float?,
        gender: String?,
        goal: String?,
        currentUser: UserData?
    ) {
        runBlocking(Dispatchers.IO) {
            currentUser?.let { authRepository.saveUser(it.copy(name = name.trim())) }
            val profile = UserProfile(
                name = name.trim(),
                email = currentUser?.email ?: "",
                gender = gender,
                age = age,
                heightCm = heightCm,
                weightKg = weightKg,
                goal = goal
            )
            authRepository.saveProfile(profile)
            saveMacroTarget(MacroCalculator.calculate(profile))
        }
    }
}
