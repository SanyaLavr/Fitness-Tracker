package com.example.mindmuscle.presentation.workout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.isBodyweight
import com.example.mindmuscle.domain.preset.OneRmEpley
import com.example.mindmuscle.domain.preset.PresetCategory
import com.example.mindmuscle.domain.preset.PresetDifficulty
import com.example.mindmuscle.ui.exercise.ExerciseAssetThumbnail
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.MindMuscleCompactTopAppBar
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetWorkoutSetupScreen(
    onBack: () -> Unit,
    onStartSession: () -> Unit,
    viewModel: PresetWorkoutSetupViewModel = hiltViewModel()
) {
    val lines by viewModel.lines.collectAsState()
    val template = viewModel.template()
    var showPicker by remember { mutableStateOf(false) }
    val pickedIds = remember(lines) { lines.map { it.exercise.id }.toSet() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        topBar = {
            MindMuscleCompactTopAppBar(
                title = {
                    Text(
                        template.name,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showPicker = true }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.preset_add_exercise_cd), tint = AccentCyan)
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    if (lines.isEmpty()) return@Button
                    viewModel.enqueueStartSession(onStartSession)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.preset_calculate_start))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(template.description, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = {},
                        label = { Text(stringResource(template.category.labelRes())) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = BgCard,
                            labelColor = TextPrimary
                        ),
                        border = BorderStroke(1.dp, BorderColor)
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(stringResource(template.difficulty.labelRes())) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = BgCard,
                            labelColor = AccentCyan
                        ),
                        border = BorderStroke(1.dp, AccentCyan)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.preset_how_it_works), color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.preset_how_it_works_body), color = TextSecondary, fontSize = 13.sp)
            }
            items(lines, key = { it.rowKey }) { line ->
                PresetLineCard(
                    line = line,
                    onWeightTest = { viewModel.updateTestWeight(line.rowKey, it) },
                    onRepsTest = { viewModel.updateTestReps(line.rowKey, it) },
                    onSets = { viewModel.updateSets(line.rowKey, it) },
                    onRepsPerSet = { viewModel.updateRepsPerSet(line.rowKey, it) },
                    onRemove = { viewModel.removeLine(line.rowKey) }
                )
            }
        }
    }

    ExercisePickerBottomSheet(
        visible = showPicker,
        onDismiss = { showPicker = false },
        pickedThisSession = pickedIds,
        onPickExercise = { ex ->
            viewModel.addExercise(ex)
            showPicker = false
        }
    )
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
private fun PresetLineCard(
    line: PresetLineEditor,
    onWeightTest: (String) -> Unit,
    onRepsTest: (String) -> Unit,
    onSets: (Int) -> Unit,
    onRepsPerSet: (Int) -> Unit,
    onRemove: () -> Unit
) {
    val bw = line.exercise.isBodyweight()
    val oneRm = line.estimatedOneRmKg()
    val pct = (OneRmEpley.fractionOfOneRmForReps(line.repsPerSet) * 100f).toInt()
    val previewKg = when {
        bw -> null
        oneRm != null && oneRm > 0f -> OneRmEpley.workingWeightKg(oneRm, line.repsPerSet)
        else -> OneRmEpley.roundToStep2_5(line.defaultWeightKg)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            ExerciseAssetThumbnail(
                exerciseId = line.exercise.id,
                muscleGroup = line.exercise.muscleGroup,
                contentDescription = line.exercise.name,
                size = 44.dp,
                modifier = Modifier.padding(end = 10.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(line.exercise.name, color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    stringResource(R.string.preset_line_sets_reps, line.sets, line.repsPerSet),
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.preset_remove_line_cd), tint = TextSecondary)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = line.sets.toString(),
                onValueChange = { it.toIntOrNull()?.let(onSets) },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.preset_sets), fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                colors = fieldColors()
            )
            OutlinedTextField(
                value = line.repsPerSet.toString(),
                onValueChange = { it.toIntOrNull()?.let(onRepsPerSet) },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.preset_reps_per_set), fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                colors = fieldColors()
            )
        }
        if (!bw) {
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.preset_test_prompt),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = line.testWeightText,
                    onValueChange = onWeightTest,
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.preset_my_weight_kg), fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = line.testRepsText,
                    onValueChange = onRepsTest,
                    modifier = Modifier.width(100.dp),
                    label = { Text(stringResource(R.string.preset_test_reps), fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    colors = fieldColors()
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        if (!bw) {
            val rmText = if (oneRm != null && oneRm > 0f) {
                stringResource(R.string.preset_one_rm_approx, formatKg(oneRm))
            } else {
                stringResource(R.string.preset_one_rm_unknown)
            }
            Text(rmText, color = TextPrimary, fontSize = 13.sp)
            val pv = previewKg?.let { formatKg(it) } ?: "—"
            Text(
                stringResource(R.string.preset_preview_working, pv, line.repsPerSet, pct),
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        } else {
            Text(stringResource(R.string.preset_bodyweight_note), color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentCyan,
    unfocusedBorderColor = BorderColor,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = AccentCyan,
    focusedLabelColor = TextSecondary,
    unfocusedLabelColor = TextSecondary,
    focusedContainerColor = BgPrimary,
    unfocusedContainerColor = BgPrimary
)

private fun formatKg(v: Float): String =
    if (v % 1f == 0f) v.toInt().toString() else "%.1f".format(v)
