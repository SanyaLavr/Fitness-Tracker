package com.example.mindmuscle.presentation.workout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

@Composable
fun RestTimerCard(
    visible: Boolean,
    remainingSeconds: Int,
    totalSeconds: Int,
    onMinus15: () -> Unit,
    onPlus15: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier
    ) {
        val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = AccentCyan, ambientColor = AccentCyan.copy(0.4f))
                .background(BgCard, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.workout_rest_title),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                Canvas(modifier = Modifier.size(120.dp)) {
                    val stroke = 6.dp.toPx()
                    val r = (size.minDimension - stroke) / 2
                    drawArc(
                        color = AccentCyan.copy(0.2f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset((size.width - 2 * r) / 2, (size.height - 2 * r) / 2),
                        size = Size(2 * r, 2 * r),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = AccentCyan,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset((size.width - 2 * r) / 2, (size.height - 2 * r) / 2),
                        size = Size(2 * r, 2 * r),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                val m = remainingSeconds / 60
                val s = remainingSeconds % 60
                Text(
                    text = "%02d:%02d".format(m, s),
                    color = AccentCyan,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onMinus15) {
                    Text(stringResource(R.string.workout_rest_minus), color = AccentCyan)
                }
                TextButton(onClick = onSkip) {
                    Text(stringResource(R.string.workout_rest_skip), color = TextPrimary)
                }
                TextButton(onClick = onPlus15) {
                    Text(stringResource(R.string.workout_rest_plus), color = AccentCyan)
                }
            }
        }
    }
}
