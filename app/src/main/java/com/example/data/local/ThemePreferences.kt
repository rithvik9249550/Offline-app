package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "better_everyday_prefs")

data class UserSettings(
    val isDarkMode: Boolean = true,
    val presetId: String = "aurora_neon",
    val customColors: List<Long> = listOf(0xFF00E5FF, 0xFF7C4DFF, 0xFFFF4081),
    val gradientSpeed: Float = 1.0f,       // 0.2f .. 2.5f
    val blurIntensity: Float = 24f,        // 8f .. 40f
    val glassOpacity: Float = 0.11f,       // 0.05f .. 0.26f
    val gyroEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoStartRestTimer: Boolean = true,
    val defaultRestSeconds: Int = 90,
    val calorieGoal: Int = 2600,
    val proteinGoalG: Int = 180,
    val carbsGoalG: Int = 280,
    val fatGoalG: Int = 75,
    val waterGoalMl: Int = 3500,
    val stepsGoal: Int = 10000,
    val activeDayOverride: Int = 0, // 0 = follow weekday (1..7), else manual 1..7
    val userDisplayName: String = "Athlete"
)

class ThemePreferences(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PRESET_ID = stringPreferencesKey("preset_id")
        val CUSTOM_C1 = longPreferencesKey("custom_c1")
        val CUSTOM_C2 = longPreferencesKey("custom_c2")
        val CUSTOM_C3 = longPreferencesKey("custom_c3")
        val GRADIENT_SPEED = floatPreferencesKey("gradient_speed")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val GYRO_ENABLED = booleanPreferencesKey("gyro_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AUTO_REST = booleanPreferencesKey("auto_rest")
        val DEFAULT_REST_SEC = intPreferencesKey("default_rest_sec")
        val CALORIE_GOAL = intPreferencesKey("calorie_goal")
        val PROTEIN_GOAL = intPreferencesKey("protein_goal")
        val CARBS_GOAL = intPreferencesKey("carbs_goal")
        val FAT_GOAL = intPreferencesKey("fat_goal")
        val WATER_GOAL = intPreferencesKey("water_goal")
        val STEPS_GOAL = intPreferencesKey("steps_goal")
        val ACTIVE_DAY_OVERRIDE = intPreferencesKey("active_day_override")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            isDarkMode = p[Keys.DARK_MODE] ?: true,
            presetId = p[Keys.PRESET_ID] ?: "aurora_neon",
            customColors = listOf(
                p[Keys.CUSTOM_C1] ?: 0xFF00E5FFL,
                p[Keys.CUSTOM_C2] ?: 0xFF7C4DFFL,
                p[Keys.CUSTOM_C3] ?: 0xFFFF4081L
            ),
            gradientSpeed = p[Keys.GRADIENT_SPEED] ?: 1.0f,
            blurIntensity = p[Keys.BLUR_INTENSITY] ?: 24f,
            glassOpacity = p[Keys.GLASS_OPACITY] ?: 0.11f,
            gyroEnabled = p[Keys.GYRO_ENABLED] ?: true,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
            autoStartRestTimer = p[Keys.AUTO_REST] ?: true,
            defaultRestSeconds = p[Keys.DEFAULT_REST_SEC] ?: 90,
            calorieGoal = p[Keys.CALORIE_GOAL] ?: 2600,
            proteinGoalG = p[Keys.PROTEIN_GOAL] ?: 180,
            carbsGoalG = p[Keys.CARBS_GOAL] ?: 280,
            fatGoalG = p[Keys.FAT_GOAL] ?: 75,
            waterGoalMl = p[Keys.WATER_GOAL] ?: 3500,
            stepsGoal = p[Keys.STEPS_GOAL] ?: 10000,
            activeDayOverride = p[Keys.ACTIVE_DAY_OVERRIDE] ?: 0,
            userDisplayName = p[Keys.USER_NAME] ?: "Athlete"
        )
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.dataStore.edit { p ->
            val current = UserSettings(
                isDarkMode = p[Keys.DARK_MODE] ?: true,
                presetId = p[Keys.PRESET_ID] ?: "aurora_neon",
                customColors = listOf(
                    p[Keys.CUSTOM_C1] ?: 0xFF00E5FFL,
                    p[Keys.CUSTOM_C2] ?: 0xFF7C4DFFL,
                    p[Keys.CUSTOM_C3] ?: 0xFFFF4081L
                ),
                gradientSpeed = p[Keys.GRADIENT_SPEED] ?: 1.0f,
                blurIntensity = p[Keys.BLUR_INTENSITY] ?: 24f,
                glassOpacity = p[Keys.GLASS_OPACITY] ?: 0.11f,
                gyroEnabled = p[Keys.GYRO_ENABLED] ?: true,
                hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
                autoStartRestTimer = p[Keys.AUTO_REST] ?: true,
                defaultRestSeconds = p[Keys.DEFAULT_REST_SEC] ?: 90,
                calorieGoal = p[Keys.CALORIE_GOAL] ?: 2600,
                proteinGoalG = p[Keys.PROTEIN_GOAL] ?: 180,
                carbsGoalG = p[Keys.CARBS_GOAL] ?: 280,
                fatGoalG = p[Keys.FAT_GOAL] ?: 75,
                waterGoalMl = p[Keys.WATER_GOAL] ?: 3500,
                stepsGoal = p[Keys.STEPS_GOAL] ?: 10000,
                activeDayOverride = p[Keys.ACTIVE_DAY_OVERRIDE] ?: 0,
                userDisplayName = p[Keys.USER_NAME] ?: "Athlete"
            )
            val next = transform(current)
            p[Keys.DARK_MODE] = next.isDarkMode
            p[Keys.PRESET_ID] = next.presetId
            p[Keys.CUSTOM_C1] = next.customColors.getOrElse(0) { 0xFF00E5FFL }
            p[Keys.CUSTOM_C2] = next.customColors.getOrElse(1) { 0xFF7C4DFFL }
            p[Keys.CUSTOM_C3] = next.customColors.getOrElse(2) { 0xFFFF4081L }
            p[Keys.GRADIENT_SPEED] = next.gradientSpeed
            p[Keys.BLUR_INTENSITY] = next.blurIntensity
            p[Keys.GLASS_OPACITY] = next.glassOpacity
            p[Keys.GYRO_ENABLED] = next.gyroEnabled
            p[Keys.HAPTICS_ENABLED] = next.hapticsEnabled
            p[Keys.AUTO_REST] = next.autoStartRestTimer
            p[Keys.DEFAULT_REST_SEC] = next.defaultRestSeconds
            p[Keys.CALORIE_GOAL] = next.calorieGoal
            p[Keys.PROTEIN_GOAL] = next.proteinGoalG
            p[Keys.CARBS_GOAL] = next.carbsGoalG
            p[Keys.FAT_GOAL] = next.fatGoalG
            p[Keys.WATER_GOAL] = next.waterGoalMl
            p[Keys.STEPS_GOAL] = next.stepsGoal
            p[Keys.ACTIVE_DAY_OVERRIDE] = next.activeDayOverride
            p[Keys.USER_NAME] = next.userDisplayName
        }
    }
}
