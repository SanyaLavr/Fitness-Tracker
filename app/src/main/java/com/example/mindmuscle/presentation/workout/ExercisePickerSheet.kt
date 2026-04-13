package com.example.mindmuscle.presentation.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.catalog.ExerciseCatalog
import com.example.mindmuscle.domain.model.Exercise
import com.example.mindmuscle.ui.exercise.ExerciseAssetThumbnail
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

fun catalogExercises(): List<Exercise> = ExerciseCatalog.all

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    pickedThisSession: Set<Int>,
    onPickExercise: (Exercise) -> Unit
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.85f).dp
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BgCard,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.5f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxH)
        ) {
            ExercisePickerSheetContent(
                modifier = Modifier.fillMaxSize(),
                pickedThisSession = pickedThisSession,
                onPickExercise = {
                    onPickExercise(it)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun ExercisePickerSheetContent(
    modifier: Modifier = Modifier,
    pickedThisSession: Set<Int>,
    onPickExercise: (Exercise) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var chipFilter by remember { mutableStateOf<String?>(null) }

    val filterLabels = listOf(
        null to stringResource(R.string.workout_filter_all),
        "Chest" to stringResource(R.string.workout_filter_chest),
        "Back" to stringResource(R.string.workout_filter_back),
        "Shoulders" to stringResource(R.string.workout_filter_shoulders),
        "Arms" to stringResource(R.string.workout_filter_arms),
        "Legs" to stringResource(R.string.workout_filter_legs),
        "Abs" to stringResource(R.string.workout_filter_abs),
        "Cardio" to stringResource(R.string.workout_filter_cardio)
    )

    val filtered = remember(query, chipFilter) {
        ExerciseCatalog.all.filter { ex ->
            val q = query.trim().lowercase()
            (q.isEmpty() || ex.name.lowercase().contains(q)) &&
                (chipFilter == null || ex.muscleGroup == chipFilter)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Text(
            stringResource(R.string.workout_picker_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.workout_picker_search), color = TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentCyan,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = AccentCyan
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterLabels.forEach { (key, label) ->
                val selected = chipFilter == key
                val bg = if (selected) AccentCyan.copy(alpha = 0.15f) else BgPrimary
                val borderC = if (selected) AccentCyan else BorderColor
                Text(
                    text = label,
                    color = if (selected) AccentCyan else TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bg, RoundedCornerShape(20.dp))
                        .border(1.dp, borderC, RoundedCornerShape(20.dp))
                        .clickable { chipFilter = key }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { ex ->
                ExercisePickerRow(
                    exercise = ex,
                    wasPicked = pickedThisSession.contains(ex.id),
                    onAdd = { onPickExercise(ex) }
                )
            }
        }
    }
}

@Composable
private fun ExercisePickerRow(
    exercise: Exercise,
    wasPicked: Boolean,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgPrimary, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExerciseAssetThumbnail(
            exerciseId = exercise.id,
            muscleGroup = exercise.muscleGroup,
            contentDescription = exercise.name,
            size = 40.dp
        )
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(exercise.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(exercise.equipment, color = TextSecondary, fontSize = 11.sp)
        }
        IconButton(onClick = onAdd) {
            if (wasPicked) {
                Icon(Icons.Default.Check, null, tint = AccentGreen)
            } else {
                Icon(Icons.Default.Add, null, tint = AccentCyan)
            }
        }
    }
}
