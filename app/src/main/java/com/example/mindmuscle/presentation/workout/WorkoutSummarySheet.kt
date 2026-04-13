package com.example.mindmuscle.presentation.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSummarySheet(
    visible: Boolean,
    durationMinutes: Int,
    volumeKg: Int,
    totalSets: Int,
    exerciseCount: Int,
    prBanner: String?,
    progressionHint: String?,
    notes: String,
    onNotesChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BgCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                stringResource(R.string.workout_summary_title),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryStat(
                    label = stringResource(R.string.workout_summary_duration),
                    value = stringResource(R.string.workout_summary_min_format, durationMinutes),
                    modifier = Modifier.weight(1f)
                )
                SummaryStat(
                    label = stringResource(R.string.workout_summary_volume),
                    value = formatVolumeKg(volumeKg),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryStat(
                    label = stringResource(R.string.workout_summary_sets),
                    value = totalSets.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryStat(
                    label = stringResource(R.string.workout_summary_exercises),
                    value = exerciseCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
            if (prBanner != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    prBanner,
                    color = TextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AccentGreen.copy(0.18f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (progressionHint != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    progressionHint,
                    color = TextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BorderColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                placeholder = {
                    Text(stringResource(R.string.workout_summary_notes_placeholder), color = TextSecondary)
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = AccentCyan
                )
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDiscard) {
                    Text(stringResource(R.string.workout_summary_discard), color = TextSecondary)
                }
            }
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.workout_summary_save), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(BgCard, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
    }
}

fun formatVolumeKg(kg: Int): String {
    val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("ru", "RU"))
    return "${nf.format(kg.toLong())} кг"
}
