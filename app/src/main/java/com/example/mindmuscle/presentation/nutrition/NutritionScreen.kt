package com.example.mindmuscle.presentation.nutrition

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.components.LogoutConfirmationDialog
import com.example.mindmuscle.components.MainTabTopBar
import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.DailyNutrition
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.MealType
import com.example.mindmuscle.domain.model.ProfileGoals
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.util.NutritionDateUtils
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.AccentOrange
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

private val NutritionRuLocale: Locale = Locale("ru", "RU")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    onLogout: () -> Unit
) {
    val viewModel: NutritionViewModel = hiltViewModel()
    val authRepository = viewModel.authRepository
    val profile = authRepository.getProfile()
    val selectedDay by viewModel.selectedDay.collectAsState()
    val nutrition by viewModel.dailyNutrition.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        topBar = { MainTabTopBar(onLogoutClick = { showLogoutDialog = true }) }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BgPrimary)
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.screen_nutrition_section),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    stringResource(R.string.screen_nutrition_subtitle_new),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
            item {
                DateSelectorRow(
                    selectedDay = selectedDay,
                    onSelect = { viewModel.selectDay(it) }
                )
                NutritionDateSubtitle(selectedDayMillis = selectedDay)
            }
            item {
                CaloriesSummaryCard(nutrition = nutrition)
            }
            item {
                Button(
                    onClick = { showAdd = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.nutrition_add_food_button))
                }
            }
            val grouped = enumValues<MealType>().mapNotNull { type ->
                val list = nutrition.entries.filter { it.mealType == type }
                if (list.isEmpty()) null else type to list
            }
            if (nutrition.entries.isEmpty()) {
                item {
                    EmptyMealsState(onAdd = { showAdd = true })
                }
            } else {
                grouped.forEach { (type, entries) ->
                    item(key = type.name) {
                        MealTypeSection(
                            type = type,
                            entries = entries,
                            onDelete = { viewModel.deleteEntry(it) }
                        )
                    }
                }
            }
            item {
                MacroBreakdownCard(
                    proteinCurrent = nutrition.totalProtein,
                    proteinTarget = nutrition.target.proteinG,
                    carbsCurrent = nutrition.totalCarbs,
                    carbsTarget = nutrition.target.carbsG,
                    fatsCurrent = nutrition.totalFats,
                    fatsTarget = nutrition.target.fatsG
                )
            }
            item {
                DailyTargetCard(
                    target = nutrition.target,
                    profile = profile,
                    onRecalculate = { viewModel.recalculateMacroTargetsFromProfile() }
                )
            }
        }

        AddFoodBottomSheet(
            visible = showAdd,
            dayStartMillis = selectedDay,
            onDismiss = { showAdd = false },
            onSaveEntry = { entry -> viewModel.saveFood(entry) }
        )
        }
    }

    LogoutConfirmationDialog(
        visible = showLogoutDialog,
        onDismiss = { },
        onConfirmLogout = onLogout
    )
}

private fun buildNutritionWeekCalendars(): List<Calendar> {
    return (6 downTo 0).map { daysAgo ->
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -daysAgo)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}

private fun calendarIsToday(cal: Calendar): Boolean {
    val now = Calendar.getInstance()
    return now.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
}

private fun calendarIsYesterday(cal: Calendar): Boolean {
    val y = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }
    return y.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
        y.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
}

@Composable
private fun DateSelectorRow(selectedDay: Long, onSelect: (Long) -> Unit) {
    val dayKey = Calendar.getInstance().run { get(Calendar.YEAR) * 1000 + get(Calendar.DAY_OF_YEAR) }
    val calendars = remember(dayKey) { buildNutritionWeekCalendars() }
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) {
        listState.scrollToItem(6)
    }
    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(calendars.size) { index ->
            val cal = calendars[index]
            val dayStart = NutritionDateUtils.stripToDayStart(cal.timeInMillis)
            val isSelected = NutritionDateUtils.stripToDayStart(selectedDay) == dayStart
            val label = when {
                calendarIsToday(cal) -> stringResource(R.string.nutrition_date_chip_today)
                calendarIsYesterday(cal) -> stringResource(R.string.nutrition_date_chip_yesterday)
                else -> SimpleDateFormat("EEE", NutritionRuLocale).format(cal.time).take(3)
            }
            val num = cal.get(Calendar.DAY_OF_MONTH).toString()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .width(44.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) AccentCyan.copy(alpha = 0.2f) else BgCard2)
                    .border(1.dp, if (isSelected) AccentCyan else BorderColor, RoundedCornerShape(12.dp))
                    .clickable { onSelect(dayStart) }
            ) {
                Text(label, fontSize = 10.sp, color = TextSecondary, maxLines = 1)
                Text(num, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    }
}

@Composable
private fun NutritionDateSubtitle(selectedDayMillis: Long) {
    val zone = ZoneId.systemDefault()
    val dayStart = NutritionDateUtils.stripToDayStart(selectedDayMillis)
    val localDate = Instant.ofEpochMilli(dayStart).atZone(zone).toLocalDate()
    val todayStart = NutritionDateUtils.todayStartMillis()
    val todayDate = Instant.ofEpochMilli(todayStart).atZone(zone).toLocalDate()
    val monthDayFmt = DateTimeFormatter.ofPattern("d MMMM", NutritionRuLocale)
    val fullFmt = DateTimeFormatter.ofPattern("EEEE, d MMMM", NutritionRuLocale)
    val subtitle = if (localDate == todayDate) {
        "${stringResource(R.string.nutrition_date_chip_today)}, ${monthDayFmt.format(localDate)}"
    } else {
        fullFmt.format(localDate)
    }
    Text(
        subtitle,
        color = TextSecondary,
        fontSize = 13.sp,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp)
    )
}

@Composable
private fun CaloriesSummaryCard(nutrition: DailyNutrition) {
    val target = nutrition.target.calories
    val consumed = nutrition.totalCalories
    val ratio = if (target > 0) (consumed.toFloat() / target.toFloat()).coerceIn(0f, 1.5f) else 0f
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val sweep by animateFloatAsState(
        targetValue = if (started) (ratio.coerceIn(0f, 1f)) else 0f,
        animationSpec = tween(600),
        label = "calRing"
    )
    val ringColor = if (consumed <= target) AccentCyan else AccentOrange
    val nf = remember { NumberFormat.getNumberInstance(NutritionRuLocale) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
            Canvas(modifier = Modifier.size(160.dp)) {
                val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = BgCard2,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke,
                    size = Size(size.width, size.height)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * sweep,
                    useCenter = false,
                    style = stroke,
                    size = Size(size.width, size.height)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    nf.format(consumed.toLong()),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    "/ ${nf.format(target.toLong())} ${stringResource(R.string.nutrition_kcal_suffix)}",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            MacroColumn(
                label = stringResource(R.string.macro_protein),
                current = nutrition.totalProtein,
                target = nutrition.target.proteinG,
                color = AccentCyan,
                modifier = Modifier.weight(1f)
            )
            MacroColumn(
                label = stringResource(R.string.macro_carbs),
                current = nutrition.totalCarbs,
                target = nutrition.target.carbsG,
                color = AccentGreen,
                modifier = Modifier.weight(1f)
            )
            MacroColumn(
                label = stringResource(R.string.macro_fats),
                current = nutrition.totalFats,
                target = nutrition.target.fatsG,
                color = AccentOrange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MacroColumn(
    label: String,
    current: Float,
    target: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (target > 0) (current / target.toFloat()).coerceIn(0f, 1.5f) else 0f
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val animated by animateFloatAsState(
        targetValue = if (started) progress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(600),
        label = "macroCol"
    )
    val over = target > 0 && current > target
    val barColor = if (over) AccentOrange else color
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center)
        Text("${current.toInt()}г", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text("/ ${target}г", fontSize = 11.sp, color = TextSecondary)
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 4.dp, end = 4.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = barColor,
            trackColor = BgCard2
        )
    }
}

@Composable
private fun MealTypeSection(
    type: MealType,
    entries: List<FoodEntry>,
    onDelete: (String) -> Unit
) {
    val title = when (type) {
        MealType.BREAKFAST -> stringResource(R.string.nutrition_section_breakfast)
        MealType.LUNCH -> stringResource(R.string.nutrition_section_lunch)
        MealType.DINNER -> stringResource(R.string.nutrition_section_dinner)
        MealType.SNACK -> stringResource(R.string.nutrition_section_snack)
    }
    val mealKcal = entries.sumOf { it.calories }
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Text("$mealKcal ${stringResource(R.string.nutrition_kcal_short)}", fontSize = 12.sp, color = TextSecondary)
        }
        Spacer(Modifier.height(8.dp))
        entries.forEach { entry ->
            SwipeFoodRow(entry = entry, onDelete = { onDelete(entry.id) })
            Spacer(Modifier.height(4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeFoodRow(entry: FoodEntry, onDelete: () -> Unit) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onDelete()
                true
            } else false
        }
    )
    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFFEF5350), RoundedCornerShape(12.dp))
                    .padding(end = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, null, tint = Color.White)
            }
        },
        content = {
            Box(Modifier.fillMaxWidth()) {
                FoodEntryRowContent(entry)
            }
        }
    )
}

@Composable
private fun FoodEntryRowContent(entry: FoodEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(entry.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                stringResource(
                    R.string.nutrition_macro_row,
                    entry.proteinG.toInt(),
                    entry.carbsG.toInt(),
                    entry.fatsG.toInt()
                ),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Text("${entry.weightG} г", color = TextSecondary, fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${entry.calories} ${stringResource(R.string.nutrition_kcal_short)}", color = AccentCyan, fontSize = 13.sp)
        }
    }
}

@Composable
private fun EmptyMealsState(onAdd: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Restaurant, null, tint = AccentCyan, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.nutrition_empty_meals), color = TextSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onAdd) {
            Text(stringResource(R.string.nutrition_add_food_button), color = AccentCyan)
        }
    }
}

@Composable
private fun DailyTargetCard(
    target: DailyMacroTarget,
    profile: UserProfile?,
    onRecalculate: () -> Unit
) {
    val info = buildTargetInfo(profile)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.nutrition_daily_targets_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(info, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            TargetCell(nfVal(target.calories), stringResource(R.string.nutrition_target_calories), Modifier.weight(1f))
            TargetCell("${target.proteinG}г", stringResource(R.string.macro_protein), Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth()) {
            TargetCell("${target.carbsG}г", stringResource(R.string.macro_carbs), Modifier.weight(1f))
            TargetCell("${target.fatsG}г", stringResource(R.string.macro_fats), Modifier.weight(1f))
        }
        TextButton(onClick = onRecalculate, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.nutrition_recalculate), color = AccentCyan)
        }
    }
}

@Composable
private fun TargetCell(value: String, label: String, modifier: Modifier) {
    Column(modifier.padding(8.dp)) {
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(label, color = TextSecondary, fontSize = 12.sp)
    }
}

private fun nfVal(cals: Int): String = NumberFormat.getNumberInstance(NutritionRuLocale).format(cals.toLong())

@Composable
private fun buildTargetInfo(profile: UserProfile?): String {
    val w = profile?.weightKg?.let { "${it.toInt()}кг" } ?: "—"
    val h = profile?.heightCm?.let { "${it.toInt()}см" } ?: "—"
    val g = when (profile?.goal) {
        ProfileGoals.LOSE -> stringResource(R.string.survey_goal_lose)
        ProfileGoals.BUILD -> stringResource(R.string.survey_goal_build)
        ProfileGoals.STAY -> stringResource(R.string.survey_goal_stay)
        else -> profile?.goal ?: "—"
    }
    return stringResource(R.string.nutrition_target_info_format, w, h, g)
}
