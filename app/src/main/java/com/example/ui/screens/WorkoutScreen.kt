package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyMetricsEntity
import com.example.data.local.SplitExerciseEntity
import com.example.data.local.WorkoutExerciseLogEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.ui.theme.GlassAccentButton
import com.example.ui.theme.GlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RingProtein
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.ui.viewmodel.ExerciseWithSets
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    state: MainUiState,
    onSwitchDay: (Int) -> Unit,
    onUpdateSet: (WorkoutSetLogEntity, Double?, Int?, Boolean?) -> Unit,
    onAddSet: (WorkoutExerciseLogEntity) -> Unit,
    onRemoveSet: (WorkoutSetLogEntity) -> Unit,
    onAddExerciseToday: (String, String, String, Int) -> Unit,
    onRemoveExerciseToday: (WorkoutExerciseLogEntity) -> Unit,
    onUpdateNotes: (Long, String) -> Unit,
    onCopyPrevious: () -> Unit,
    onFinishWorkout: () -> Unit,
    onStartRestTimer: (Int) -> Unit,
    onUpdateRecovery: ((DailyMetricsEntity) -> DailyMetricsEntity) -> Unit,
    onAddSplitExercise: (Int, String, String, Int, String) -> Unit,
    onDeleteSplitExercise: (SplitExerciseEntity) -> Unit,
    onUpdateSplitSets: (SplitExerciseEntity, Int) -> Unit
) {
    val cfg = LocalLiquidGlass.current
    val session = state.todaySession

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showSplitEditorSheet by remember { mutableStateOf(false) }
    var notesTarget by remember { mutableStateOf<WorkoutExerciseLogEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + quick controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (session != null) "DAY ${session.dayNumber}" else "WORKOUT",
                        style = MaterialTheme.typography.labelMedium,
                        color = cfg.accentPrimary
                    )
                    Text(
                        text = session?.titleSnapshot ?: "Workout Logger",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { onStartRestTimer(state.settings.defaultRestSeconds) },
                    modifier = Modifier.testTag("open_rest_timer_button")
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = "Open Rest Timer", tint = cfg.accentPrimary)
                }
                IconButton(
                    onClick = { showSplitEditorSheet = true },
                    modifier = Modifier.testTag("edit_split_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit Split Template", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Day 1..7 Split Switcher Pill Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.splitDays.forEach { day ->
                    val active = session?.dayNumber == day.dayNumber
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (active) cfg.accentPrimary.copy(alpha = 0.24f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            )
                            .border(
                                width = 0.85.dp,
                                color = if (active) cfg.accentPrimary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSwitchDay(day.dayNumber) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (day.isRestDay) "D7 Rest" else "D${day.dayNumber} ${day.title.split(" ").first()}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) cfg.accentPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Summary + Copy Prev + Add Exercise actions
        if (session?.isRestDay == true) {
            item {
                RestRecoveryDashboard(
                    state = state,
                    onUpdateRecovery = onUpdateRecovery
                )
            }
        } else {
            item {
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatTile("Done", "${session?.completedSets ?: 0}/${session?.totalSets ?: 0}", Modifier.weight(1f))
                            MiniStatTile("Volume", "${(session?.totalVolumeKg ?: 0.0).roundToInt()} kg", Modifier.weight(1f))
                            MiniStatTile("Est. Burn", "${session?.estimatedCaloriesBurned ?: 0} kcal", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCopyPrevious,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_previous_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy Prev", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showAddExerciseDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("add_exercise_today_button")
                            ) {
                                Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Exercise", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Exercise Cards with individual Set Logging
            items(state.todayExercises, key = { it.exercise.id }) { item ->
                ExerciseLoggerCard(
                    item = item,
                    onUpdateSet = onUpdateSet,
                    onAddSet = { onAddSet(item.exercise) },
                    onRemoveSet = onRemoveSet,
                    onEditNotes = { notesTarget = item.exercise },
                    onRemoveExercise = { onRemoveExerciseToday(item.exercise) }
                )
            }

            // Complete Workout Button
            item {
                GlassAccentButton(
                    onClick = onFinishWorkout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("finish_workout_button")
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "FINISH & SAVE WORKOUT",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }

    if (showAddExerciseDialog) {
        AddExerciseDialog(
            title = "Add Exercise to Today",
            onDismiss = { showAddExerciseDialog = false },
            onAdd = { name, muscle, equip, sets ->
                onAddExerciseToday(name, muscle, equip, sets)
                showAddExerciseDialog = false
            }
        )
    }

    notesTarget?.let { target ->
        var noteText by remember(target.id) { mutableStateOf(target.notes) }
        AlertDialog(
            onDismissRequest = { notesTarget = null },
            title = { Text("${target.exerciseName} Notes") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Cue, tempo, machine pin...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateNotes(target.id, noteText)
                    notesTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { notesTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (showSplitEditorSheet) {
        SplitTemplateEditorSheet(
            state = state,
            onDismiss = { showSplitEditorSheet = false },
            onAddSplitExercise = onAddSplitExercise,
            onDeleteSplitExercise = onDeleteSplitExercise,
            onUpdateSplitSets = onUpdateSplitSets
        )
    }
}

@Composable
private fun ExerciseLoggerCard(
    item: ExerciseWithSets,
    onUpdateSet: (WorkoutSetLogEntity, Double?, Int?, Boolean?) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (WorkoutSetLogEntity) -> Unit,
    onEditNotes: () -> Unit,
    onRemoveExercise: () -> Unit
) {
    val cfg = LocalLiquidGlass.current
    var expanded by remember(item.exercise.id) { mutableStateOf(true) }

    LiquidGlassCard(
        cornerRadius = 22.dp,
        tintColor = if (item.isAllDone) RingProtein else null,
        opacityBoost = if (item.isAllDone) 0.05f else 0f,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.exercise.exerciseName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.isAllDone) {
                            Spacer(Modifier.width(6.dp))
                            GlassBadge(tint = StatusGreen) {
                                Text("Done", style = MaterialTheme.typography.labelSmall, color = StatusGreen)
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${item.completedSetsCount}/${item.totalSetsCount} sets",
                            style = MaterialTheme.typography.labelSmall,
                            color = cfg.accentPrimary
                        )
                        Text(
                            text = item.exercise.equipmentType.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onEditNotes) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Exercise notes",
                        tint = if (item.exercise.notes.isNotBlank()) cfg.accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Toggle exercise",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.exercise.notes.isNotBlank()) {
                Text(
                    text = "Note: ${item.exercise.notes}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cfg.accentPrimary.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    // Column headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(34.dp))
                        Text("PREV", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.1f))
                        Text("KG", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(66.dp), textAlign = TextAlign.Center)
                        Text("REPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(60.dp), textAlign = TextAlign.Center)
                        Text("DONE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(48.dp), textAlign = TextAlign.Center)
                    }

                    item.sets.forEach { set ->
                        SetRowItem(
                            set = set,
                            onUpdate = onUpdateSet,
                            onRemove = { onRemoveSet(set) }
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onAddSet,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Set")
                        }
                        IconButton(onClick = onRemoveExercise) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Remove exercise",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetRowItem(
    set: WorkoutSetLogEntity,
    onUpdate: (WorkoutSetLogEntity, Double?, Int?, Boolean?) -> Unit,
    onRemove: () -> Unit
) {
    val cfg = LocalLiquidGlass.current
    var weightText by remember(set.id, set.weightKg) {
        mutableStateOf(if (set.weightKg == 0.0) "" else formatCleanNumber(set.weightKg))
    }
    var repsText by remember(set.id, set.reps) {
        mutableStateOf(if (set.reps == 0) "" else set.reps.toString())
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (set.isCompleted) RingProtein.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.width(34.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${set.setNumber}",
                style = MaterialTheme.typography.labelLarge,
                color = if (set.isCompleted) RingProtein else MaterialTheme.colorScheme.onSurface
            )
            if (set.isPr) {
                Icon(
                    Icons.Filled.EmojiEvents,
                    contentDescription = "Personal Record",
                    tint = StatusYellow,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Text(
            text = if (set.prevWeightKg != null && set.prevReps != null) {
                "${formatCleanNumber(set.prevWeightKg)}×${set.prevReps}"
            } else "—",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.1f),
            maxLines = 1
        )

        CompactNumberField(
            value = weightText,
            placeholder = "0",
            isDecimal = true,
            modifier = Modifier
                .width(62.dp)
                .padding(horizontal = 2.dp),
            onValueChange = { raw ->
                weightText = raw
                val parsed = raw.toDoubleOrNull()
                if (parsed != null) onUpdate(set, parsed, null, null)
            }
        )

        CompactNumberField(
            value = repsText,
            placeholder = "0",
            isDecimal = false,
            modifier = Modifier
                .width(56.dp)
                .padding(horizontal = 2.dp),
            onValueChange = { raw ->
                repsText = raw
                val parsed = raw.toIntOrNull()
                if (parsed != null) onUpdate(set, null, parsed, null)
            }
        )

        // Check button (full 48dp touch target)
        IconButton(
            onClick = {
                val w = weightText.toDoubleOrNull() ?: set.weightKg
                val r = repsText.toIntOrNull() ?: set.reps
                onUpdate(set, w, r, !set.isCompleted)
            },
            modifier = Modifier.testTag("set_check_${set.exerciseLogId}_${set.setNumber}")
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (set.isCompleted) RingProtein
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (set.isCompleted) RingProtein else cfg.accentPrimary.copy(alpha = 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = if (set.isCompleted) "Set completed" else "Mark set complete",
                    tint = if (set.isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactNumberField(
    value: String,
    placeholder: String,
    isDecimal: Boolean,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    val textColor = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.labelLarge.copy(
                color = textColor,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            cursorBrush = SolidColor(LocalLiquidGlass.current.accentPrimary),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
private fun RestRecoveryDashboard(
    state: MainUiState,
    onUpdateRecovery: ((DailyMetricsEntity) -> DailyMetricsEntity) -> Unit
) {
    val m = state.todayMetrics
    val completedSessions = state.allSessions.count { it.status == "COMPLETED" || it.status == "PARTIAL" }
    val weeklyVol = state.allSessions.take(7).sumOf { it.totalVolumeKg }.roundToInt()

    LiquidGlassCard(
        cornerRadius = 26.dp,
        tintColor = StatusBlue,
        opacityBoost = 0.06f,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Bedtime, null, tint = StatusBlue, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Recovery Dashboard", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text("Rebuild stronger today", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStatTile("Sleep", if (m.sleepHours > 0) "${m.sleepHours}h" else "--", Modifier.weight(1f))
                MiniStatTile("Sessions", "$completedSessions", Modifier.weight(1f))
                MiniStatTile("7d Vol", "$weeklyVol kg", Modifier.weight(1f))
            }

            // Sleep slider
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Sleep Duration", style = MaterialTheme.typography.labelLarge)
                    Text("${String.format("%.1f", m.sleepHours)} hrs", color = StatusBlue, style = MaterialTheme.typography.labelLarge)
                }
                Slider(
                    value = m.sleepHours.toFloat().coerceIn(0f, 12f),
                    onValueChange = { v -> onUpdateRecovery { it.copy(sleepHours = ((v * 2).roundToInt() / 2.0)) } },
                    valueRange = 0f..12f
                )
            }

            // Fatigue slider
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Fatigue Level", style = MaterialTheme.typography.labelLarge)
                    Text("${m.fatigueScore} / 5", color = StatusYellow, style = MaterialTheme.typography.labelLarge)
                }
                Slider(
                    value = m.fatigueScore.toFloat().coerceIn(1f, 5f),
                    onValueChange = { v -> onUpdateRecovery { it.copy(fatigueScore = v.roundToInt()) } },
                    valueRange = 1f..5f,
                    steps = 3
                )
            }

            // Soreness slider
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Muscle Soreness", style = MaterialTheme.typography.labelLarge)
                    Text("${m.sorenessScore} / 5", color = StatusRed, style = MaterialTheme.typography.labelLarge)
                }
                Slider(
                    value = m.sorenessScore.toFloat().coerceIn(1f, 5f),
                    onValueChange = { v -> onUpdateRecovery { it.copy(sorenessScore = v.roundToInt()) } },
                    valueRange = 1f..5f,
                    steps = 3
                )
            }

            // Optional Resting HR & HRV
            var hrText by remember(m.restingHr) { mutableStateOf(if (m.restingHr > 0) m.restingHr.toString() else "") }
            var hrvText by remember(m.hrvMs) { mutableStateOf(if (m.hrvMs > 0) m.hrvMs.toString() else "") }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hrText,
                    onValueChange = {
                        hrText = it
                        it.toIntOrNull()?.let { v -> onUpdateRecovery { cur -> cur.copy(restingHr = v) } }
                    },
                    label = { Text("Resting HR") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = hrvText,
                    onValueChange = {
                        hrvText = it
                        it.toIntOrNull()?.let { v -> onUpdateRecovery { cur -> cur.copy(hrvMs = v) } }
                    },
                    label = { Text("HRV (ms)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseDialog(
    title: String,
    onDismiss: () -> Unit,
    onAdd: (name: String, muscle: String, equip: String, sets: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("Chest") }
    var setsText by remember { mutableStateOf("3") }
    var equip by remember { mutableStateOf("WEIGHTED") }
    var equipExpanded by remember { mutableStateOf(false) }
    val equipOptions = listOf("WEIGHTED", "BODYWEIGHT", "ASSISTED", "UNILATERAL")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = muscle,
                    onValueChange = { muscle = it },
                    label = { Text("Muscle group") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it },
                    label = { Text("Target sets") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = equipExpanded,
                    onExpandedChange = { equipExpanded = it }
                ) {
                    OutlinedTextField(
                        value = equip,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = equipExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = equipExpanded,
                        onDismissRequest = { equipExpanded = false }
                    ) {
                        equipOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    equip = opt
                                    equipExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(name, muscle, equip, setsText.toIntOrNull() ?: 3) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SplitTemplateEditorSheet(
    state: MainUiState,
    onDismiss: () -> Unit,
    onAddSplitExercise: (Int, String, String, Int, String) -> Unit,
    onDeleteSplitExercise: (SplitExerciseEntity) -> Unit,
    onUpdateSplitSets: (SplitExerciseEntity, Int) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf((state.todaySession?.dayNumber ?: 1).coerceIn(1, 6)) }
    var showAdd by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("Edit Future Split Template", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Changes apply to future workouts and never overwrite past calendar history.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.splitDays.filter { !it.isRestDay }.forEach { d ->
                    val active = selectedDay == d.dayNumber
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (active) LocalLiquidGlass.current.accentPrimary.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            )
                            .clickable { selectedDay = d.dayNumber }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Day ${d.dayNumber}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            val list = state.splitExercisesByDay[selectedDay] ?: emptyList()
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id }) { ex ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.name, style = MaterialTheme.typography.titleMedium)
                            Text("${ex.defaultSets} sets • ${ex.equipmentType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onUpdateSplitSets(ex, (ex.defaultSets - 1).coerceAtLeast(1)) }) {
                            Text("−", style = MaterialTheme.typography.titleLarge)
                        }
                        IconButton(onClick = { onUpdateSplitSets(ex, (ex.defaultSets + 1).coerceAtMost(10)) }) {
                            Text("+", style = MaterialTheme.typography.titleLarge)
                        }
                        IconButton(onClick = { onDeleteSplitExercise(ex) }) {
                            Icon(Icons.Filled.DeleteOutline, "Delete from template")
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            GlassAccentButton(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(6.dp))
                Text("Add Exercise to Day $selectedDay", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }

    if (showAdd) {
        AddExerciseDialog(
            title = "Add to Day $selectedDay Template",
            onDismiss = { showAdd = false },
            onAdd = { name, muscle, equip, sets ->
                onAddSplitExercise(selectedDay, name, muscle, sets, equip)
                showAdd = false
            }
        )
    }
}

fun formatCleanNumber(v: Double): String {
    return if (v % 1.0 == 0.0) v.toInt().toString() else String.format("%.1f", v)
}
