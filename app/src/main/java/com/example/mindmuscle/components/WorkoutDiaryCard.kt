package com.example.mindmuscle.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.TextSecondary
import com.example.mindmuscle.domain.model.WorkoutSession

@Composable
fun WorkoutDiaryCard(
    lastWorkout: WorkoutSession? = null,
    onLogWorkout: () -> Unit = {}
) {
    val showEmpty = lastWorkout == null

    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.workout_today_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = if (lastWorkout != null) {
                    stringResource(R.string.workout_home_subtitle_template, lastWorkout.name)
                } else {
                    stringResource(R.string.workout_subtitle_push)
                },
                style = MaterialTheme.typography.titleMedium
            )

            if (showEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = stringResource(R.string.workout_empty_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.workout_empty_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                lastWorkout!!.exercises.forEach { we ->
                    val done = we.sets.filter { it.isCompleted }
                    if (done.isEmpty()) return@forEach
                    val parts = done.map { s ->
                        "${fmtWeight(s.weightKg)}×${s.reps}"
                    }
                    Text(
                        text = "${we.exercise.name}: ${parts.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            if (!showEmpty) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                stringResource(
                                    R.string.workout_volume_format,
                                    lastWorkout!!.totalVolumeKg.toInt()
                                )
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = BgCard2,
                            labelColor = Color.White
                        ),
                        border = BorderStroke(1.dp, AccentCyan)
                    )
                    if (lastWorkout!!.hasPR) {
                        AssistChip(
                            onClick = {},
                            label = { Text(stringResource(R.string.workout_history_pr_chip)) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = BgCard2,
                                labelColor = AccentGreen
                            ),
                            border = BorderStroke(1.dp, AccentGreen)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { onLogWorkout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = AccentCyan
                ),
                border = BorderStroke(1.dp, AccentCyan)
            ) {
                Text(stringResource(R.string.workout_log_button))
            }
        }
    }
}

private fun fmtWeight(w: Float): String =
    if (w % 1f == 0f) w.toInt().toString() else "%.1f".format(w)
