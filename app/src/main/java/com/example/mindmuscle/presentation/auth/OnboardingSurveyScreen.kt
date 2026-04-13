package com.example.mindmuscle.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.ProfileGoals
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import kotlin.math.roundToInt

private const val GENDER_MALE = "Male"
private const val GENDER_FEMALE = "Female"

@Composable
fun OnboardingSurveyScreen(
    onComplete: () -> Unit,
    surveyViewModel: OnboardingSurveyViewModel = hiltViewModel()
) {
    val authRepository = surveyViewModel.authRepository
    var step by remember { mutableIntStateOf(0) }
    var gender by remember { mutableStateOf<String?>(null) }
    var age by remember { mutableIntStateOf(25) }
    var isHeightCm by remember { mutableStateOf(true) }
    var heightCm by remember { mutableFloatStateOf(175f) }
    var ftFeet by remember { mutableIntStateOf(5) }
    var ftInches by remember { mutableIntStateOf(9) }
    var isWeightKg by remember { mutableStateOf(true) }
    var weightKg by remember { mutableFloatStateOf(70f) }
    var weightLbs by remember { mutableFloatStateOf(154f) }
    var goal by remember { mutableStateOf<String?>(null) }

    fun heightCmValue(): Float {
        if (isHeightCm) return heightCm
        val totalIn = ftFeet * 12 + ftInches
        return (totalIn * 2.54f).roundToInt().toFloat()
    }

    fun weightKgValue(): Float {
        return if (isWeightKg) weightKg else (weightLbs / 2.20462f)
    }

    fun persistAndFinish() {
        val u = authRepository.getUser() ?: return
        val profile = UserProfile(
            name = u.name,
            email = u.email,
            gender = gender,
            age = age,
            heightCm = heightCmValue(),
            weightKg = weightKgValue(),
            goal = goal
        )
        surveyViewModel.completeSurvey(profile)
        onComplete()
    }

    fun skipSurvey() {
        val u = authRepository.getUser() ?: run {
            surveyViewModel.completeSkippedNoUser()
            onComplete()
            return
        }
        val profile = UserProfile(
            name = u.name,
            email = u.email,
            gender = null,
            age = null,
            heightCm = null,
            weightKg = null,
            goal = null
        )
        surveyViewModel.completeSkippedWithEmptyProfile(profile)
        onComplete()
    }

    val canContinue = when (step) {
        0 -> gender != null
        1 -> true
        2 -> true
        3 -> true
        4 -> goal != null
        else -> false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .padding(horizontal = 20.dp)
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    TextButton(onClick = { step-- }) {
                        Text(stringResource(R.string.survey_back), color = AccentCyan)
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }
                Spacer(Modifier.weight(1f))
                if (step == 0) {
                    TextButton(onClick = { skipSurvey() }) {
                        Text(stringResource(R.string.survey_skip), color = TextSecondary)
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1) / 5f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = AccentCyan,
                trackColor = BorderColor,
            )

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it } + fadeIn())
                            .togetherWith(slideOutHorizontally { -it } + fadeOut())
                    } else {
                        (slideInHorizontally { -it } + fadeIn())
                            .togetherWith(slideOutHorizontally { it } + fadeOut())
                    }
                },
                label = "surveyStep"
            ) { s ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (s) {
                        0 -> StepGender(
                            selected = gender,
                            onSelect = { gender = it }
                        )
                        1 -> StepAge(age = age, onAge = { age = it })
                        2 -> StepHeight(
                            isCm = isHeightCm,
                            onToggleCm = { isHeightCm = it },
                            heightCm = heightCm,
                            onHeightCm = { heightCm = it },
                            ftFeet = ftFeet,
                            ftInches = ftInches,
                            onFeet = { ftFeet = it },
                            onInches = { ftInches = it }
                        )
                        3 -> StepWeight(
                            isKg = isWeightKg,
                            onToggleKg = { isWeightKg = it },
                            weightKg = weightKg,
                            onWeightKg = { weightKg = it },
                            weightLbs = weightLbs,
                            onWeightLbs = { weightLbs = it }
                        )
                        4 -> StepGoal(selected = goal, onSelect = { goal = it })
                    }
                }
            }

            Button(
                onClick = {
                    if (step < 4) step++ else persistAndFinish()
                },
                enabled = canContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BgPrimary,
                    disabledContainerColor = AccentCyan.copy(alpha = 0.35f),
                    disabledContentColor = BgPrimary.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (step < 4) stringResource(R.string.survey_continue)
                    else stringResource(R.string.survey_finish)
                )
            }
        }
    }
}

@Composable
private fun StepGender(selected: String?, onSelect: (String) -> Unit) {
    Text(
        stringResource(R.string.survey_gender_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
    )
    Text(
        stringResource(R.string.survey_gender_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        GenderCard(
            symbol = "♂",
            label = stringResource(R.string.survey_gender_male),
            isSelected = selected == GENDER_MALE,
            onClick = { onSelect(GENDER_MALE) },
            modifier = Modifier.weight(0.45f)
        )
        GenderCard(
            symbol = "♀",
            label = stringResource(R.string.survey_gender_female),
            isSelected = selected == GENDER_FEMALE,
            onClick = { onSelect(GENDER_FEMALE) },
            modifier = Modifier.weight(0.45f)
        )
    }
}

@Composable
private fun GenderCard(
    symbol: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .height(120.dp)
            .shadow(
                elevation = if (isSelected) 12.dp else 0.dp,
                shape = shape,
                ambientColor = AccentCyan.copy(alpha = 0.45f),
                spotColor = AccentCyan.copy(alpha = 0.55f)
            )
            .background(if (isSelected) AccentCyan.copy(alpha = 0.15f) else BgCard, shape)
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) AccentCyan else BorderColor,
                shape
            )
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                symbol,
                fontSize = 40.sp,
                color = if (isSelected) AccentCyan else TextSecondary
            )
            Text(label, color = if (isSelected) TextPrimary else TextSecondary)
        }
    }
}

@Composable
private fun StepAge(age: Int, onAge: (Int) -> Unit) {
    Text(
        stringResource(R.string.survey_age_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(32.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = { if (age > 10) onAge(age - 1) },
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, AccentCyan),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) { Text("−", fontSize = 22.sp) }
        Text(
            "$age",
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 28.dp)
        )
        OutlinedButton(
            onClick = { if (age < 100) onAge(age + 1) },
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, AccentCyan),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) { Text("+", fontSize = 22.sp) }
    }
}

@Composable
private fun StepHeight(
    isCm: Boolean,
    onToggleCm: (Boolean) -> Unit,
    heightCm: Float,
    onHeightCm: (Float) -> Unit,
    ftFeet: Int,
    ftInches: Int,
    onFeet: (Int) -> Unit,
    onInches: (Int) -> Unit
) {
    Text(
        stringResource(R.string.survey_height_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        TextButton(onClick = { onToggleCm(true) }) {
            Text(
                stringResource(R.string.survey_unit_cm),
                color = if (isCm) AccentCyan else TextSecondary,
                textDecoration = if (isCm) TextDecoration.Underline else TextDecoration.None
            )
        }
        TextButton(onClick = { onToggleCm(false) }) {
            Text(
                stringResource(R.string.survey_unit_ft),
                color = if (!isCm) AccentCyan else TextSecondary,
                textDecoration = if (!isCm) TextDecoration.Underline else TextDecoration.None
            )
        }
    }
    if (isCm) {
        Text(
            "${heightCm.roundToInt()} ${stringResource(R.string.survey_cm_suffix)}",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            textAlign = TextAlign.Center
        )
        Slider(
            value = heightCm,
            onValueChange = onHeightCm,
            valueRange = 100f..250f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = BorderColor
            )
        )
    } else {
        Text(
            "$ftFeet'$ftInches\"",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.survey_feet), color = TextSecondary, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { if (ftFeet > 4) onFeet(ftFeet - 1) },
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AccentCyan),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) { Text("−", color = AccentCyan) }
                    Text(
                        "$ftFeet",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { if (ftFeet < 8) onFeet(ftFeet + 1) },
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AccentCyan),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) { Text("+", color = AccentCyan) }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.survey_inches), color = TextSecondary, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { if (ftInches > 0) onInches(ftInches - 1) },
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AccentCyan),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) { Text("−", color = AccentCyan) }
                    Text(
                        "$ftInches",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { if (ftInches < 11) onInches(ftInches + 1) },
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AccentCyan),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) { Text("+", color = AccentCyan) }
                }
            }
        }
    }
}

@Composable
private fun StepWeight(
    isKg: Boolean,
    onToggleKg: (Boolean) -> Unit,
    weightKg: Float,
    onWeightKg: (Float) -> Unit,
    weightLbs: Float,
    onWeightLbs: (Float) -> Unit
) {
    Text(
        stringResource(R.string.survey_weight_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        TextButton(onClick = { onToggleKg(true) }) {
            Text(
                stringResource(R.string.survey_unit_kg),
                color = if (isKg) AccentCyan else TextSecondary,
                textDecoration = if (isKg) TextDecoration.Underline else TextDecoration.None
            )
        }
        TextButton(onClick = { onToggleKg(false) }) {
            Text(
                stringResource(R.string.survey_unit_lbs),
                color = if (!isKg) AccentCyan else TextSecondary,
                textDecoration = if (!isKg) TextDecoration.Underline else TextDecoration.None
            )
        }
    }
    if (isKg) {
        Text(
            "${weightKg.roundToInt()} ${stringResource(R.string.survey_kg_suffix)}",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            textAlign = TextAlign.Center
        )
        Slider(
            value = weightKg,
            onValueChange = onWeightKg,
            valueRange = 30f..300f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = BorderColor
            )
        )
    } else {
        Text(
            "${weightLbs.roundToInt()} ${stringResource(R.string.survey_lbs_suffix)}",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            textAlign = TextAlign.Center
        )
        Slider(
            value = weightLbs,
            onValueChange = onWeightLbs,
            valueRange = 66f..660f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = BorderColor
            )
        )
    }
}

@Composable
private fun StepGoal(selected: String?, onSelect: (String) -> Unit) {
    Text(
        stringResource(R.string.survey_goal_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
    )
    Text(
        stringResource(R.string.survey_goal_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
    )
    val goals = listOf(
        Triple("🔥", ProfileGoals.LOSE, R.string.survey_goal_lose_sub),
        Triple("💪", ProfileGoals.BUILD, R.string.survey_goal_build_sub),
        Triple("⚖️", ProfileGoals.STAY, R.string.survey_goal_stay_sub)
    )
    goals.forEach { (emoji, key, subRes) ->
        GoalSurveyCard(
            emoji = emoji,
            title = goalTitleLocalized(key),
            subtitle = stringResource(subRes),
            isSelected = selected == key,
            onClick = { onSelect(key) },
            modifier = Modifier.padding(bottom = 10.dp)
        )
    }
}

@Composable
private fun goalTitleLocalized(goal: String): String = when (goal) {
    ProfileGoals.LOSE -> stringResource(R.string.survey_goal_lose)
    ProfileGoals.BUILD -> stringResource(R.string.survey_goal_build)
    ProfileGoals.STAY -> stringResource(R.string.survey_goal_stay)
    else -> goal
}

@Composable
private fun GoalSurveyCard(
    emoji: String,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp)
            .shadow(
                elevation = if (isSelected) 8.dp else 0.dp,
                shape = shape,
                ambientColor = AccentCyan.copy(alpha = 0.35f),
                spotColor = AccentCyan.copy(alpha = 0.45f)
            )
            .background(if (isSelected) AccentCyan.copy(alpha = 0.15f) else BgCard, shape)
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) AccentCyan else BorderColor,
                shape
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = AccentCyan,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
            Column {
                Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}