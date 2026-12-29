package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RingActivity
import com.example.ui.theme.RingCalories
import com.example.ui.theme.RingProtein
import com.example.ui.theme.RingWorkout

/**
 * Four Apple Fitness-style concentric glowing progress rings:
 * Outer -> Workout %, 2nd -> Calorie Goal %, 3rd -> Protein Goal %, Inner -> Activity/Steps %
 */
@Composable
fun FourProgressRings(
    workoutFraction: Float,
    caloriesFraction: Float,
    proteinFraction: Float,
    activityFraction: Float,
    modifier: Modifier = Modifier,
    size: Dp = 176.dp,
    centerTitle: String = "",
    centerSubtitle: String = ""
) {
    val isDark = LocalLiquidGlass.current.isDark
    val springSpec = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)

    val wAnim by animateFloatAsState(workoutFraction.coerceIn(0f, 1f), springSpec, label = "ring_w")
    val cAnim by animateFloatAsState(caloriesFraction.coerceIn(0f, 1f), springSpec, label = "ring_c")
    val pAnim by animateFloatAsState(proteinFraction.coerceIn(0f, 1f), springSpec, label = "ring_p")
    val aAnim by animateFloatAsState(activityFraction.coerceIn(0f, 1f), springSpec, label = "ring_a")

    val rings = listOf(
        RingWorkout to wAnim,
        RingCalories to cAnim,
        RingProtein to pAnim,
        RingActivity to aAnim
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = size.toPx() * 0.068f
            val gapPx = size.toPx() * 0.022f
            val trackAlpha = if (isDark) 0.16f else 0.12f

            rings.forEachIndexed { idx, (color, progress) ->
                val inset = strokePx / 2f + idx * (strokePx + gapPx)
                val arcSize = Size(
                    width = (this.size.width - inset * 2f).coerceAtLeast(8f),
                    height = (this.size.height - inset * 2f).coerceAtLeast(8f)
                )
                val topLeft = Offset(inset, inset)

                // Background track
                drawArc(
                    color = color.copy(alpha = trackAlpha),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                if (progress > 0.005f) {
                    val sweep = (progress * 360f).coerceAtMost(360f)
                    // Soft glow halo
                    drawArc(
                        color = color.copy(alpha = if (isDark) 0.25f else 0.16f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx * 1.45f, cap = StrokeCap.Round)
                    )
                    // Crisp foreground arc
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
        }

        if (centerTitle.isNotEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (centerSubtitle.isNotEmpty()) {
                    Text(
                        text = centerSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SingleMiniRing(
    progress: Float,
    color: Color,
    size: Dp = 44.dp,
    strokeWidth: Dp = 5.dp,
    label: String = ""
) {
    val isDark = LocalLiquidGlass.current.isDark
    val anim by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "mini_ring"
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = color.copy(alpha = if (isDark) 0.18f else 0.14f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(strokePx, cap = StrokeCap.Round)
            )
            if (anim > 0.005f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = anim * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(strokePx, cap = StrokeCap.Round)
                )
            }
        }
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
