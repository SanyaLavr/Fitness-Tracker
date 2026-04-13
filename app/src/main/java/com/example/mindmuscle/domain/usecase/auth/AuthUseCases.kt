package com.example.mindmuscle.domain.usecase.auth

import com.example.mindmuscle.domain.model.PostLoginRoute
import com.example.mindmuscle.domain.model.SignInResult
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.model.SignUpFieldErrors
import com.example.mindmuscle.domain.model.SignUpResult
import com.example.mindmuscle.domain.model.SignUpValidationStrings
import com.example.mindmuscle.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): SignInResult =
        authRepository.login(email, password)
}

class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        strings: SignUpValidationStrings
    ): SignUpResult = authRepository.register(name, email, password, confirmPassword, strings)
}

class ContinueAsGuestUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.continueAsGuest()
    }
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke() {
        authRepository.logout()
    }
}

class ResolvePostLoginRouteUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): PostLoginRoute = when {
        authRepository.isGuest() || authRepository.isSurveyCompleted() -> PostLoginRoute.Main
        else -> PostLoginRoute.Survey
    }
}

class ClearNewUserFlagUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke() {
        authRepository.clearNewUserFlag()
    }
}

class GetMergedProfileDisplayUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(guestLabel: String): UserProfile {
        val p = authRepository.getProfile()
        val u = authRepository.getUser()
        return when {
            p != null -> p
            u != null -> UserProfile(u.name, u.email, null, null, null, null, null)
            authRepository.isGuest() -> UserProfile(guestLabel, "", null, null, null, null, null)
            else -> UserProfile("—", "—", null, null, null, null, null)
        }
    }
}
