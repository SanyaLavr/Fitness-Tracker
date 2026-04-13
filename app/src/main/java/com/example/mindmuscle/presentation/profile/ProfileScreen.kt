package com.example.mindmuscle.presentation.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.ProfileGoals
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.util.BmiCategory
import com.example.mindmuscle.domain.util.bmiCategory
import com.example.mindmuscle.domain.util.bmiPointerFraction
import com.example.mindmuscle.domain.util.computeBmi
import com.example.mindmuscle.components.LogoutConfirmationDialog
import com.example.mindmuscle.components.MainTabTopBar
import com.example.mindmuscle.components.NeonCard
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateEdit: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val guestLabel = stringResource(R.string.profile_guest)
    val mergedProfile = remember(guestLabel) {
        viewModel.buildMergedProfile(guestLabel)
    }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showBmiInfo by remember { mutableStateOf(false) }

    if (showBmiInfo) {
        AlertDialog(
            onDismissRequest = { showBmiInfo = false },
            title = { Text(stringResource(R.string.profile_bmi_info_title)) },
            text = { Text(stringResource(R.string.profile_bmi_info_body)) },
            confirmButton = {
                TextButton(onClick = { showBmiInfo = false }) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        topBar = { MainTabTopBar(onLogoutClick = { showLogoutDialog = true }) }
    ) { innerPadding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ProfileHeaderCard(
                profile = mergedProfile,
                onEdit = onNavigateEdit
            )
        }
        item {
            StatsRow(profile = mergedProfile)
        }
        item {
            BmiCard(
                profile = mergedProfile,
                onInfoClick = { showBmiInfo = true }
            )
        }
        item {
            PersonalInfoCard(profile = mergedProfile)
        }
        item {
            GoalReadOnlyCard(
                profile = mergedProfile,
                onChangeGoal = onNavigateEdit
            )
        }
        item {
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, BmiRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    stringResource(R.string.profile_logout_button),
                    color = BmiRed,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
    }

    LogoutConfirmationDialog(
        visible = showLogoutDialog,
        onDismiss = { showLogoutDialog = false },
        onConfirmLogout = onLogout
    )
}

@Composable
private fun ProfileHeaderCard(profile: UserProfile?, onEdit: () -> Unit) {
    val name = profile?.name.orEmpty().ifBlank { "—" }
    val initials = userInitials(profile?.name.orEmpty())
    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(AccentCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    initials,
                    color = BgCard2,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
            profile?.goal?.let { g ->
                Spacer(Modifier.height(10.dp))
                val label = goalLabel(g)
                SuggestionChip(
                    onClick = {},
                    label = { Text(label) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = BgCard2,
                        labelColor = AccentCyan
                    ),
                    border = BorderStroke(1.dp, AccentCyan)
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onEdit,
                border = BorderStroke(1.dp, AccentCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.profile_edit), color = AccentCyan)
            }
        }
    }
}

@Composable
private fun goalLabel(goal: String): String = when (goal) {
    ProfileGoals.LOSE -> stringResource(R.string.survey_goal_lose)
    ProfileGoals.BUILD -> stringResource(R.string.survey_goal_build)
    ProfileGoals.STAY -> stringResource(R.string.survey_goal_stay)
    else -> goal
}

private fun userInitials(name: String): String {
    val p = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        p.isEmpty() -> "?"
        p.size == 1 -> p[0].take(2).uppercase()
        else -> (p[0].first().toString() + p[1].first().toString()).uppercase()
    }
}

@Composable
private fun StatsRow(profile: UserProfile?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatMiniCard(
            value = profile?.age?.toString() ?: "—",
            label = stringResource(R.string.profile_stat_years),
            modifier = Modifier.weight(1f)
        )
        StatMiniCard(
            value = profile?.heightCm?.let { "${it.toInt()}" } ?: "—",
            label = stringResource(R.string.profile_stat_cm),
            modifier = Modifier.weight(1f)
        )
        StatMiniCard(
            value = profile?.weightKg?.let { "${it.toInt()}" } ?: "—",
            label = stringResource(R.string.profile_stat_kg),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatMiniCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(BgCard, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun BmiCard(profile: UserProfile?, onInfoClick: () -> Unit) {
    val bmi = computeBmi(profile?.weightKg, profile?.heightCm)
    val category = bmi?.let { bmiCategory(it) }
    val pointerTarget = bmi?.let { bmiPointerFraction(it) } ?: 0f
    val pointer by animateFloatAsState(
        targetValue = pointerTarget,
        animationSpec = tween(800),
        label = "bmiPtr"
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.profile_bmi_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onInfoClick) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = AccentCyan)
                }
            }
            if (bmi == null || category == null) {
                Text(
                    stringResource(R.string.profile_bmi_incomplete),
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                val catColor = bmiCategoryColor(category)
                Text(
                    "$bmi",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = catColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
                BmiScaleBar(pointerFraction = pointer)
                Text(
                    bmiCategoryLabel(category),
                    color = catColor,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    bmiAdvice(category),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun bmiCategoryLabel(cat: BmiCategory): String = stringResource(
    when (cat) {
        BmiCategory.UNDERWEIGHT -> R.string.bmi_cat_under
        BmiCategory.NORMAL -> R.string.bmi_cat_normal
        BmiCategory.OVERWEIGHT -> R.string.bmi_cat_over
        BmiCategory.OBESE -> R.string.bmi_cat_obese
    }
)

@Composable
private fun bmiAdvice(cat: BmiCategory): String = stringResource(
    when (cat) {
        BmiCategory.UNDERWEIGHT -> R.string.bmi_advice_under
        BmiCategory.NORMAL -> R.string.bmi_advice_normal
        BmiCategory.OVERWEIGHT -> R.string.bmi_advice_over
        BmiCategory.OBESE -> R.string.bmi_advice_obese
    }
)

@Composable
private fun BmiScaleBar(pointerFraction: Float) {
    val colors = listOf(BmiBlue, AccentGreen, BmiOrange, BmiRed)
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(colors = colors))
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val barH = 12.dp.toPx()
                val top = (h - barH) / 2f
                val x = pointerFraction * w
                val tri = Path().apply {
                    moveTo(x, top + barH + 2.dp.toPx())
                    lineTo(x - 8.dp.toPx(), top + barH + 2.dp.toPx() + 10.dp.toPx())
                    lineTo(x + 8.dp.toPx(), top + barH + 2.dp.toPx() + 10.dp.toPx())
                    close()
                }
                drawPath(tri, color = Color.White)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.bmi_label_under), color = TextSecondary, fontSize = 10.sp)
            Text(stringResource(R.string.bmi_label_normal), color = TextSecondary, fontSize = 10.sp)
            Text(stringResource(R.string.bmi_label_over), color = TextSecondary, fontSize = 10.sp)
            Text(stringResource(R.string.bmi_label_obese), color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PersonalInfoCard(profile: UserProfile?) {
    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.profile_personal_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(12.dp))
            profileInfoRow(stringResource(R.string.auth_full_name), profile?.name ?: "—")
            HDivider()
            profileInfoRow(stringResource(R.string.auth_email), profile?.email ?: "—")
            HDivider()
            profileInfoRow(
                stringResource(R.string.profile_label_gender),
                profile?.gender?.let { genderRu(it) } ?: "—"
            )
            HDivider()
            profileInfoRow(
                stringResource(R.string.profile_label_age),
                profile?.age?.toString() ?: "—"
            )
            HDivider()
            profileInfoRow(
                stringResource(R.string.profile_label_height),
                profile?.heightCm?.let { "${it.toInt()} ${stringResource(R.string.profile_stat_cm)}" } ?: "—"
            )
            HDivider()
            profileInfoRow(
                stringResource(R.string.profile_label_weight),
                profile?.weightKg?.let { "${it.toInt()} ${stringResource(R.string.profile_stat_kg)}" } ?: "—"
            )
        }
    }
}

@Composable
private fun genderRu(g: String) = when (g) {
    "Male" -> stringResource(R.string.survey_gender_male)
    "Female" -> stringResource(R.string.survey_gender_female)
    else -> g
}

@Composable
private fun profileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun HDivider() {
    HorizontalDivider(thickness = 1.dp, color = BorderColor)
}

@Composable
private fun GoalReadOnlyCard(profile: UserProfile?, onChangeGoal: () -> Unit) {
    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.profile_goal_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(12.dp))
            val g = profile?.goal
            if (g == null) {
                Text("—", color = TextSecondary)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(AccentCyan.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .border(1.dp, AccentCyan, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(goalLabel(g), color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
            TextButton(
                onClick = onChangeGoal,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.profile_change_goal), color = AccentCyan)
            }
        }
    }
}
