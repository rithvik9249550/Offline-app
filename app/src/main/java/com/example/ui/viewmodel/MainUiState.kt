package com.example.ui.viewmodel

import androidx.compose.runtime.Immutable
import com.example.core.DateUtils
import com.example.data.local.ActivityLogEntity
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.DailyMetricsEntity
import com.example.data.local.FoodCatalogItemEntity
import com.example.data.local.MealEntryEntity
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.SplitDayEntity
import com.example.data.local.SplitExerciseEntity
import com.example.data.local.UserSettings
import com.example.data.local.WorkoutExerciseLogEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.repository.CalendarDayDetail
import com.example.data.repository.ExerciseHistoryPoint
import com.example.data.repository.OverloadSuggestion

enum class AppTab(val label: String) {
    TODAY("Today"),
    WORKOUT("Workout"),
    CALENDAR("Calendar"),
    PROGRESS("Progress"),
    NUTRITION("Nutrition")
}

@Immutable
data class ExerciseWithSets(
    val exercise: WorkoutExerciseLogEntity,
    val sets: List<WorkoutSetLogEntity>
) {
    val completedSetsCount: Int get() = sets.count { it.isCompleted }
    val totalSetsCount: Int get() = sets.size
    val isAllDone: Boolean get() = sets.isNotEmpty() && sets.all { it.isCompleted }
}

@Immutable
data class MainUiState(
    val isLoading: Boolean = true,
    val todayIso: String = DateUtils.todayIso(),
    val activeTab: AppTab = AppTab.TODAY,
    val settings: UserSettings = UserSettings(),
    val splitDays: List<SplitDayEntity> = emptyList(),
    val splitExercisesByDay: Map<Int, List<SplitExerciseEntity>> = emptyMap(),
    val todaySession: WorkoutSessionEntity? = null,
    val todayExercises: List<ExerciseWithSets> = emptyList(),
    val allSessions: List<WorkoutSessionEntity> = emptyList(),
    val weeklyStreak: Int = 0,
    val todayMeals: List<MealEntryEntity> = emptyList(),
    val foodCatalog: List<FoodCatalogItemEntity> = emptyList(),
    val todayMetrics: DailyMetricsEntity = DailyMetricsEntity(date = DateUtils.todayIso()),
    val todayActivities: List<ActivityLogEntity> = emptyList(),
    val recentMetrics: List<DailyMetricsEntity> = emptyList(),
    val personalRecords: List<PersonalRecordEntity> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntity> = emptyList(),
    val overloadSuggestions: List<OverloadSuggestion> = emptyList(),
    val loggedExerciseNames: List<String> = emptyList(),
    val selectedChartExercise: String = "",
    val selectedExerciseHistory: List<ExerciseHistoryPoint> = emptyList(),
    val calendarYear: Int = DateUtils.yearMonthOf(DateUtils.todayIso()).first,
    val calendarMonth: Int = DateUtils.yearMonthOf(DateUtils.todayIso()).second,
    val calendarDayDetail: CalendarDayDetail? = null,
    val selectedCalendarDate: String? = null,
    val showSettingsSheet: Boolean = false,
    val prToastMessage: String? = null,
    val liveSensorSteps: Int = 0,
    val hasStepSensor: Boolean = false
) {
    val totalCaloriesConsumed: Double get() = todayMeals.sumOf { it.calories }
    val totalProteinG: Double get() = todayMeals.sumOf { it.proteinG }
    val totalCarbsG: Double get() = todayMeals.sumOf { it.carbsG }
    val totalFatG: Double get() = todayMeals.sumOf { it.fatG }
    val totalFiberG: Double get() = todayMeals.sumOf { it.fiberG }

    val totalSteps: Int get() = todayMetrics.steps + liveSensorSteps
    val estimatedWorkoutBurnKcal: Int get() = todaySession?.estimatedCaloriesBurned ?: 0
    val estimatedStepBurnKcal: Int get() = (totalSteps * 0.04).toInt()
    val totalEstimatedBurnKcal: Int
        get() = estimatedWorkoutBurnKcal + todayMetrics.manualBurnKcal + estimatedStepBurnKcal
    val remainingCalories: Int
        get() = (settings.calorieGoal - totalCaloriesConsumed.toInt()).coerceAtLeast(-9999)

    val workoutCompletionFraction: Float
        get() {
            val s = todaySession ?: return 0f
            if (s.isRestDay) return 1f
            if (s.totalSets <= 0) return 0f
            return (s.completedSets.toFloat() / s.totalSets.toFloat()).coerceIn(0f, 1f)
        }
    val calorieGoalFraction: Float
        get() = if (settings.calorieGoal <= 0) 0f else (totalCaloriesConsumed / settings.calorieGoal).toFloat().coerceIn(0f, 1.5f)
    val proteinGoalFraction: Float
        get() = if (settings.proteinGoalG <= 0) 0f else (totalProteinG / settings.proteinGoalG).toFloat().coerceIn(0f, 1.5f)
    val activityGoalFraction: Float
        get() = if (settings.stepsGoal <= 0) 0f else (totalSteps.toFloat() / settings.stepsGoal.toFloat()).coerceIn(0f, 1.5f)

    val exercisesCompletedCount: Int get() = todayExercises.count { it.isAllDone }
    val exercisesRemainingCount: Int get() = (todayExercises.size - exercisesCompletedCount).coerceAtLeast(0)
}
