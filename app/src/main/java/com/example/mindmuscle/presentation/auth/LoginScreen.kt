package com.example.mindmuscle.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import com.example.mindmuscle.domain.model.SignInResult
import com.example.mindmuscle.domain.model.SignUpResult

private val ErrorRed = Color(0xFFFF4444)

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateForgot: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val loginError by viewModel.loginError.collectAsState(initial = null)

    LaunchedEffect(loginError) {
        val msg = loginError ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeLoginError()
    }

    Scaffold(
        containerColor = BgPrimary,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgPrimary)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.brand_name),
                color = AccentCyan,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AuthTabs(
                        selectedTab = selectedTab,
                        onTabSelected = {
                            selectedTab = it
                            viewModel.clearSignUpErrors()
                        }
                    )
                    if (selectedTab == 0) {
                        SignInForm(
                            viewModel = viewModel,
                            onLoginSuccess = onLoginSuccess,
                            onNavigateForgot = onNavigateForgot
                        )
                    } else {
                        SignUpForm(
                            viewModel = viewModel,
                            onSignUpSuccess = onLoginSuccess
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthTabs(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            TextButton(
                onClick = { onTabSelected(0) },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    stringResource(R.string.auth_tab_sign_in),
                    color = if (selectedTab == 0) AccentCyan else TextSecondary
                )
            }
            TextButton(
                onClick = { onTabSelected(1) },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    stringResource(R.string.auth_tab_sign_up),
                    color = if (selectedTab == 1) AccentCyan else TextSecondary
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .background(if (selectedTab == 0) AccentCyan else Color.Transparent)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .background(if (selectedTab == 1) AccentCyan else Color.Transparent)
            )
        }
    }
}

@Composable
private fun SignInForm(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateForgot: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text(stringResource(R.string.auth_email)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        colors = fieldColors()
    )
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text(stringResource(R.string.auth_password)) },
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        colors = fieldColors()
    )
    TextButton(
        onClick = onNavigateForgot,
        modifier = Modifier.align(Alignment.End)
    ) {
        Text(stringResource(R.string.auth_forgot_password), color = AccentCyan)
    }
    Button(
        onClick = {
            when (viewModel.signIn(email, password)) {
                SignInResult.Success -> onLoginSuccess()
                SignInResult.FailureInvalidInput,
                SignInResult.FailureWrongCredentials -> { }
            }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentCyan,
            contentColor = BgPrimary
        )
    ) {
        Text(stringResource(R.string.auth_sign_in))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Divider(modifier = Modifier.weight(1f), color = BorderColor)
        Text(
            stringResource(R.string.auth_or),
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Divider(modifier = Modifier.weight(1f), color = BorderColor)
    }
    OutlinedButton(
        onClick = {
            viewModel.continueAsGuest()
            onLoginSuccess()
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan),
        border = BorderStroke(1.dp, AccentCyan)
    ) {
        Text(stringResource(R.string.auth_continue_guest))
    }
    }
}

@Composable
private fun SignUpForm(
    viewModel: AuthViewModel,
    onSignUpSuccess: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val signUpErrors by viewModel.signUpErrors.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text(stringResource(R.string.auth_full_name)) },
        singleLine = true,
        isError = signUpErrors.name != null,
        supportingText = if (signUpErrors.name != null) {
            { Text(signUpErrors.name!!, color = ErrorRed, fontSize = 12.sp) }
        } else null,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        colors = fieldColors()
    )
    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text(stringResource(R.string.auth_email)) },
        singleLine = true,
        isError = signUpErrors.email != null,
        supportingText = if (signUpErrors.email != null) {
            { Text(signUpErrors.email!!, color = ErrorRed, fontSize = 12.sp) }
        } else null,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        colors = fieldColors()
    )
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text(stringResource(R.string.auth_password)) },
        singleLine = true,
        visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { passVisible = !passVisible }) {
                Icon(
                    if (passVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }
        },
        isError = signUpErrors.password != null,
        supportingText = if (signUpErrors.password != null) {
            { Text(signUpErrors.password!!, color = ErrorRed, fontSize = 12.sp) }
        } else null,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        colors = fieldColors()
    )
    OutlinedTextField(
        value = confirm,
        onValueChange = { confirm = it },
        label = { Text(stringResource(R.string.auth_confirm_password)) },
        singleLine = true,
        visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { confirmVisible = !confirmVisible }) {
                Icon(
                    if (confirmVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }
        },
        isError = signUpErrors.confirmPassword != null,
        supportingText = if (signUpErrors.confirmPassword != null) {
            { Text(signUpErrors.confirmPassword!!, color = ErrorRed, fontSize = 12.sp) }
        } else null,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        colors = fieldColors()
    )
    Button(
        onClick = {
            when (viewModel.signUp(name, email, password, confirm)) {
                SignUpResult.Success -> onSignUpSuccess()
                is SignUpResult.Failure -> {}
            }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentCyan,
            contentColor = BgPrimary
        )
    ) {
        Text(stringResource(R.string.auth_create_account))
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentCyan,
    unfocusedBorderColor = BorderColor,
    focusedLabelColor = AccentCyan,
    unfocusedLabelColor = TextSecondary,
    cursorColor = AccentCyan,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    errorBorderColor = ErrorRed,
    errorLabelColor = ErrorRed,
    errorSupportingTextColor = ErrorRed
)
