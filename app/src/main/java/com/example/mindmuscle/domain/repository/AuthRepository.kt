package com.example.mindmuscle.domain.repository

import com.example.mindmuscle.domain.model.SignUpResult
import com.example.mindmuscle.domain.model.SignUpValidationStrings
import com.example.mindmuscle.domain.model.SignInResult
import com.example.mindmuscle.domain.model.UserData
import com.example.mindmuscle.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun profileFlow(): Flow<UserProfile?>

    suspend fun refreshCache()

    suspend fun saveUser(user: UserData)
    fun markAsNewUser()
    fun isNewUser(): Boolean
    fun clearNewUserFlag()
    fun getUser(): UserData?
    fun getProfile(): UserProfile?
    fun isLoggedIn(): Boolean
    fun isGuest(): Boolean
    fun isSurveyCompleted(): Boolean

    suspend fun login(email: String, password: String): SignInResult

    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        strings: SignUpValidationStrings
    ): SignUpResult

    suspend fun continueAsGuest()

    suspend fun saveProfile(profile: UserProfile)
    suspend fun setSurveyCompleted(completed: Boolean)
    fun logout()
}
