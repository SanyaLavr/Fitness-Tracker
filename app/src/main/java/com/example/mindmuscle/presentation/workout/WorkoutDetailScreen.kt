package com.example.mindmuscle.presentation.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.isBodyweight
import com.example.mindmuscle.ui.exercise.ExerciseAssetThumbnail
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.MindMuscleCompactTopAppBar
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    onBack: () -> Unit,
    onRepeat: (String) -> Unit,
    viewModel: WorkoutDetailViewModel = hiltViewModel()
) {
    val session = viewModel.getSession()
    if (session == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val locale = Locale("ru", "RU")
    val zoned = Instant.ofEpochMilli(session.date).atZone(ZoneId.systemDefault())
    val dateFmt = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", locale)
    val dateStr = zoned.format(dateFmt)
    val durationMin = (session.durationSeconds + 59) / 60

    Scaffold(
        containerColor = BgPrimary,
        topBar = {
            MindMuscleCompactTopAppBar(
                title = {
                    Text(
                        session.name,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = TextPrimary)
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = { onRepeat(session.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.workout_detail_repeat))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(dateStr, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                Text(
                    stringResource(R.string.workout_detail_meta_format, durationMin, formatVolumeKg(session.totalVolumeKg.toInt())),
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            itemsIndexed(session.exercises, key = { i, _ -> i }) { _, we ->
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExerciseAssetThumbnail(
                            exerciseId = we.exercise.id,
                            muscleGroup = we.exercise.muscleGroup,
                            contentDescription = we.exercise.name,
                            size = 36.dp,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                        Text(
                            we.exercise.name,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    we.sets.forEach { se ->
                        val isPr = session.hasPR &&
                            session.prExerciseName == we.exercise.name &&
                            session.prWeightKg == se.weightKg &&
                            session.prReps == se.reps &&
                            se.isCompleted
                        val mark = if (se.isCompleted) "✓" else "—"
                        val line = if (we.exercise.isBodyweight()) {
                            stringResource(
                                R.string.workout_detail_set_line_bodyweight,
                                se.setNumber,
                                se.reps,
                                mark
                            )
                        } else {
                            stringResource(
                                R.string.workout_detail_set_line,
                                se.setNumber,
                                trimFloatStatic(se.weightKg),
                                se.reps,
                                mark
                            )
                        }
                        Text(
                            line,
                            color = if (isPr) AccentGreen else TextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (session.notes.isNotBlank()) {
                item {
                    Text(stringResource(R.string.workout_detail_notes), color = TextSecondary, fontWeight = FontWeight.Bold)
                    Text(session.notes, color = TextPrimary, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

private fun trimFloatStatic(v: Float): String =
    if (v % 1f == 0f) v.toInt().toString() else "%.1f".format(v)
