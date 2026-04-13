package com.example.mindmuscle.presentation.workout

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton as M3TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.mindmuscle.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mindmuscle.data.workout.PendingWorkoutExtras
import com.example.mindmuscle.domain.model.Exercise
import com.example.mindmuscle.domain.model.isBodyweight
import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.WorkoutExercise
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.exercise.ExerciseAssetThumbnail
import com.example.mindmuscle.ui.theme.TextSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max as kotlinMax

internal data class ActiveSetUi(
    val id: Long,
    val setNumber: Int,
    val weightText: String,
    val repsText: String,
    val completed: Boolean
)

internal data class ActiveExerciseUi(
    val rowKey: Long,
    val exercise: Exercise,
    val sets: SnapshotStateList<ActiveSetUi>
)

private data class SummaryDraft(
    val durationMinutes: Int,
    val volumeKg: Int,
    val totalSets: Int,
    val exerciseCount: Int,
    val prLine: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    repeatSession: WorkoutSession?,
    workoutExtras: PendingWorkoutExtras = PendingWorkoutExtras(false, null, null),
    onFinished: () -> Unit,
    viewModel: ActiveWorkoutViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val defaultTitle = stringResource(R.string.workout_default_name)
    var workoutName by remember(repeatSession?.id) {
        mutableStateOf(repeatSession?.name ?: defaultTitle)
    }
    val titleInteraction = remember { MutableInteractionSource() }
    val titleFocused by titleInteraction.collectIsFocusedAsState()

    val exercises = remember(repeatSession?.id) { mutableStateListOf<ActiveExerciseUi>() }
    var nextRowKey by remember { mutableLongStateOf(1L) }
    fun allocId(): Long = nextRowKey++

    var pickedIds by remember { mutableStateOf(emptySet<Int>()) }
    LaunchedEffect(repeatSession?.id) {
        pickedIds = repeatSession?.exercises?.map { it.exercise.id }?.toSet() ?: emptySet()
        if (repeatSession == null) return@LaunchedEffect
        exercises.clear()
        for (we in repeatSession.exercises) {
            val sets = mutableStateListOf<ActiveSetUi>()
            if (we.sets.isEmpty()) {
                sets.add(ActiveSetUi(allocId(), 1, "", "", false))
            } else {
                for (se in we.sets) {
                    val wTxt = if (we.exercise.isBodyweight()) {
                        ""
                    } else if (se.weightKg > 0f) {
                        trimFloat(se.weightKg)
                    } else {
                        ""
                    }
                    val rTxt = if (se.reps > 0) se.reps.toString() else ""
                    sets.add(
                        ActiveSetUi(
                            id = allocId(),
                            setNumber = se.setNumber,
                            weightText = wTxt,
                            repsText = rTxt,
                            completed = false
                        )
                    )
                }
            }
            exercises.add(ActiveExerciseUi(allocId(), we.exercise, sets))
        }
    }
    var showPicker by remember { mutableStateOf(false) }
    var showSummary by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var summaryNotes by remember { mutableStateOf("") }

    var elapsedSec by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSec++
        }
    }

    var restVisible by remember { mutableStateOf(false) }
    var restRemaining by remember { mutableIntStateOf(0) }
    var restTotal by remember { mutableIntStateOf(90) }
    var restJob by remember { mutableStateOf<Job?>(null) }

    fun vibrateDone() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(300)
        }
    }

    fun runRestCompletion() {
        vibrateDone()
        scope.launch {
            snackbarHostState.showSnackbar(context.getString(R.string.workout_rest_complete_snack))
            delay(3000)
            restVisible = false
            restRemaining = 0
        }
    }

    fun tickRest() {
        restJob?.cancel()
        restJob = scope.launch {
            while (isActive && restRemaining > 0) {
                delay(1000)
                if (!isActive) return@launch
                restRemaining--
            }
            if (!isActive || !restVisible) return@launch
            runRestCompletion()
        }
    }

    fun startRestTimer(seconds: Int = 90) {
        restJob?.cancel()
        restTotal = kotlinMax(1, seconds)
        restRemaining = restTotal
        restVisible = true
        tickRest()
    }

    fun adjustRest(delta: Int) {
        restRemaining = (restRemaining + delta).coerceAtLeast(0)
        restTotal = kotlinMax(restTotal, restRemaining)
        if (!restVisible) return
        restJob?.cancel()
        if (restRemaining <= 0) {
            restVisible = false
            restRemaining = 0
            return
        }
        tickRest()
    }

    fun skipRest() {
        restJob?.cancel()
        restVisible = false
        restRemaining = 0
    }

    fun formatTime(total: Int): String {
        val m = total / 60
        val s = total % 60
        return "%02d:%02d".format(m, s)
    }

    fun parseActiveToSession(notes: String): WorkoutSession {
        val listEx = exercises.map { ui ->
            val sets = ui.sets.mapIndexed { idx, row ->
                val wKg = if (ui.exercise.isBodyweight()) {
                    0f
                } else {
                    row.weightText.replace(',', '.').toFloatOrNull() ?: 0f
                }
                SetEntry(
                    setNumber = idx + 1,
                    weightKg = wKg,
                    reps = row.repsText.toIntOrNull() ?: 0,
                    isCompleted = row.completed
                )
            }
            WorkoutExercise(ui.exercise, sets)
        }
        var vol = 0f
        var setCount = 0
        for (we in listEx) {
            for (s in we.sets) {
                if (s.isCompleted) {
                    vol += s.weightKg * s.reps
                    setCount++
                }
            }
        }
        var hasPr = false
        var prName: String? = null
        var prW: Float? = null
        var prR: Int? = null
        out@
        for (we in listEx) {
            val hist = viewModel.getHistoricalBestVolumeSet(we.exercise.id)
            for (s in we.sets) {
                if (!s.isCompleted) continue
                val v = s.weightKg * s.reps
                val prev = hist?.let { it.weightKg * it.reps } ?: 0f
                if (hist != null && v > prev) {
                    hasPr = true
                    prName = we.exercise.name
                    prW = s.weightKg
                    prR = s.reps
                    break@out
                }
            }
        }
        return WorkoutSession(
            id = UUID.randomUUID().toString(),
            name = workoutName.ifBlank { defaultTitle },
            date = System.currentTimeMillis(),
            durationSeconds = elapsedSec,
            exercises = listEx,
            notes = notes,
            totalVolumeKg = vol,
            hasPR = hasPr,
            prExerciseName = prName,
            prWeightKg = prW,
            prReps = prR
        )
    }

    fun summaryStats(): SummaryDraft {
        var vol = 0f
        var setCount = 0
        for (ui in exercises) {
            for (s in ui.sets) {
                if (s.completed) {
                    val w = if (ui.exercise.isBodyweight()) 0f else s.weightText.replace(',', '.').toFloatOrNull() ?: 0f
                    val r = s.repsText.toIntOrNull() ?: 0
                    vol += w * r
                    setCount++
                }
            }
        }
        var hasPr = false
        var prLine: String? = null
        out@
        for (ui in exercises) {
            val hist = viewModel.getHistoricalBestVolumeSet(ui.exercise.id)
            for (s in ui.sets) {
                if (!s.completed) continue
                val w = if (ui.exercise.isBodyweight()) 0f else s.weightText.replace(',', '.').toFloatOrNull() ?: 0f
                val r = s.repsText.toIntOrNull() ?: 0
                val v = w * r
                val prev = hist?.let { it.weightKg * it.reps } ?: 0f
                if (hist != null && v > prev) {
                    hasPr = true
                    prLine = context.getString(
                        R.string.workout_pr_banner_format,
                        ui.exercise.name,
                        trimFloat(w),
                        r
                    )
                    break@out
                }
            }
        }
        return SummaryDraft(
            durationMinutes = kotlinMax(1, (elapsedSec + 59) / 60),
            volumeKg = vol.toInt(),
            totalSets = setCount,
            exerciseCount = exercises.size,
            prLine = if (hasPr) prLine else null
        )
    }

    val draft = if (showSummary) summaryStats() else SummaryDraft(0, 0, 0, 0, null)

    val progressionHint = if (
        showSummary &&
        workoutExtras.fromPreset &&
        exercises.isNotEmpty() &&
        exercises.all { ex -> ex.sets.isNotEmpty() && ex.sets.all { it.completed } }
    ) {
        context.getString(R.string.workout_progression_hint, workoutExtras.presetDisplayName.orEmpty())
    } else {
        null
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = BgPrimary,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(BgPrimary)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showCancelDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = TextPrimary)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "${stringResource(R.string.workout_screen_title)} · ${formatTime(elapsedSec)}",
                        color = AccentCyan,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Button(
                    onClick = {
                        summaryNotes = ""
                        showSummary = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.workout_finish))
                }
            }
        },
        bottomBar = {
            Column(Modifier.navigationBarsPadding()) {
                RestTimerCard(
                    visible = restVisible,
                    remainingSeconds = restRemaining,
                    totalSeconds = restTotal,
                    onMinus15 = { adjustRest(-15) },
                    onPlus15 = { adjustRest(15) },
                    onSkip = { skipRest() },
                    modifier = Modifier
                        .zIndex(2f)
                        .padding(horizontal = 16.dp)
                )
                Button(
                    onClick = { showPicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.workout_add_exercise))
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                BasicTextField(
                    value = workoutName,
                    onValueChange = { workoutName = it },
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(AccentCyan),
                    interactionSource = titleInteraction,
                    decorationBox = { inner ->
                        Column {
                            inner()
                            HorizontalDivider(
                                thickness = if (titleFocused) 2.dp else 1.dp,
                                color = if (titleFocused) AccentCyan else BorderColor
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
            }
            items(exercises, key = { it.rowKey }) { exUi ->
                ExerciseCard(
                    ui = exUi,
                    allocId = { allocId() },
                    onRemove = { exercises.remove(exUi) },
                    onRestAfterCheck = { startRestTimer(90) }
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.workout_cancel_title), color = TextPrimary) },
            text = { Text(stringResource(R.string.workout_cancel_message), color = TextSecondary) },
            confirmButton = {
                M3TextButton(onClick = { onFinished() }) {
                    Text(stringResource(R.string.workout_cancel_confirm), color = AccentCyan)
                }
            },
            dismissButton = {
                M3TextButton(onClick = { showCancelDialog = false }) {
                    Text(stringResource(R.string.profile_logout_cancel))
                }
            },
            containerColor = BgCard
        )
    }

    ExercisePickerBottomSheet(
        visible = showPicker,
        onDismiss = { showPicker = false },
        pickedThisSession = pickedIds,
        onPickExercise = { ex ->
            val sets = mutableStateListOf(ActiveSetUi(allocId(), 1, "", "", false))
            exercises.add(ActiveExerciseUi(allocId(), ex, sets))
            pickedIds = pickedIds + ex.id
        }
    )

    WorkoutSummarySheet(
        visible = showSummary,
        durationMinutes = draft.durationMinutes,
        volumeKg = draft.volumeKg,
        totalSets = draft.totalSets,
        exerciseCount = draft.exerciseCount,
        prBanner = draft.prLine,
        progressionHint = progressionHint,
        notes = summaryNotes,
        onNotesChange = { summaryNotes = it },
        onDismiss = { showSummary = false },
        onDiscard = { showSummary = false },
        onSave = {
            val session = parseActiveToSession(summaryNotes)
            viewModel.completeWorkout(session)
            showSummary = false
            onFinished()
        }
    )
}

private fun trimFloat(v: Float): String =
    if (v % 1f == 0f) v.toInt().toString() else "%.1f".format(v)

@Composable
private fun ExerciseCard(
    ui: ActiveExerciseUi,
    allocId: () -> Long,
    onRemove: () -> Unit,
    onRestAfterCheck: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val bodyweight = ui.exercise.isBodyweight()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseAssetThumbnail(
                exerciseId = ui.exercise.id,
                muscleGroup = ui.exercise.muscleGroup,
                contentDescription = ui.exercise.name,
                size = 48.dp,
                modifier = Modifier.padding(end = 10.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(ui.exercise.name, color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    ui.exercise.muscleGroup,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .background(BgPrimary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = TextSecondary)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = BgCard
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.workout_remove_exercise), color = TextPrimary) },
                        onClick = {
                            menuExpanded = false
                            onRemove()
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                TableHeader(
                    stringResource(R.string.workout_col_set),
                    Modifier.fillMaxWidth(),
                    TextAlign.Center
                )
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                TableHeader(
                    if (bodyweight) stringResource(R.string.workout_previous_empty)
                    else stringResource(R.string.workout_col_kg),
                    Modifier.fillMaxWidth(),
                    TextAlign.Center
                )
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                TableHeader(
                    stringResource(R.string.workout_col_reps),
                    Modifier.fillMaxWidth(),
                    TextAlign.Center
                )
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                TableHeader("✓", Modifier.fillMaxWidth(), TextAlign.Center)
            }
        }
        HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))
        ui.sets.forEachIndexed { index, row ->
            key(row.id) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandVertically() + slideInVertically { it / 2 }
                ) {
                    val cur = ui.sets[index]
                    SetRow(
                        set = cur,
                        bodyweight = bodyweight,
                        onWeight = { text ->
                            val c = ui.sets[index]
                            ui.sets[index] = c.copy(weightText = text)
                        },
                        onReps = { text ->
                            val c = ui.sets[index]
                            ui.sets[index] = c.copy(repsText = text)
                        },
                        onChecked = { checked ->
                            val c = ui.sets[index]
                            ui.sets[index] = c.copy(completed = checked)
                            if (checked) onRestAfterCheck()
                        }
                    )
                }
            }
        }
        M3TextButton(
            onClick = {
                val nextNum = ui.sets.size + 1
                ui.sets.add(ActiveSetUi(allocId(), nextNum, "", "", false))
            },
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(stringResource(R.string.workout_add_set), color = AccentCyan)
        }
    }
}

@Composable
private fun TableHeader(text: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(
        text = text.uppercase(),
        color = TextSecondary,
        fontSize = 11.sp,
        modifier = modifier,
        textAlign = align
    )
}

@Composable
private fun SetRow(
    set: ActiveSetUi,
    bodyweight: Boolean,
    onWeight: (String) -> Unit,
    onReps: (String) -> Unit,
    onChecked: (Boolean) -> Unit
) {
    val bg = if (set.completed) AccentCyan.copy(0.08f) else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                "${set.setNumber}",
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (bodyweight) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp, max = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.workout_previous_empty),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                OutlinedTextField(
                    value = set.weightText,
                    onValueChange = onWeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp, max = 48.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp, textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = AccentCyan,
                        focusedContainerColor = BgPrimary,
                        unfocusedContainerColor = BgPrimary
                    )
                )
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            OutlinedTextField(
                value = set.repsText,
                onValueChange = onReps,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp, max = 48.dp),
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp, textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = AccentCyan,
                    focusedContainerColor = BgPrimary,
                    unfocusedContainerColor = BgPrimary
                )
            )
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SetCheckBox(checked = set.completed, onCheckedChange = onChecked)
        }
    }
}

@Composable
private fun SetCheckBox(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(BorderStroke(1.dp, AccentCyan), RoundedCornerShape(4.dp))
            .background(if (checked) AccentCyan else Color.Transparent)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}
