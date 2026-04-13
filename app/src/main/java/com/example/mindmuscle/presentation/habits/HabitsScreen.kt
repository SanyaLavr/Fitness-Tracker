package com.example.mindmuscle.presentation.habits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.model.addCalendarDays
import com.example.mindmuscle.domain.model.stripTime
import com.example.mindmuscle.components.LogoutConfirmationDialog
import com.example.mindmuscle.components.MainTabTopBar
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.random.Random
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val milestoneDays = setOf(3, 7, 14, 30, 60, 100)

private fun weekCompletionPercent(habits: List<Habit>): Int {
    if (habits.isEmpty()) return 0
    val today = stripTime(System.currentTimeMillis())
    val oldest = addCalendarDays(today, -6)
    val count = habits.flatMap { it.completedDates }
        .map { stripTime(it) }
        .count { it in oldest..today }
    val denom = habits.size * 7
    return (count * 100 / denom.coerceAtLeast(1)).coerceIn(0, 100)
}

private fun overallConsistencyPercent(habits: List<Habit>): Int {
    if (habits.isEmpty()) return 0
    val today = stripTime(System.currentTimeMillis())
    val sevenStart = addCalendarDays(today, -6)
    val count = habits.flatMap { it.completedDates }
        .map { stripTime(it) }
        .count { it >= sevenStart && it <= today }
    val denom = habits.size * 7
    return (count * 100 / denom.coerceAtLeast(1)).coerceIn(0, 100)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onLogout: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val habits by viewModel.habits.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var showEditSheet by remember { mutableStateOf(false) }
    val habitUpdatedMsg = context.getString(R.string.habits_updated_snackbar)
    var deleteTarget by remember { mutableStateOf<Habit?>(null) }
    var milestone by remember { mutableStateOf<Pair<Habit, Int>?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        topBar = { MainTabTopBar(onLogoutClick = { showLogoutDialog = true }) },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                val isHabitUpdated = data.visuals.message == habitUpdatedMsg
                Snackbar(
                    snackbarData = data,
                    containerColor = if (isHabitUpdated) AccentGreen else BgCard2,
                    contentColor = if (isHabitUpdated) BgPrimary else TextPrimary
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (habits.isEmpty()) {
                EmptyHabitsState(onAdd = { showAdd = true })
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        HabitsTopBar(onAdd = { showAdd = true })
                    }
                    item {
                        SummaryRow(
                            bestStreak = habits.maxOfOrNull { it.longestStreak() } ?: 0,
                            todayDone = habits.count { it.isCompletedToday() },
                            todayTotal = habits.size,
                            weekPercent = weekCompletionPercent(habits)
                        )
                    }
                    item {
                        OverallConsistencyBar(habits = habits)
                    }
                    item { Spacer(Modifier.height(4.dp)) }
                    itemsIndexed(habits, key = { _, h -> h.id }) { index, habit ->
                        var visible by remember(habit.id) { mutableStateOf(false) }
                        LaunchedEffect(habit.id) {
                            delay(index * 60L)
                            visible = true
                        }
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                                expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                        ) {
                            HabitCard(
                                habit = habit,
                                habitsViewModel = viewModel,
                                onOpenEdit = {
                                    editingHabit = habit
                                    showEditSheet = true
                                },
                                onRequestDelete = { deleteTarget = habit },
                                onMaybeMilestone = { h, streak ->
                                    milestone = h to streak
                                }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }

            if (showAdd) {
                AddHabitSheet(
                    onDismiss = { showAdd = false },
                    onCreated = { habit ->
                        viewModel.save(habit)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.habits_snackbar_created)
                            )
                        }
                    }
                )
            }
        }
    }

    if (showEditSheet && editingHabit != null) {
        val h = editingHabit!!
        EditHabitSheet(
            habit = h,
            onDismiss = {
                showEditSheet = false
                editingHabit = null
            },
            onSave = { updated ->
                viewModel.update(updated)
                showEditSheet = false
                editingHabit = null
                scope.launch {
                    snackbarHostState.showSnackbar(habitUpdatedMsg)
                }
            }
        )
    }

    deleteTarget?.let { h ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = BgCard,
            title = { Text(stringResource(R.string.habits_delete_title), color = TextPrimary) },
            text = { Text(stringResource(R.string.habits_delete_message), color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(h.id)
                        deleteTarget = null
                    }
                ) {
                    Text(
                        stringResource(R.string.habits_delete_confirm),
                        color = Color(0xFFEF5350),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.habits_cancel), color = TextSecondary)
                }
            }
        )
    }

    LogoutConfirmationDialog(
        visible = showLogoutDialog,
        onDismiss = { showLogoutDialog = false },
        onConfirmLogout = onLogout
    )

    milestone?.let { (h, streak) ->
        MilestoneCelebrationOverlay(
            habitName = h.name,
            streak = streak,
            onDismiss = { milestone = null }
        )
    }
}

@Composable
private fun HabitsTopBar(onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.habits_screen_title),
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.habits_add_cd), tint = AccentCyan)
        }
    }
}

@Composable
private fun SummaryRow(bestStreak: Int, todayDone: Int, todayTotal: Int, weekPercent: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryChip(
            text = stringResource(R.string.habits_chip_best_streak, bestStreak),
            modifier = Modifier.weight(1f)
        )
        SummaryChip(
            text = stringResource(R.string.habits_chip_today, todayDone, todayTotal),
            modifier = Modifier.weight(1f)
        )
        SummaryChip(
            text = stringResource(R.string.habits_chip_week, weekPercent),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(BgCard)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        color = TextSecondary,
        fontSize = 11.sp,
        maxLines = 2,
        lineHeight = 13.sp
    )
}

@Composable
private fun OverallConsistencyBar(habits: List<Habit>) {
    val score = overallConsistencyPercent(habits)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(
            stringResource(R.string.habits_overall_consistency),
            color = TextSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = AccentCyan,
            trackColor = BgCard2,
        )
        Text(
            text = "$score%",
            modifier = Modifier.fillMaxWidth(),
            color = AccentCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun EmptyHabitsState(onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.AddTask,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = AccentCyan
        )
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.habits_no_habits), color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.habits_no_habits_sub),
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAdd,
            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = BgPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(stringResource(R.string.habits_add_first), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HabitCard(
    habit: Habit,
    habitsViewModel: HabitsViewModel,
    onOpenEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    onMaybeMilestone: (Habit, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val accent = parseHabitColor(habit.colorHex)
    var menuOpen by remember { mutableStateOf(false) }
    var swipeOffset by remember(habit.id) { mutableFloatStateOf(0f) }
    var rightAccum by remember(habit.id) { mutableFloatStateOf(0f) }
    val maxRevealPx = with(density) { 144.dp.toPx() }
    val streak = habit.currentStreak()
    val scalePress = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    fun applyToggleAndMilestone(wasDone: Boolean) {
        habitsViewModel.toggleToday(habit.id)
        val updated = habitsViewModel.habits.value.find { it.id == habit.id } ?: return
        if (!wasDone && updated.currentStreak() in milestoneDays) {
            onMaybeMilestone(updated, updated.currentStreak())
        }
    }

    val cardShape = RoundedCornerShape(20.dp)
    val editBlue = Color(0xFF1565C0)
    val deleteRed = Color(0xFFEF5350)

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
        ) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .fillMaxHeight()
                        .background(editBlue)
                        .clickable {
                            swipeOffset = 0f
                            onOpenEdit()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text(stringResource(R.string.habits_edit), color = Color.White, fontSize = 10.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .fillMaxHeight()
                        .background(deleteRed)
                        .clickable {
                            swipeOffset = 0f
                            onRequestDelete()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text(stringResource(R.string.habits_delete), color = Color.White, fontSize = 10.sp)
                    }
                }
            }

            var cardMod: Modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(swipeOffset.roundToInt(), 0) }
                .pointerInput(habit.id, habit.isCompletedToday()) {
                    detectHorizontalDragGestures(
                        onDragStart = { rightAccum = 0f },
                        onHorizontalDrag = { _, dx ->
                            if (kotlin.math.abs(swipeOffset) < 0.5f && dx > 0) {
                                rightAccum += dx
                            }
                            swipeOffset = (swipeOffset + dx).coerceIn(-maxRevealPx, 0f)
                        },
                        onDragEnd = {
                            if (kotlin.math.abs(swipeOffset) < 0.5f && rightAccum > 100f && !habit.isCompletedToday()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                applyToggleAndMilestone(false)
                            }
                            rightAccum = 0f
                            swipeOffset =
                                if (swipeOffset < -maxRevealPx * 0.5f) -maxRevealPx else 0f
                        },
                        onDragCancel = {
                            swipeOffset =
                                if (swipeOffset < -maxRevealPx * 0.5f) -maxRevealPx else 0f
                        }
                    )
                }
            if (streak > 7) {
                cardMod = cardMod.shadow(
                    elevation = 12.dp,
                    shape = cardShape,
                    spotColor = AccentCyan.copy(alpha = 0.4f),
                    ambientColor = AccentCyan.copy(alpha = 0.25f)
                )
            }
            Card(
                modifier = cardMod,
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = BgCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(habit.id) {
                                detectTapGestures(onLongPress = { menuOpen = true })
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(habit.emoji, fontSize = 20.sp)
                            }
                            Text(habit.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        val badgeBg = if (streak > 0) AccentCyan.copy(alpha = 0.15f) else BgCard2
                        val badgeBorder = if (streak > 0) AccentCyan else BorderColor
                        val badgeText = if (streak > 0) AccentCyan else TextSecondary
                        Text(
                            text = stringResource(R.string.habits_streak_badge, streak),
                            modifier = Modifier
                                .border(1.dp, badgeBorder, RoundedCornerShape(20.dp))
                                .background(badgeBg, RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            color = badgeText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    val done = habit.isCompletedToday()
                    val checkScale = scalePress.value
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .scale(checkScale)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (!done) {
                                    Modifier.drawBehind {
                                        val stroke = Stroke(
                                            width = 2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                        )
                                        drawRoundRect(
                                            color = AccentCyan,
                                            style = stroke,
                                            cornerRadius = CornerRadius(12.dp.toPx())
                                        )
                                    }
                                } else {
                                    Modifier.background(AccentCyan.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .border(1.dp, AccentCyan, RoundedCornerShape(12.dp))
                                }
                            )
                            .clickable {
                                val was = habit.isCompletedToday()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    scalePress.animateTo(0.95f, spring(stiffness = Spring.StiffnessMedium))
                                    scalePress.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
                                }
                                applyToggleAndMilestone(was)
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (done) {
                                Icon(Icons.Default.CheckCircle, null, tint = AccentCyan, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    stringResource(R.string.habits_completed_today),
                                    color = AccentCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            } else {
                                Icon(
                                    Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    stringResource(R.string.habits_mark_done),
                                    color = TextSecondary,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    WeekDotsRow(habit = habit, accent = accent)

                    Spacer(Modifier.height(16.dp))
                    StatsRow(habit = habit)
                }
            }
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            modifier = Modifier.align(Alignment.TopEnd),
            containerColor = BgCard2
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.habits_edit), color = TextPrimary) },
                onClick = {
                    menuOpen = false
                    onOpenEdit()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.habits_delete), color = Color(0xFFEF5350)) },
                onClick = {
                    menuOpen = false
                    onRequestDelete()
                }
            )
        }
    }
}

@Composable
private fun WeekDotsRow(habit: Habit, accent: Color) {
    val today = stripTime(System.currentTimeMillis())
    val fmt = remember { SimpleDateFormat("EEEEE", Locale("ru", "RU")) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (offset in 6 downTo 0) {
            val dayMillis = addCalendarDays(today, -offset)
            val label = fmt.format(Date(dayMillis))
            val inSet = habit.completedDates.map { stripTime(it) }.contains(dayMillis)
            val isToday = dayMillis == today
            val isFuture = dayMillis > today
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(label, color = TextSecondary, fontSize = 10.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                inSet -> accent
                                isFuture -> BgCard2.copy(alpha = 0.3f)
                                else -> BgCard2
                            }
                        )
                        .then(
                            if (isToday) Modifier.border(2.dp, AccentCyan, CircleShape)
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (inSet) {
                        Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsRow(habit: Habit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatCell(
            label = stringResource(R.string.habits_stat_current_streak),
            value = stringResource(R.string.habits_days_value, habit.currentStreak()),
            modifier = Modifier.weight(1f)
        )
        VerticalDivider(
            modifier = Modifier.height(36.dp),
            color = BorderColor
        )
        StatCell(
            label = stringResource(R.string.habits_stat_longest),
            value = stringResource(R.string.habits_days_value, habit.longestStreak()),
            modifier = Modifier.weight(1f)
        )
        VerticalDivider(
            modifier = Modifier.height(36.dp),
            color = BorderColor
        )
        StatCell(
            label = stringResource(R.string.habits_stat_month),
            value = "${habit.completionRate()}%",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MilestoneCelebrationOverlay(habitName: String, streak: Int, onDismiss: () -> Unit) {
    val rnd = remember { Random(System.currentTimeMillis()) }
    val particles = remember {
        List(48) {
            Triple(
                rnd.nextFloat(),
                rnd.nextFloat() * 360f,
                rnd.nextFloat() * 120f + 40f
            )
        }
    }
    val confettiColors = remember {
        listOf(AccentCyan, Color(0xFFFFD740), Color(0xFFFF4081))
    }
    val infinite = rememberInfiniteTransition(label = "confetti")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing)),
        label = "phase"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .clickable { onDismiss() }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                particles.forEachIndexed { index, (fx, angleDeg, speed) ->
                    val rad = angleDeg * kotlin.math.PI.toFloat() / 180f
                    val y = (phase * speed * 8f + fx * h) % (h + 80f) - 40f
                    val x = w * fx + cos(rad) * phase * 60f
                    drawCircle(
                        color = confettiColors[index % confettiColors.size],
                        radius = 4.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🔥", fontSize = 72.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.habits_milestone_title, streak),
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(habitName, color = AccentCyan, fontSize = 16.sp)
            }
        }
    }
    LaunchedEffect(Unit) {
        delay(2500)
        onDismiss()
    }
}
