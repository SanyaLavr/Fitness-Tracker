package com.example.mindmuscle.presentation.auth

import android.app.Application
import androidx.lifecycle.ViewModel
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.PostLoginRoute
import com.example.mindmuscle.domain.model.SignInResult
import com.example.mindmuscle.domain.model.SignUpFieldErrors
import com.example.mindmuscle.domain.model.SignUpResult
import com.example.mindmuscle.domain.repository.AuthRepository
import com.example.mindmuscle.domain.usecase.auth.ContinueAsGuestUseCase
import com.example.mindmuscle.domain.usecase.auth.LogoutUseCase
import com.example.mindmuscle.domain.usecase.auth.ResolvePostLoginRouteUseCase
import com.example.mindmuscle.domain.usecase.auth.SignInUseCase
import com.example.mindmuscle.domain.usecase.auth.SignUpUseCase
import com.example.mindmuscle.domain.model.SignUpValidationStrings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val application: Application,
    private val repository: AuthRepository,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val continueAsGuestUseCase: ContinueAsGuestUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val resolvePostLoginRouteUseCase: ResolvePostLoginRouteUseCase
) : ViewModel() {

    val authRepository: AuthRepository get() = repository

    private fun str(res: Int) = application.getString(res)

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _signUpErrors = MutableStateFlow(SignUpFieldErrors())
    val signUpErrors: StateFlow<SignUpFieldErrors> = _signUpErrors.asStateFlow()

    fun consumeLoginError() {
        _loginError.value = null
    }

    fun clearSignUpErrors() {
        _signUpErrors.value = SignUpFieldErrors()
    }

    fun postLoginRoute(): PostLoginRoute = resolvePostLoginRouteUseCase()

    fun signIn(email: String, password: String): SignInResult {
        val result = runBlocking(Dispatchers.IO) {
            signInUseCase(email, password)
        }
        when (result) {
            SignInResult.Success -> _loginError.value = null
            SignInResult.FailureInvalidInput,
            SignInResult.FailureWrongCredentials -> {
                _loginError.value = str(R.string.auth_invalid_credentials)
            }
        }
        return result
    }

    fun signUp(name: String, email: String, password: String, confirmPassword: String): SignUpResult {
        val result = runBlocking(Dispatchers.IO) {
            signUpUseCase(
                name,
                email,
                password,
                confirmPassword,
                SignUpValidationStrings(
                    nameRequired = str(R.string.auth_name_required),
                    emailInvalid = str(R.string.auth_email_invalid),
                    emailAlreadyRegistered = str(R.string.auth_email_taken),
                    passwordMin = str(R.string.auth_password_min),
                    passwordMismatch = str(R.string.auth_password_mismatch)
                )
            )
        }
        when (result) {
            SignUpResult.Success -> _signUpErrors.value = SignUpFieldErrors()
            is SignUpResult.Failure -> _signUpErrors.value = result.errors
        }
        return result
    }

    fun continueAsGuest() {
        runBlocking(Dispatchers.IO) {
            continueAsGuestUseCase()
        }
    }

    fun logout() {
        logoutUseCase()
    }
}
