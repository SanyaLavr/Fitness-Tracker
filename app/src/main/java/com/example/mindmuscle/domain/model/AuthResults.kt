package com.example.mindmuscle.domain.model

sealed interface SignInResult {
    data object Success : SignInResult
    data object FailureInvalidInput : SignInResult
    data object FailureWrongCredentials : SignInResult
}

data class SignUpFieldErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null
)

data class SignUpValidationStrings(
    val nameRequired: String,
    val emailInvalid: String,
    val emailAlreadyRegistered: String,
    val passwordMin: String,
    val passwordMismatch: String
)

sealed interface SignUpResult {
    data object Success : SignUpResult
    data class Failure(val errors: SignUpFieldErrors) : SignUpResult
}

enum class PostLoginRoute {
    Main,
    Survey
}
