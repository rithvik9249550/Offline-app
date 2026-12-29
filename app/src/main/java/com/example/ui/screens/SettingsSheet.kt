package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.ui.theme.AuraPresets
import com.example.ui.theme.CustomColorSwatches
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsThemeSheet(
    settings: UserSettings,
    hasHardwareGyro: Boolean,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingSlot by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Theme Customizer & Settings", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "100% Offline • No Sign-In Required • Local SQLite Storage",
                style = MaterialTheme.typography.labelSmall,
                color = StatusGreen
            )

            // Dark / Light Mode toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("OLED Dark Mode", style = MaterialTheme.typography.titleMedium)
                    Text("Turn off for frosted Light Mode", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings.isDarkMode,
                    onCheckedChange = { dark -> onUpdateSettings { it.copy(isDarkMode = dark) } },
                    modifier = Modifier.testTag("toggle_dark_mode")
                )
            }

            // Rainbow Gradient Presets
            Text("Ambient Aura Presets", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuraPresets.forEach { preset ->
                    val active = settings.presetId == preset.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onUpdateSettings { it.copy(presetId = preset.id) } }
                            .border(
                                width = if (active) 2.dp else 0.75.dp,
                                color = if (active) preset.accentPrimary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(preset.colors)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Icon(Icons.Filled.Check, null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(preset.name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Custom 3-color Picker
            Text("Custom Aura Colors", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                settings.customColors.forEachIndexed { idx, hex ->
                    val selectedSlot = settings.presetId == "custom" && editingSlot == idx
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selectedSlot) 3.dp else 1.dp,
                                color = if (selectedSlot) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable {
                                editingSlot = idx
                                onUpdateSettings { it.copy(presetId = "custom") }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${idx + 1}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.Black)
                    }
                }
                Text("Pick color slot, then swatch", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomColorSwatches.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(Color(swatch))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable {
                                onUpdateSettings { cur ->
                                    val nextList = cur.customColors.toMutableList()
                                    while (nextList.size < 3) nextList.add(0xFF00E5FFL)
                                    nextList[editingSlot.coerceIn(0, 2)] = swatch
                                    cur.copy(presetId = "custom", customColors = nextList)
                                }
                            }
                    )
                }
            }

            // Glass Sliders
            SliderRow("Gradient Speed", settings.gradientSpeed, 0.25f..2.5f, "${String.format("%.1f", settings.gradientSpeed)}x") { v ->
                onUpdateSettings { it.copy(gradientSpeed = v) }
            }
            SliderRow("Aura Softness / Blur", settings.blurIntensity, 10f..40f, "${settings.blurIntensity.toInt()}") { v ->
                onUpdateSettings { it.copy(blurIntensity = v) }
            }
            SliderRow("Glass Opacity", settings.glassOpacity, 0.05f..0.26f, "${(settings.glassOpacity * 100).toInt()}%") { v ->
                onUpdateSettings { it.copy(glassOpacity = v) }
            }

            // Toggles
            ToggleRow(
                title = "Gyro Specular Reflections",
                subtitle = if (hasHardwareGyro) "Hardware gyroscope active" else "Idle shimmer fallback active",
                checked = settings.gyroEnabled
            ) { v -> onUpdateSettings { it.copy(gyroEnabled = v) } }

            ToggleRow(
                title = "Haptic Feedback",
                subtitle = "Tactile click on set completion & timer",
                checked = settings.hapticsEnabled
            ) { v -> onUpdateSettings { it.copy(hapticsEnabled = v) } }

            ToggleRow(
                title = "Auto-Start Rest Timer",
                subtitle = "Starts ${settings.defaultRestSeconds}s countdown after completing a set",
                checked = settings.autoStartRestTimer
            ) { v -> onUpdateSettings { it.copy(autoStartRestTimer = v) } }

            // Rest Timer Default Presets
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(30, 60, 90, 120, 180).forEach { sec ->
                    val active = settings.defaultRestSeconds == sec
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (active) LocalLiquidGlass.current.accentPrimary.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            )
                            .clickable { onUpdateSettings { it.copy(defaultRestSeconds = sec) } },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${sec}s", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Daily Goals
            Text("Daily Targets", style = MaterialTheme.typography.titleMedium)
            var calText by remember(settings.calorieGoal) { mutableStateOf(settings.calorieGoal.toString()) }
            var protText by remember(settings.proteinGoalG) { mutableStateOf(settings.proteinGoalG.toString()) }
            var waterText by remember(settings.waterGoalMl) { mutableStateOf(settings.waterGoalMl.toString()) }
            var stepsText by remember(settings.stepsGoal) { mutableStateOf(settings.stepsGoal.toString()) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = calText,
                    onValueChange = {
                        calText = it
                        it.toIntOrNull()?.let { v -> onUpdateSettings { s -> s.copy(calorieGoal = v.coerceAtLeast(500)) } }
                    },
                    label = { Text("Calories") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = protText,
                    onValueChange = {
                        protText = it
                        it.toIntOrNull()?.let { v -> onUpdateSettings { s -> s.copy(proteinGoalG = v.coerceAtLeast(20)) } }
                    },
                    label = { Text("Protein g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = waterText,
                    onValueChange = {
                        waterText = it
                        it.toIntOrNull()?.let { v -> onUpdateSettings { s -> s.copy(waterGoalMl = v.coerceAtLeast(500)) } }
                    },
                    label = { Text("Water ml") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = {
                        stepsText = it
                        it.toIntOrNull()?.let { v -> onUpdateSettings { s -> s.copy(stepsGoal = v.coerceAtLeast(1000)) } }
                    },
                    label = { Text("Steps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Export
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("CSV Backup")
                }
                OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("JSON Backup")
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(valueLabel, style = MaterialTheme.typography.labelLarge, color = LocalLiquidGlass.current.accentPrimary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
