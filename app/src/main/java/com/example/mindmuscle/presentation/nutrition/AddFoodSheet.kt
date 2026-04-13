@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.mindmuscle.presentation.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.MealType
import com.example.mindmuscle.domain.util.NutritionDateUtils
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import java.util.Calendar
import java.util.UUID
import kotlin.math.roundToInt

private data class FoodPreset(
    val labelRes: Int,
    val portionG: Int,
    val p: Float,
    val c: Float,
    val f: Float,
    val per100g: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodBottomSheet(
    visible: Boolean,
    dayStartMillis: Long,
    onDismiss: () -> Unit,
    onSaveEntry: (FoodEntry) -> Unit
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.9f).dp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BgCard,
        dragHandle = null
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(maxH)
        ) {
            AddFoodSheetContent(
                modifier = Modifier.fillMaxSize(),
                dayStartMillis = NutritionDateUtils.stripToDayStart(dayStartMillis),
                onClose = onDismiss,
                onSave = { entry ->
                    onSaveEntry(entry)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun AddFoodSheetContent(
    modifier: Modifier = Modifier,
    dayStartMillis: Long = NutritionDateUtils.todayStartMillis(),
    onClose: () -> Unit = {},
    onSave: (FoodEntry) -> Unit = {}
) {
    val hour = Calendar.getInstance()[Calendar.HOUR_OF_DAY]
    val defaultMeal = remember {
        when {
            hour < 10 -> MealType.BREAKFAST
            hour < 14 -> MealType.LUNCH
            hour < 18 -> MealType.SNACK
            else -> MealType.DINNER
        }
    }
    var mealType by remember { mutableStateOf(defaultMeal) }
    var name by remember { mutableStateOf("") }
    var portionText by remember { mutableStateOf("100") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatsText by remember { mutableStateOf("") }
    var per100g by remember { mutableStateOf(true) }

    val nameError = name.isBlank()
    val pVal = proteinText.replace(',', '.').toFloatOrNull()
    val cVal = carbsText.replace(',', '.').toFloatOrNull()
    val fVal = fatsText.replace(',', '.').toFloatOrNull()
    val portionG = portionText.toIntOrNull() ?: 0
    val macroError = pVal == null || cVal == null || fVal == null || pVal < 0 || cVal < 0 || fVal < 0
    val portionError = portionG <= 0
    val valid = !nameError && !macroError && !portionError

    val factor = if (per100g) portionG / 100f else 1f
    val previewP = (pVal ?: 0f) * factor
    val previewC = (cVal ?: 0f) * factor
    val previewF = (fVal ?: 0f) * factor
    val previewCal = (previewP * 4 + previewC * 4 + previewF * 9).roundToInt()

    val presets = listOf(
        FoodPreset(R.string.nutrition_preset_chicken, 100, 31f, 0f, 3.6f, true),
        FoodPreset(R.string.nutrition_preset_rice, 100, 2.7f, 28f, 0.3f, true),
        FoodPreset(R.string.nutrition_preset_egg, 50, 6f, 0.6f, 5f, false),
        FoodPreset(R.string.nutrition_preset_oats, 100, 13f, 68f, 7f, true),
        FoodPreset(R.string.nutrition_preset_tuna, 100, 30f, 0f, 1f, true),
        FoodPreset(R.string.nutrition_preset_banana, 120, 1.1f, 23f, 0.3f, false)
    )

    Column(modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.nutrition_add_food_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, stringResource(R.string.nutrition_cd_close), tint = TextSecondary)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MealTypeChip(mealType == MealType.BREAKFAST, R.string.nutrition_meal_breakfast) { mealType = MealType.BREAKFAST }
            MealTypeChip(mealType == MealType.LUNCH, R.string.nutrition_meal_lunch) { mealType = MealType.LUNCH }
            MealTypeChip(mealType == MealType.DINNER, R.string.nutrition_meal_dinner) { mealType = MealType.DINNER }
            MealTypeChip(mealType == MealType.SNACK, R.string.nutrition_meal_snack) { mealType = MealType.SNACK }
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.nutrition_quick_add), color = TextSecondary, fontSize = 12.sp)
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { pr ->
                Text(
                    stringResource(pr.labelRes),
                    color = AccentCyan,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .background(BgPrimary, RoundedCornerShape(16.dp))
                        .border(1.dp, AccentCyan, RoundedCornerShape(16.dp))
                        .clickable {
                            portionText = pr.portionG.toString()
                            proteinText = formatMacro(pr.p)
                            carbsText = formatMacro(pr.c)
                            fatsText = formatMacro(pr.f)
                            per100g = pr.per100g
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleChip(stringResource(R.string.nutrition_per_100g), per100g) { per100g = true }
            ToggleChip(stringResource(R.string.nutrition_per_portion), !per100g) { per100g = false }
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.nutrition_food_name)) },
                singleLine = true,
                isError = name.isNotEmpty() && nameError,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )
            if (name.isNotEmpty() && nameError) {
                Text(stringResource(R.string.nutrition_error_name), color = Color(0xFFEF5350), fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = portionText,
                onValueChange = { portionText = it.filter { ch -> ch.isDigit() } },
                label = { Text(stringResource(R.string.nutrition_portion_g)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = portionText.isNotEmpty() && portionError,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroField(R.string.nutrition_protein_g, proteinText, { proteinText = it }, Modifier.width(100.dp))
                MacroField(R.string.nutrition_carbs_g, carbsText, { carbsText = it }, Modifier.width(100.dp))
                MacroField(R.string.nutrition_fats_g, fatsText, { fatsText = it }, Modifier.width(100.dp))
            }
            if (proteinText.isNotEmpty() && macroError) {
                Text(stringResource(R.string.nutrition_error_macros), color = Color(0xFFEF5350), fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(BgCard2, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    stringResource(R.string.nutrition_calories_preview, previewCal),
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    stringResource(
                        R.string.nutrition_macro_row_float,
                        "%.1f".format(previewP),
                        "%.1f".format(previewC),
                        "%.1f".format(previewF)
                    ),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val entry = FoodEntry(
                        id = UUID.randomUUID().toString(),
                        name = name.trim(),
                        proteinG = previewP,
                        carbsG = previewC,
                        fatsG = previewF,
                        calories = previewCal,
                        weightG = portionG,
                        mealType = mealType,
                        date = dayStartMillis,
                        timeAdded = System.currentTimeMillis()
                    )
                    onSave(entry)
                },
                enabled = valid,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color.Black,
                    disabledContainerColor = AccentCyan.copy(alpha = 0.5f),
                    disabledContentColor = Color.Black.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.nutrition_add_to_diary))
            }
        }
    }
}

private fun formatMacro(v: Float): String =
    if (v % 1f == 0f) v.toInt().toString() else "%.1f".format(v)

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentCyan,
    unfocusedBorderColor = BorderColor,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = AccentCyan,
    focusedLabelColor = AccentCyan,
    unfocusedLabelColor = TextSecondary,
    focusedContainerColor = BgCard2,
    unfocusedContainerColor = BgCard2
)

@Composable
private fun MacroField(
    labelRes: Int,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.replace(',', '.')) },
        label = { Text(stringResource(labelRes), maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.heightIn(min = 56.dp),
        colors = fieldColors()
    )
}

@Composable
private fun MealTypeChip(
    selected: Boolean,
    labelRes: Int,
    onClick: () -> Unit
) {
    val borderC = if (selected) AccentCyan else BorderColor
    val bg = if (selected) AccentCyan.copy(0.15f) else BgPrimary
    Text(
        stringResource(labelRes),
        color = if (selected) AccentCyan else TextSecondary,
        fontSize = 12.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg, RoundedCornerShape(12.dp))
            .border(1.dp, borderC, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}

@Composable
private fun ToggleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (selected) AccentCyan else TextSecondary,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AccentCyan.copy(0.12f) else BgPrimary, RoundedCornerShape(10.dp))
            .border(1.dp, if (selected) AccentCyan else BorderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}
