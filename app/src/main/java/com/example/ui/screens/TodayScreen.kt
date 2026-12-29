package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.DateUtils
import com.example.data.local.SeedData
import com.example.ui.components.FourProgressRings
import com.example.ui.theme.GlassAccentButton
import com.example.ui.theme.GlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RingActivity
import com.example.ui.theme.RingCalories
import com.example.ui.theme.RingProtein
import com.example.ui.theme.RingWorkout
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@Composable
fun TodayScreen(
    state: MainUiState,
    onStartWorkout: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onAddWater: (Int) -> Unit,
    onUpdateSteps: (Int) -> Unit,
    onUpdateSleep: (Double) -> Unit
) {
    val cfg = LocalLiquidGlass.current
    val session = state.todaySession
    val weekday = DateUtils.formatWeekday(state.todayIso)
    val displayDate = DateUtils.formatDisplayDate(state.todayIso)
    val dayIndex = (DateUtils.dayOfWeekIndex1To7(state.todayIso) - 1).coerceIn(0, SeedData.dailyMotivations.lastIndex)
    val motivation = SeedData.dailyMotivations[dayIndex]

    var showStepsDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = weekday.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = cfg.accentPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        GlassBadge(tint = StatusGreen) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = StatusGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${state.weeklyStreak}d streak",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StatusGreen
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Better Everyday",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = displayDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Settings / Theme Customizer avatar button (48dp touch target)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    cfg.accentPrimary.copy(alpha = 0.25f),
                                    cfg.accentSecondary.copy(alpha = 0.25f)
                                )
                            )
                        )
                        .border(0.9.dp, cfg.accentPrimary.copy(alpha = 0.5f), CircleShape)
                        .testTag("settings_avatar_button")
                        .clickable { onOpenSettings() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "Theme & Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Motivational prompt pill
        item {
            LiquidGlassCard(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(cfg.accentPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = cfg.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (session != null) "DAY ${session.dayNumber} • ${session.titleSnapshot.uppercase()}" else "OFFLINE READY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = cfg.accentPrimary
                        )
                        Text(
                            text = motivation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Four Apple Fitness-style Progress Rings card
        item {
            LiquidGlassCard(
                cornerRadius = 28.dp,
                opacityBoost = 0.04f,
                contentPadding = PaddingValues(18.dp)
            ) {
                val avgPct = (
                    (state.workoutCompletionFraction.coerceAtMost(1f) +
                        state.calorieGoalFraction.coerceAtMost(1f) +
                        state.proteinGoalFraction.coerceAtMost(1f) +
                        state.activityGoalFraction.coerceAtMost(1f)) / 4f * 100f
                    ).roundToInt()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FourProgressRings(
                        workoutFraction = state.workoutCompletionFraction,
                        caloriesFraction = state.calorieGoalFraction,
                        proteinFraction = state.proteinGoalFraction,
                        activityFraction = state.activityGoalFraction,
                        size = 152.dp,
                        centerTitle = "$avgPct%",
                        centerSubtitle = "Daily Rings"
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RingLegendRow(
                            label = "Workout",
                            value = "${(state.workoutCompletionFraction * 100).roundToInt()}%",
                            color = RingWorkout
                        )
                        RingLegendRow(
                            label = "Calories",
                            value = "${state.totalCaloriesConsumed.roundToInt()} / ${state.settings.calorieGoal}",
                            color = RingCalories
                        )
                        RingLegendRow(
                            label = "Protein",
                            value = "${state.totalProteinG.roundToInt()} / ${state.settings.proteinGoalG}g",
                            color = RingProtein
                        )
                        RingLegendRow(
                            label = "Steps",
                            value = "${state.totalSteps} / ${state.settings.stepsGoal}",
                            color = RingActivity
                        )
                    }
                }
            }
        }

        // Today's Workout Launchpad Card
        item {
            val isRest = session?.isRestDay == true
            LiquidGlassCard(
                cornerRadius = 26.dp,
                opacityBoost = 0.06f,
                tintColor = if (isRest) StatusBlue else cfg.accentPrimary,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRest) "REST & RECOVERY" else "TODAY'S WORKOUT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isRest) StatusBlue else cfg.accentPrimary
                            )
                            Text(
                                text = session?.titleSnapshot ?: "Loading Split...",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = session?.muscleGroupSnapshot ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background((if (isRest) StatusBlue else cfg.accentPrimary).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isRest) Icons.Filled.Bedtime else Icons.Filled.FitnessCenter,
                                contentDescription = null,
                                tint = if (isRest) StatusBlue else cfg.accentPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    if (!isRest) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniStatTile(
                                label = "Exercises",
                                value = "${state.exercisesCompletedCount}/${state.todayExercises.size}",
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatTile(
                                label = "Sets",
                                value = "${session?.completedSets ?: 0}/${session?.totalSets ?: 0}",
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatTile(
                                label = "Volume",
                                value = "${(session?.totalVolumeKg ?: 0.0).roundToInt()} kg",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    GlassAccentButton(
                        onClick = onStartWorkout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_workout_button")
                    ) {
                        Icon(
                            if (isRest) Icons.Filled.Bedtime else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                isRest -> "OPEN RECOVERY LOG"
                                (session?.completedSets ?: 0) > 0 -> "RESUME WORKOUT"
                                else -> "START WORKOUT"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Calories & Macros Summary Glass Card
        item {
            LiquidGlassCard(
                cornerRadius = 24.dp,
                onClick = { onSelectTab(AppTab.NUTRITION) },
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Energy & Macros",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.remainingCalories} kcal left",
                            style = MaterialTheme.typography.labelLarge,
                            color = cfg.accentPrimary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile("Consumed", "${state.totalCaloriesConsumed.roundToInt()} kcal", Modifier.weight(1f))
                        MiniStatTile("Est. Burn", "${state.totalEstimatedBurnKcal} kcal", Modifier.weight(1f))
                        MiniStatTile("Active", "${state.todayMetrics.activeMinutes + (session?.durationMinutes ?: 0)}m", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    MacroProgressBar("Protein", state.totalProteinG, state.settings.proteinGoalG.toDouble(), RingProtein)
                    Spacer(Modifier.height(8.dp))
                    MacroProgressBar("Carbs", state.totalCarbsG, state.settings.carbsGoalG.toDouble(), RingActivity)
                    Spacer(Modifier.height(8.dp))
                    MacroProgressBar("Fat", state.totalFatG, state.settings.fatGoalG.toDouble(), RingCalories)
                }
            }
        }

        // Quick Summary Grid: Water, Steps, Sleep
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Water quick tile
                LiquidGlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, null, tint = StatusBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Water", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${state.todayMetrics.waterMl} ml",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Goal ${state.settings.waterGoalMl} ml",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onAddWater(250) },
                                modifier = Modifier.testTag("quick_add_water_250")
                            ) {
                                Icon(Icons.Filled.Add, "Add 250ml water", tint = StatusBlue)
                            }
                            Text(
                                text = "+250ml",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusBlue
                            )
                        }
                    }
                }

                // Steps & Sleep column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickMetricTile(
                        icon = Icons.AutoMirrored.Filled.DirectionsRun,
                        tint = RingActivity,
                        label = "Steps",
                        value = "${state.totalSteps}",
                        subtitle = if (state.hasStepSensor) "Sensor + Manual" else "Tap to log",
                        onClick = { showStepsDialog = true }
                    )
                    QuickMetricTile(
                        icon = Icons.Filled.Bedtime,
                        tint = cfg.accentSecondary,
                        label = "Sleep",
                        value = if (state.todayMetrics.sleepHours > 0) "${state.todayMetrics.sleepHours}h" else "-- h",
                        subtitle = "Tap to log",
                        onClick = { showSleepDialog = true }
                    )
                }
            }
        }
    }

    if (showStepsDialog) {
        NumberInputDialog(
            title = "Log Daily Steps",
            label = "Manual steps count",
            initialValue = state.todayMetrics.steps.toString(),
            onDismiss = { showStepsDialog = false },
            onConfirm = { v ->
                v.toIntOrNull()?.let { onUpdateSteps(it.coerceAtLeast(0)) }
                showStepsDialog = false
            }
        )
    }

    if (showSleepDialog) {
        NumberInputDialog(
            title = "Log Sleep Duration",
            label = "Hours slept (e.g. 7.5)",
            initialValue = if (state.todayMetrics.sleepHours > 0) state.todayMetrics.sleepHours.toString() else "7.5",
            onDismiss = { showSleepDialog = false },
            onConfirm = { v ->
                v.toDoubleOrNull()?.let { onUpdateSleep(it.coerceIn(0.0, 24.0)) }
                showSleepDialog = false
            }
        )
    }
}

@Composable
private fun RingLegendRow(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiniStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun MacroProgressBar(label: String, valueG: Double, targetG: Double, color: Color) {
    val frac = if (targetG <= 0) 0f else (valueG / targetG).toFloat().coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "${valueG.roundToInt()}g / ${targetG.roundToInt()}g",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
                .background(color.copy(alpha = 0.16f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
private fun QuickMetricTile(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = tint)
            }
        }
    }
}

@Composable
fun NumberInputDialog(
    title: String,
    label: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
