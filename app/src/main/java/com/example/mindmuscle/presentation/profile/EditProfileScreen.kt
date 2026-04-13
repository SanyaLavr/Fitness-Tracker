package com.example.mindmuscle.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.ProfileGoals
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.MindMuscleCompactTopAppBar
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val authRepository = viewModel.authRepository
    val base = authRepository.getProfile()
    val u = authRepository.getUser()
    var name by remember { mutableStateOf(base?.name ?: u?.name ?: "") }
    var ageText by remember { mutableStateOf(base?.age?.toString() ?: "") }
    var heightText by remember { mutableStateOf(base?.heightCm?.let { "${it.toInt()}" } ?: "") }
    var weightText by remember { mutableStateOf(base?.weightKg?.let { "${it.toInt()}" } ?: "") }
    var gender by remember { mutableStateOf(base?.gender) }
    var goal by remember { mutableStateOf(base?.goal) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val updatedMsg = stringResource(R.string.profile_updated_snackbar)
    val macroMsg = stringResource(R.string.nutrition_macro_targets_updated)

    Scaffold(
        containerColor = BgPrimary,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MindMuscleCompactTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.profile_edit_title),
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = AccentCyan
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            editField(
                label = stringResource(R.string.auth_full_name),
                value = name,
                onValueChange = { name = it },
                keyboard = KeyboardType.Text
            )
            editField(
                label = stringResource(R.string.profile_label_age),
                value = ageText,
                onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                keyboard = KeyboardType.Number
            )
            editField(
                label = stringResource(R.string.profile_edit_height_cm),
                value = heightText,
                onValueChange = { heightText = it.filter { c -> c.isDigit() } },
                keyboard = KeyboardType.Number
            )
            editField(
                label = stringResource(R.string.profile_edit_weight_kg),
                value = weightText,
                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                keyboard = KeyboardType.Decimal
            )
            Text(stringResource(R.string.profile_label_gender), color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GenderToggle(
                    label = stringResource(R.string.survey_gender_male),
                    selected = gender == "Male",
                    onClick = { gender = "Male" }
                )
                GenderToggle(
                    label = stringResource(R.string.survey_gender_female),
                    selected = gender == "Female",
                    onClick = { gender = "Female" }
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.profile_goal_section_title), color = TextSecondary)
            GoalPickRow(ProfileGoals.LOSE, goal == ProfileGoals.LOSE) { goal = ProfileGoals.LOSE }
            GoalPickRow(ProfileGoals.BUILD, goal == ProfileGoals.BUILD) { goal = ProfileGoals.BUILD }
            GoalPickRow(ProfileGoals.STAY, goal == ProfileGoals.STAY) { goal = ProfileGoals.STAY }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val age = ageText.toIntOrNull()
                    val h = heightText.toFloatOrNull()
                    val w = weightText.toFloatOrNull()
                    viewModel.persistProfileEdit(
                        name = name,
                        age = age,
                        heightCm = h,
                        weightKg = w,
                        gender = gender,
                        goal = goal,
                        currentUser = u
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = updatedMsg,
                            duration = SnackbarDuration.Short
                        )
                        delay(200)
                        snackbarHostState.showSnackbar(
                            message = macroMsg,
                            duration = SnackbarDuration.Short
                        )
                        delay(400)
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BgPrimary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.profile_save))
            }
        }
    }
}

@Composable
private fun editField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboard: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentCyan,
            unfocusedBorderColor = BorderColor,
            focusedLabelColor = AccentCyan,
            unfocusedLabelColor = TextSecondary,
            cursorColor = AccentCyan,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        )
    )
}

@Composable
private fun GenderToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .height(44.dp)
            .background(
                if (selected) AccentCyan.copy(alpha = 0.15f) else BgCard,
                shape
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) AccentCyan else BorderColor,
                shape = shape
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) AccentCyan else TextSecondary)
    }
}

@Composable
private fun GoalPickRow(goalKey: String, selected: Boolean, onClick: () -> Unit) {
    val title = when (goalKey) {
        ProfileGoals.LOSE -> stringResource(R.string.survey_goal_lose)
        ProfileGoals.BUILD -> stringResource(R.string.survey_goal_build)
        ProfileGoals.STAY -> stringResource(R.string.survey_goal_stay)
        else -> goalKey
    }
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(
                if (selected) AccentCyan.copy(alpha = 0.12f) else BgCard,
                shape
            )
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) AccentCyan else BorderColor,
                shape
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        if (selected) {
            Icon(Icons.Default.Check, null, tint = AccentCyan, modifier = Modifier.size(24.dp))
        }
    }
}
