package com.example.mindmuscle.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.annotation.StringRes
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.DailyNutrition
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.AccentOrange
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.TextSecondary

private data class Macro(
    @StringRes val nameRes: Int,
    val current: Float,
    val target: Int,
    val color: Color
)

@Composable
fun MacroCard(
    daily: DailyNutrition,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val macros = listOf(
        Macro(R.string.macro_protein, daily.totalProtein, daily.target.proteinG, AccentCyan),
        Macro(R.string.macro_carbs, daily.totalCarbs, daily.target.carbsG, AccentGreen),
        Macro(R.string.macro_fats, daily.totalFats, daily.target.fatsG, AccentOrange)
    )

    val cardModifier = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    NeonCard(modifier = cardModifier) {
        Column {
            Text(
                stringResource(R.string.macros_today_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            macros.forEach { macro ->
                MacroRow(macro)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MacroRow(macro: Macro) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val targetProgress = if (macro.target > 0) macro.current / macro.target.toFloat() else 0f
    val progress by animateFloatAsState(
        targetValue = if (started) targetProgress else 0f,
        animationSpec = tween(600),
        label = "macroProgress"
    )
    val over = macro.target > 0 && macro.current > macro.target
    val barColor = if (over) AccentOrange else macro.color
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(macro.nameRes),
                modifier = Modifier.weight(1f),
                color = TextSecondary
            )
            Text(stringResource(R.string.macro_grams_format, macro.current.toInt(), macro.target))
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(top = 5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = BgCard2
        )
    }
}
