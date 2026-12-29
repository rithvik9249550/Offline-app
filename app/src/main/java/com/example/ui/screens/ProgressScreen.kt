package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.DateUtils
import com.example.data.local.BodyMeasurementEntity
import com.example.ui.components.GlassBarChart
import com.example.ui.components.GlassLineChart
import com.example.ui.theme.GlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RingProtein
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusYellow
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    state: MainUiState,
    onSelectChartExercise: (String) -> Unit,
    onAddBodyMeasurement: (BodyMeasurementEntity) -> Unit,
    onDeleteBodyMeasurement: (BodyMeasurementEntity) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val cfg = LocalLiquidGlass.current
    var showBodyDialog by remember { mutableStateOf(false) }

    // Muscle-group frequency over recorded sessions
    val muscleFreq = remember(state.allSessions) {
        state.allSessions
            .filter { !it.isRestDay && (it.status == "COMPLETED" || it.status == "PARTIAL") }
            .groupBy { it.titleSnapshot.split(" ").first() }
            .map { (k, list) -> k to list.size.toFloat() }
            .sortedByDescending { it.second }
            .take(6)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ANALYTICS", style = MaterialTheme.typography.labelMedium, color = cfg.accentPrimary)
                    Text("Progress", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, "Theme & Settings")
                }
            }
        }

        // Progressive Overload Smart Suggestions
        if (state.overloadSuggestions.isNotEmpty()) {
            item {
                LiquidGlassCard(cornerRadius = 24.dp, tintColor = StatusGreen, opacityBoost = 0.04f) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.TrendingUp, null, tint = StatusGreen, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ready to Increase Weight", style = MaterialTheme.typography.titleLarge)
                        }
                        state.overloadSuggestions.forEach { sug ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sug.exerciseName, style = MaterialTheme.typography.titleMedium)
                                    Text(sug.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                GlassBadge(tint = StatusGreen) {
                                    Text(
                                        "${formatCleanNumber(sug.currentBestWeightKg)}→${formatCleanNumber(sug.suggestedWeightKg)} kg",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = StatusGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Strength Progression Chart
        item {
            LiquidGlassCard(cornerRadius = 24.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Strength Progression", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Estimated 1RM & top weight trend",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    if (state.loggedExerciseNames.isEmpty()) {
                        Text(
                            "Complete workout sets to unlock your strength trend charts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.loggedExerciseNames.forEach { name ->
                                val active = name == state.selectedChartExercise
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (active) cfg.accentPrimary.copy(alpha = 0.24f)
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                        )
                                        .clickable { onSelectChartExercise(name) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (state.selectedExerciseHistory.isNotEmpty()) {
                            GlassLineChart(
                                values = state.selectedExerciseHistory.map { it.estimated1Rm.toFloat() },
                                labels = state.selectedExerciseHistory.map { DateUtils.formatShortDate(it.date) },
                                lineColor = cfg.accentPrimary,
                                unitSuffix = " kg"
                            )
                        }
                    }
                }
            }
        }

        // Muscle Group Frequency Chart
        item {
            LiquidGlassCard(cornerRadius = 24.dp) {
                Column {
                    Text("Muscle Group Frequency", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    if (muscleFreq.isEmpty()) {
                        Text(
                            "Complete your first split session to visualize training balance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        GlassBarChart(items = muscleFreq, barColor = cfg.accentSecondary)
                    }
                }
            }
        }

        // Personal Records Board
        item {
            LiquidGlassCard(cornerRadius = 24.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.EmojiEvents, null, tint = StatusYellow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Personal Records", style = MaterialTheme.typography.titleLarge)
                    }
                    if (state.personalRecords.isEmpty()) {
                        Text(
                            "Your best lifts will appear here automatically as you log sets.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.personalRecords.take(8).forEach { pr ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Est 1RM: ${pr.estimated1Rm.roundToInt()} kg • ${DateUtils.formatShortDate(pr.achievedDate)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${formatCleanNumber(pr.bestWeightKg)} kg × ${pr.bestReps}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusYellow
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body Transformation Section
        item {
            LiquidGlassCard(cornerRadius = 24.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Body Transformation", style = MaterialTheme.typography.titleLarge)
                            Text("Private offline measurements & photos", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = { showBodyDialog = true },
                            modifier = Modifier.testTag("add_body_measurement_button")
                        ) {
                            Icon(Icons.Filled.Add, "Log body measurement", tint = cfg.accentPrimary)
                        }
                    }

                    val chronological = state.bodyMeasurements.sortedBy { it.date }
                    if (chronological.size >= 2) {
                        GlassLineChart(
                            values = chronological.map { it.weightKg.toFloat() },
                            labels = chronological.map { DateUtils.formatShortDate(it.date) },
                            lineColor = RingProtein,
                            unitSuffix = " kg"
                        )
                    } else if (chronological.isEmpty()) {
                        Text(
                            "Tap + to log bodyweight, body fat %, chest, waist, arms, thighs, or an optional private progress photo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(state.bodyMeasurements.take(6), key = { it.id }) { m ->
            LiquidGlassCard(cornerRadius = 20.dp, contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!m.photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(m.photoUri),
                            contentDescription = "Progress photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${formatCleanNumber(m.weightKg)} kg" + (m.bodyFatPct?.let { " • ${formatCleanNumber(it)}% BF" } ?: ""),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            DateUtils.formatDisplayDate(m.date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val parts = buildList {
                            m.waistCm?.let { add("Waist ${formatCleanNumber(it)}") }
                            m.chestCm?.let { add("Chest ${formatCleanNumber(it)}") }
                            m.armsCm?.let { add("Arms ${formatCleanNumber(it)}") }
                            m.shouldersCm?.let { add("Shld ${formatCleanNumber(it)}") }
                        }
                        if (parts.isNotEmpty()) {
                            Text(
                                parts.joinToString(" • ") + " cm",
                                style = MaterialTheme.typography.labelSmall,
                                color = cfg.accentPrimary
                            )
                        }
                    }
                    IconButton(onClick = { onDeleteBodyMeasurement(m) }) {
                        Icon(Icons.Filled.DeleteOutline, "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Offline Data Export (CSV / JSON)
        item {
            LiquidGlassCard(cornerRadius = 24.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Offline Backup & Export", style = MaterialTheme.typography.titleLarge)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_csv_button")
                        ) {
                            Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export CSV")
                        }
                        OutlinedButton(
                            onClick = onExportJson,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_json_button")
                        ) {
                            Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                    }
                }
            }
        }
    }

    if (showBodyDialog) {
        BodyMeasurementDialog(
            onDismiss = { showBodyDialog = false },
            onSave = { entry ->
                onAddBodyMeasurement(entry)
                showBodyDialog = false
            }
        )
    }
}

@Composable
private fun BodyMeasurementDialog(
    onDismiss: () -> Unit,
    onSave: (BodyMeasurementEntity) -> Unit
) {
    val context = LocalContext.current
    var weight by remember { mutableStateOf("") }
    var bodyFat by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var arms by remember { mutableStateOf("") }
    var shoulders by remember { mutableStateOf("") }
    var thighs by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            photoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Metrics") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weight, onValueChange = { weight = it },
                        label = { Text("Weight kg") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bodyFat, onValueChange = { bodyFat = it },
                        label = { Text("BF %") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest, onValueChange = { chest = it },
                        label = { Text("Chest cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waist, onValueChange = { waist = it },
                        label = { Text("Waist cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = arms, onValueChange = { arms = it },
                        label = { Text("Arms cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = shoulders, onValueChange = { shoulders = it },
                        label = { Text("Shoulders") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = thighs, onValueChange = { thighs = it },
                    label = { Text("Thighs cm") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (photoUri != null) "Photo Attached ✓" else "Add Private Progress Photo")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val w = weight.toDoubleOrNull() ?: return@TextButton
                onSave(
                    BodyMeasurementEntity(
                        date = DateUtils.todayIso(),
                        weightKg = w,
                        bodyFatPct = bodyFat.toDoubleOrNull(),
                        chestCm = chest.toDoubleOrNull(),
                        waistCm = waist.toDoubleOrNull(),
                        armsCm = arms.toDoubleOrNull(),
                        shouldersCm = shoulders.toDoubleOrNull(),
                        thighsCm = thighs.toDoubleOrNull(),
                        photoUri = photoUri
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
