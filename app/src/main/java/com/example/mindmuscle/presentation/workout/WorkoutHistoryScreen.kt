package com.example.mindmuscle.presentation.workout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.preset.PresetCategory
import com.example.mindmuscle.domain.preset.PresetDifficulty
import com.example.mindmuscle.domain.preset.PresetWorkoutLibrary
import com.example.mindmuscle.domain.preset.PresetWorkoutTemplate
import com.example.mindmuscle.components.LogoutConfirmationDialog
import com.example.mindmuscle.components.MainTabTopBar
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutHistoryScreen(
    onSelectWorkout: (String) -> Unit,
    onStartWorkout: () -> Unit,
    onOpenPresetSetup: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: WorkoutHistoryViewModel = hiltViewModel()
) {
    val workouts by viewModel.workouts.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        topBar = { MainTabTopBar(onLogoutClick = { showLogoutDialog = true }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onStartWorkout,
                modifier = Modifier.shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    spotColor = AccentCyan.copy(alpha = 0.4f),
                    ambientColor = AccentCyan.copy(alpha = 0.4f)
                ),
                shape = CircleShape,
                containerColor = AccentCyan,
                contentColor = Color(0xFF0D0F14),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.workout_fab_add_cd))
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.workout_tab_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            item {
                Text(
                    stringResource(R.string.workout_ready_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
            }
            items(PresetWorkoutLibrary.all, key = { it.id }) { template ->
                PresetWorkoutCard(
                    template = template,
                    onClick = { onOpenPresetSetup(template.id) }
                )
            }
            item {
                Text(
                    stringResource(R.string.workout_history_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }
            if (workouts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(48.dp).padding(bottom = 12.dp)
                        )
                        Text(
                            stringResource(R.string.workout_history_empty),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            stringResource(R.string.workout_history_tap_plus),
                            color = TextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(workouts, key = { it.id }) { session ->
                    WorkoutHistoryCard(
                        session = session,
                        onClick = { onSelectWorkout(session.id) }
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
private fun PresetWorkoutCard(
    template: PresetWorkoutTemplate,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            AssistChip(
                onClick = {},
                label = { Text(stringResource(template.category.labelRes())) },
                colors = AssistChipDefaults.assistChipColors(containerColor = BgPrimary, labelColor = TextPrimary),
                border = BorderStroke(1.dp, BorderColor)
            )
            AssistChip(
                onClick = {},
                label = { Text(stringResource(template.difficulty.labelRes())) },
                colors = AssistChipDefaults.assistChipColors(containerColor = BgPrimary, labelColor = AccentCyan),
                border = BorderStroke(1.dp, AccentCyan)
            )
        }
        Text(
            template.name,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            template.description,
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            stringResource(R.string.preset_card_exercise_count, template.exercises.size),
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun PresetCategory.labelRes(): Int = when (this) {
    PresetCategory.CHEST -> R.string.preset_cat_chest
    PresetCategory.BACK -> R.string.preset_cat_back
    PresetCategory.LEGS -> R.string.preset_cat_legs
    PresetCategory.SHOULDERS -> R.string.preset_cat_shoulders
    PresetCategory.ARMS -> R.string.preset_cat_arms
    PresetCategory.FULL_BODY -> R.string.preset_cat_full_body
}

@Composable
private fun PresetDifficulty.labelRes(): Int = when (this) {
    PresetDifficulty.BEGINNER -> R.string.preset_diff_beginner
    PresetDifficulty.INTERMEDIATE -> R.string.preset_diff_intermediate
    PresetDifficulty.ADVANCED -> R.string.preset_diff_advanced
}

@Composable
private fun WorkoutHistoryCard(
    session: WorkoutSession,
    onClick: () -> Unit
) {
    val locale = Locale("ru", "RU")
    val zoned = Instant.ofEpochMilli(session.date).atZone(ZoneId.systemDefault())
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", locale)
    val dateStr = zoned.format(formatter)
    val durationMin = (session.durationSeconds + 59) / 60
    val names = session.exercises.map { it.exercise.name }
    val summary = when {
        names.isEmpty() -> ""
        names.size <= 2 -> names.joinToString(", ")
        else -> stringResource(R.string.workout_history_more_format, names[0], names[1], names.size - 2)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            dateStr.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() },
            color = TextSecondary,
            fontSize = 12.sp
        )
        Text(
            session.name,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = {},
                label = { Text(stringResource(R.string.workout_history_chip_min, durationMin)) },
                colors = AssistChipDefaults.assistChipColors(containerColor = BgCard, labelColor = TextPrimary),
                border = BorderStroke(1.dp, AccentCyan)
            )
            AssistChip(
                onClick = {},
                label = { Text(formatVolumeKg(session.totalVolumeKg.toInt())) },
                colors = AssistChipDefaults.assistChipColors(containerColor = BgCard, labelColor = TextPrimary),
                border = BorderStroke(1.dp, BorderColor)
            )
            if (session.hasPR) {
                AssistChip(
                    onClick = {},
                    label = { Text(stringResource(R.string.workout_history_pr_chip)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = AccentGreen.copy(alpha = 0.2f),
                        labelColor = AccentGreen
                    ),
                    border = BorderStroke(1.dp, AccentGreen)
                )
            }
        }
        Text(
            summary,
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
