package com.example.mindmuscle.presentation.nutrition

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.AccentOrange
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

@Composable
fun MacroBreakdownCard(
    proteinCurrent: Float,
    proteinTarget: Int,
    carbsCurrent: Float,
    carbsTarget: Int,
    fatsCurrent: Float,
    fatsTarget: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.nutrition_breakdown_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        BreakdownBar(
            label = stringResource(R.string.macro_protein),
            current = proteinCurrent,
            target = proteinTarget,
            activeColor = AccentCyan
        )
        Spacer(Modifier.height(10.dp))
        BreakdownBar(
            label = stringResource(R.string.macro_carbs),
            current = carbsCurrent,
            target = carbsTarget,
            activeColor = AccentGreen
        )
        Spacer(Modifier.height(10.dp))
        BreakdownBar(
            label = stringResource(R.string.macro_fats),
            current = fatsCurrent,
            target = fatsTarget,
            activeColor = AccentOrange
        )
    }
}

@Composable
private fun BreakdownBar(
    label: String,
    current: Float,
    target: Int,
    activeColor: Color
) {
    val ratio = if (target > 0) (current / target.toFloat()).coerceIn(0f, 1.5f) else 0f
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val animated by animateFloatAsState(
        targetValue = if (started) ratio.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(600),
        label = "breakdown"
    )
    val over = target > 0 && current > target
    val barColor = if (over) AccentOrange else activeColor
    Column {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextSecondary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(
                "${current.toInt()}г / ${target}г",
                color = TextPrimary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = BgCard2
        )
    }
}
