package com.example.mindmuscle.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.annotation.StringRes
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.AccentGreen
import com.example.mindmuscle.ui.theme.BgCard2
import kotlinx.coroutines.delay

data class Insight(
    val icon: ImageVector,
    @StringRes val textRes: Int,
    val confidence: Int,
    val accentColor: Color
)

@Composable
fun AiInsightCard(isNewUser: Boolean = false) {
    val insights = listOf(
        Insight(
            Icons.Default.FitnessCenter,
            R.string.ai_insight_1,
            94,
            AccentCyan
        ),
        Insight(
            Icons.Default.Psychology,
            R.string.ai_insight_2,
            88,
            AccentGreen
        )
    )
    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentCyan)
                Text(
                    text = stringResource(R.string.ai_insight_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            if (isNewUser) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgCard2, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AccentCyan
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ai_insight_empty),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                TextButton(onClick = {}, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.ai_insight_get_started), color = AccentCyan)
                }
            } else {
                insights.forEachIndexed { index, insight ->
                    InsightItem(insight = insight, delayMs = index * 150L)
                }
                TextButton(onClick = {}, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.ai_ask_coach), color = AccentCyan)
                }
            }
        }
    }
}

@Composable
private fun InsightItem(insight: Insight, delayMs: Long) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMs)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgCard2, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .align(Alignment.CenterVertically)
                    .background(insight.accentColor)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(insight.icon, contentDescription = null, tint = insight.accentColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(insight.textRes), style = MaterialTheme.typography.bodySmall)
                    Surface(
                        color = AccentGreen.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.insight_confidence, insight.confidence),
                            color = AccentGreen,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
