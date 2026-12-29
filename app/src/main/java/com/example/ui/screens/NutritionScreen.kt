package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.FoodCatalogItemEntity
import com.example.data.local.MealEntryEntity
import com.example.data.local.SeedData
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RingActivity
import com.example.ui.theme.RingCalories
import com.example.ui.theme.RingProtein
import com.example.ui.theme.StatusBlue
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    state: MainUiState,
    onLogMeal: (String, FoodCatalogItemEntity, Double) -> Unit,
    onAddCustomFood: (String, Int, Double, Double, Double, Double, Double, String?) -> Unit,
    onToggleFavorite: (FoodCatalogItemEntity) -> Unit,
    onDeleteMeal: (MealEntryEntity) -> Unit,
    onAddWater: (Int) -> Unit,
    onAddActivity: (String, Int, Int) -> Unit,
    onDeleteActivity: (com.example.data.local.ActivityLogEntity) -> Unit
) {
    val cfg = LocalLiquidGlass.current
    var pickerMealType by remember { mutableStateOf<String?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }

    val mealsByType = state.todayMeals.groupBy { it.mealType }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("FUEL & RECOVERY", style = MaterialTheme.typography.labelMedium, color = cfg.accentPrimary)
                Text("Nutrition", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        // Calorie & Macro Glass Summary
        item {
            LiquidGlassCard(cornerRadius = 26.dp, opacityBoost = 0.04f) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile("Consumed", "${state.totalCaloriesConsumed.roundToInt()}", Modifier.weight(1f))
                        MiniStatTile("Target", "${state.settings.calorieGoal}", Modifier.weight(1f))
                        MiniStatTile("Est. Burn", "${state.totalEstimatedBurnKcal}", Modifier.weight(1f))
                        MiniStatTile("Left", "${state.remainingCalories}", Modifier.weight(1f))
                    }
                    MacroProgressBar("Protein", state.totalProteinG, state.settings.proteinGoalG.toDouble(), RingProtein)
                    MacroProgressBar("Carbs", state.totalCarbsG, state.settings.carbsGoalG.toDouble(), RingActivity)
                    MacroProgressBar("Fat", state.totalFatG, state.settings.fatGoalG.toDouble(), RingCalories)
                    Text(
                        text = "Fiber today: ${state.totalFiberG.roundToInt()} g",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // One-Tap Water Tracker
        item {
            val waterFrac = if (state.settings.waterGoalMl <= 0) 0f else (state.todayMetrics.waterMl.toFloat() / state.settings.waterGoalMl).coerceIn(0f, 1f)
            LiquidGlassCard(cornerRadius = 22.dp, tintColor = StatusBlue) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, null, tint = StatusBlue, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Water Tracker", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${state.todayMetrics.waterMl} / ${state.settings.waterGoalMl} ml",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusBlue
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { onAddWater(-250) }) {
                                Icon(Icons.Filled.Remove, "Remove 250ml", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(
                                onClick = { onAddWater(250) },
                                modifier = Modifier.testTag("water_add_250")
                            ) {
                                Icon(Icons.Filled.Add, "Add 250ml", tint = StatusBlue)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(StatusBlue.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(waterFrac)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(StatusBlue)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(250, 500, 750).forEach { ml ->
                            OutlinedButton(
                                onClick = { onAddWater(ml) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("+${ml}ml", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Meal Sections: Breakfast, Lunch, Evening Snacks, Dinner, Extra
        items(SeedData.mealTypes) { mealType ->
            val entries = mealsByType[mealType] ?: emptyList()
            val mealCals = entries.sumOf { it.calories }.roundToInt()
            LiquidGlassCard(cornerRadius = 22.dp, contentPadding = PaddingValues(14.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mealType, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$mealCals kcal • ${entries.size} items",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { pickerMealType = mealType },
                            modifier = Modifier.testTag("add_meal_${mealType.lowercase().replace(" ", "_")}")
                        ) {
                            Icon(Icons.Filled.Add, "Add food to $mealType", tint = cfg.accentPrimary)
                        }
                    }
                    entries.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.foodName, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "${entry.servingGrams.roundToInt()}g • P ${entry.proteinG.roundToInt()}g • C ${entry.carbsG.roundToInt()}g • F ${entry.fatG.roundToInt()}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${entry.calories.roundToInt()} kcal",
                                style = MaterialTheme.typography.labelLarge,
                                color = cfg.accentPrimary
                            )
                            IconButton(onClick = { onDeleteMeal(entry) }) {
                                Icon(Icons.Filled.DeleteOutline, "Delete food entry", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Calorie Burn & Manual Activity Logging (Clearly labeled as estimates)
        item {
            LiquidGlassCard(cornerRadius = 22.dp, tintColor = RingCalories) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, null, tint = RingCalories, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Estimated Calorie Burn", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Strength + steps + manual activities (estimates)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showActivityDialog = true }) {
                            Icon(Icons.Filled.Add, "Log activity", tint = RingCalories)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatTile("Workout*", "${state.estimatedWorkoutBurnKcal}", Modifier.weight(1f))
                        MiniStatTile("Steps*", "${state.estimatedStepBurnKcal}", Modifier.weight(1f))
                        MiniStatTile("Extra", "${state.todayMetrics.manualBurnKcal}", Modifier.weight(1f))
                    }
                    state.todayActivities.forEach { act ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(act.name, style = MaterialTheme.typography.bodyLarge)
                                Text("${act.durationMinutes} min • ${act.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("~${act.estimatedCalories} kcal", style = MaterialTheme.typography.labelLarge, color = RingCalories)
                            IconButton(onClick = { onDeleteActivity(act) }) {
                                Icon(Icons.Filled.DeleteOutline, "Delete activity", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text(
                        text = "*Conservative estimates only; manual activities are tracked separately to prevent double counting.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Food picker sheet
    pickerMealType?.let { mealType ->
        FoodPickerSheet(
            mealType = mealType,
            catalog = state.foodCatalog,
            onDismiss = { pickerMealType = null },
            onSelectFood = { food, grams ->
                onLogMeal(mealType, food, grams)
                pickerMealType = null
            },
            onToggleFavorite = onToggleFavorite,
            onOpenCreateCustom = {
                pickerMealType = null
                showCustomFoodDialog = true
            }
        )
    }

    if (showCustomFoodDialog) {
        CustomFoodDialog(
            onDismiss = { showCustomFoodDialog = false },
            onSave = { name, grams, cal, p, c, f, fib, logMeal ->
                onAddCustomFood(name, grams, cal, p, c, f, fib, logMeal)
                showCustomFoodDialog = false
            }
        )
    }

    if (showActivityDialog) {
        ManualActivityDialog(
            onDismiss = { showActivityDialog = false },
            onAdd = { name, min, kcal ->
                onAddActivity(name, min, kcal)
                showActivityDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoodPickerSheet(
    mealType: String,
    catalog: List<FoodCatalogItemEntity>,
    onDismiss: () -> Unit,
    onSelectFood: (FoodCatalogItemEntity, Double) -> Unit,
    onToggleFavorite: (FoodCatalogItemEntity) -> Unit,
    onOpenCreateCustom: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFood by remember { mutableStateOf<FoodCatalogItemEntity?>(null) }
    var gramsText by remember { mutableStateOf("100") }

    val filtered = remember(query, catalog) {
        if (query.isBlank()) catalog else catalog.filter { it.name.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Add to $mealType", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = onOpenCreateCustom) {
                    Text("+ Custom")
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                label = { Text("Search offline foods") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            if (selectedFood != null) {
                val food = selectedFood!!
                val g = gramsText.toDoubleOrNull() ?: food.servingGrams.toDouble()
                val factor = g / 100.0
                LiquidGlassCard(cornerRadius = 18.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = gramsText,
                            onValueChange = { gramsText = it },
                            label = { Text("Serving size (grams)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "${(food.caloriesPer100g * factor).roundToInt()} kcal • P ${(food.proteinPer100g * factor).roundToInt()}g • C ${(food.carbsPer100g * factor).roundToInt()}g • F ${(food.fatPer100g * factor).roundToInt()}g",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalLiquidGlass.current.accentPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { selectedFood = null },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Back") }
                            OutlinedButton(
                                onClick = { onSelectFood(food, g.coerceAtLeast(1.0)) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Log Food") }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                .clickable {
                                    selectedFood = item
                                    gramsText = item.servingGrams.toString()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${item.caloriesPer100g.roundToInt()} kcal / 100g • P ${item.proteinPer100g.roundToInt()}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(item) }) {
                                Icon(
                                    if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (item.isFavorite) RingCalories else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Double, Double, Double, Double, Double, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("100") }
    var cal by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    var f by remember { mutableStateOf("") }
    var fib by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Food (per 100g)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cal, onValueChange = { cal = it }, label = { Text("kcal/100g") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = serving, onValueChange = { serving = it }, label = { Text("Default g") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = p, onValueChange = { p = it }, label = { Text("Prot g") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("Carb g") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = f, onValueChange = { f = it }, label = { Text("Fat g") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = fib, onValueChange = { fib = it }, label = { Text("Fiber g") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    name,
                    serving.toIntOrNull() ?: 100,
                    cal.toDoubleOrNull() ?: 0.0,
                    p.toDoubleOrNull() ?: 0.0,
                    c.toDoubleOrNull() ?: 0.0,
                    f.toDoubleOrNull() ?: 0.0,
                    fib.toDoubleOrNull() ?: 0.0,
                    "Extra"
                )
            }) { Text("Save & Log") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ManualActivityDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("Incline Walk") }
    var duration by remember { mutableStateOf("30") }
    var kcal by remember { mutableStateOf("180") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Activity") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Activity") }, singleLine = true)
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (min)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = kcal, onValueChange = { kcal = it }, label = { Text("Est. calories burned") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onAdd(name, duration.toIntOrNull() ?: 20, kcal.toIntOrNull() ?: 100)
            }) { Text("Log") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
