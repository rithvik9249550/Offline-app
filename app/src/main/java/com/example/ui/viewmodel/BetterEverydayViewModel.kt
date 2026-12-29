package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.AppContainer
import com.example.core.DataExporter
import com.example.core.DateUtils
import com.example.core.RestTimerState
import com.example.core.SpecularTilt
import com.example.data.local.ActivityLogEntity
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.DailyMetricsEntity
import com.example.data.local.FoodCatalogItemEntity
import com.example.data.local.MealEntryEntity
import com.example.data.local.SplitExerciseEntity
import com.example.data.local.UserSettings
import com.example.data.local.WorkoutExerciseLogEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.repository.FitnessRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BetterEverydayViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val prefs = container.themePreferences

    private val _uiState = MutableStateFlow(MainUiState(hasStepSensor = container.stepCounterManager.isAvailable))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val specularTilt: StateFlow<SpecularTilt> = container.gyroSensorManager.tilt
    val restTimerState: StateFlow<RestTimerState> = container.restTimerManager.state

    init {
        bootstrap()
    }

    private fun bootstrap() {
        val today = DateUtils.todayIso()

        viewModelScope.launch {
            repo.ensureSeeded()
            val initialSettings = prefs.settingsFlow.first()
            val dayNum = if (initialSettings.activeDayOverride in 1..7) {
                initialSettings.activeDayOverride
            } else {
                DateUtils.dayOfWeekIndex1To7(today)
            }
            repo.ensureSessionForDate(today, dayNum)
            refreshAnalytics()
        }

        // Settings
        viewModelScope.launch {
            prefs.settingsFlow.collectLatest { settings ->
                container.restTimerManager.setHapticsEnabled(settings.hapticsEnabled)
                _uiState.update { it.copy(settings = settings) }
            }
        }

        // Split template
        viewModelScope.launch {
            combine(repo.splitDays, repo.allSplitExercises) { days, exercises ->
                days to exercises.groupBy { it.dayNumber }
            }.collectLatest { (days, byDay) ->
                _uiState.update { it.copy(splitDays = days, splitExercisesByDay = byDay) }
            }
        }

        // Today session + exercises + sets
        viewModelScope.launch {
            repo.observeSessionByDate(today).flatMapLatest { session ->
                if (session == null) {
                    flowOf(Triple(null, emptyList(), emptyList()))
                } else {
                    combine(
                        repo.observeExerciseLogs(session.id),
                        repo.observeSetLogsByDate(today)
                    ) { exLogs, setLogs ->
                        Triple(session, exLogs, setLogs)
                    }
                }
            }.collectLatest { (session, exLogs, setLogs) ->
                val setsByEx = setLogs.groupBy { it.exerciseLogId }
                val combined = exLogs.map { ex ->
                    ExerciseWithSets(ex, (setsByEx[ex.id] ?: emptyList()).sortedBy { it.setNumber })
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        todaySession = session,
                        todayExercises = combined
                    )
                }
            }
        }

        // All sessions & streak
        viewModelScope.launch {
            repo.allSessions.collectLatest { sessions ->
                val streak = FitnessRepository.computeWeeklyStreak(sessions, today)
                _uiState.update { it.copy(allSessions = sessions, weeklyStreak = streak) }
            }
        }

        // Nutrition
        viewModelScope.launch {
            combine(repo.observeMealsByDate(today), repo.foodCatalog) { meals, catalog ->
                meals to catalog
            }.collectLatest { (meals, catalog) ->
                _uiState.update { it.copy(todayMeals = meals, foodCatalog = catalog) }
            }
        }

        // Daily metrics, activities & recent metrics
        viewModelScope.launch {
            combine(
                repo.observeMetricsByDate(today),
                repo.observeActivityLogs(today),
                repo.recentMetrics
            ) { metrics, acts, recent ->
                Triple(metrics ?: DailyMetricsEntity(date = today), acts, recent)
            }.collectLatest { (metrics, acts, recent) ->
                _uiState.update {
                    it.copy(todayMetrics = metrics, todayActivities = acts, recentMetrics = recent)
                }
            }
        }

        // PRs, Body measurements & logged exercise names
        viewModelScope.launch {
            combine(
                repo.personalRecords,
                repo.bodyMeasurements,
                repo.loggedExerciseNames
            ) { prs, body, names ->
                Triple(prs, body, names)
            }.collectLatest { (prs, body, names) ->
                _uiState.update { state ->
                    val chosen = state.selectedChartExercise.ifBlank { names.firstOrNull() ?: "" }
                    state.copy(
                        personalRecords = prs,
                        bodyMeasurements = body,
                        loggedExerciseNames = names,
                        selectedChartExercise = chosen
                    )
                }
                val chosen = _uiState.value.selectedChartExercise
                if (chosen.isNotBlank()) {
                    loadExerciseHistory(chosen)
                }
                refreshAnalytics()
            }
        }

        // Live step counter sensor
        viewModelScope.launch {
            container.stepCounterManager.sessionSteps.collectLatest { steps ->
                _uiState.update { it.copy(liveSensorSteps = steps) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == AppTab.PROGRESS) {
            refreshAnalytics()
        }
    }

    fun openSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }

    fun startTodayWorkoutAndOpenTab() {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.startWorkoutSession(today)
            _uiState.update { it.copy(activeTab = AppTab.WORKOUT) }
        }
    }

    fun finishTodayWorkout() {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.finishWorkoutSession(today)
            refreshAnalytics()
            showToast("Workout saved to today's history!")
        }
    }

    fun switchTodaySplitDay(dayNumber: Int) {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.switchSessionDay(today, dayNumber)
            prefs.updateSettings { it.copy(activeDayOverride = dayNumber) }
        }
    }

    fun updateSet(setLog: WorkoutSetLogEntity, weightKg: Double? = null, reps: Int? = null, completed: Boolean? = null) {
        viewModelScope.launch {
            val hitPr = repo.updateSet(setLog, weightKg, reps, completed)
            if (completed == true && !setLog.isCompleted) {
                container.restTimerManager.vibrateLight()
                if (_uiState.value.settings.autoStartRestTimer) {
                    container.restTimerManager.startTimer(_uiState.value.settings.defaultRestSeconds)
                }
                if (hitPr) {
                    showToast("New PR on ${setLog.exerciseName}!")
                }
                refreshAnalytics()
            }
        }
    }

    fun addSet(exerciseLog: WorkoutExerciseLogEntity) {
        viewModelScope.launch {
            repo.addSetToExercise(exerciseLog)
        }
    }

    fun removeSet(setLog: WorkoutSetLogEntity) {
        viewModelScope.launch {
            repo.removeSet(setLog)
        }
    }

    fun addExerciseToToday(name: String, muscleGroup: String, equipmentType: String, sets: Int) {
        val session = _uiState.value.todaySession ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.addExerciseToSession(session.id, session.date, name, muscleGroup, equipmentType, sets)
            showToast("Added $name")
        }
    }

    fun removeExerciseFromToday(exerciseLog: WorkoutExerciseLogEntity) {
        viewModelScope.launch {
            repo.removeExerciseFromSession(exerciseLog)
        }
    }

    fun updateExerciseNotes(exerciseLogId: Long, notes: String) {
        viewModelScope.launch {
            repo.updateExerciseNotes(exerciseLogId, notes)
        }
    }

    fun copyPreviousWorkout() {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            val count = repo.copyPreviousWorkoutIntoDate(today)
            if (count > 0) {
                showToast("Copied $count sets from previous workout")
            } else {
                showToast("No prior logs yet for today's exercises")
            }
        }
    }

    // Split template editor (never alters past logs)
    fun addSplitExercise(dayNumber: Int, name: String, muscleGroup: String, sets: Int, equipmentType: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.addSplitExercise(dayNumber, name, muscleGroup, sets, equipmentType)
            showToast("Added to Day $dayNumber template")
        }
    }

    fun deleteSplitExercise(exercise: SplitExerciseEntity) {
        viewModelScope.launch {
            repo.deleteSplitExercise(exercise)
        }
    }

    fun updateSplitExerciseSets(exercise: SplitExerciseEntity, sets: Int) {
        viewModelScope.launch {
            repo.updateSplitExerciseSets(exercise, sets)
        }
    }

    // Rest timer controls
    fun startRestTimer(seconds: Int) = container.restTimerManager.startTimer(seconds)
    fun toggleRestTimerPause() = container.restTimerManager.togglePause()
    fun resetRestTimer() = container.restTimerManager.reset()
    fun adjustRestTimer(deltaSec: Int) = container.restTimerManager.adjustBy(deltaSec)
    fun dismissRestTimer() = container.restTimerManager.dismiss()

    // Calendar
    fun navigateMonth(delta: Int) {
        val current = _uiState.value
        var year = current.calendarYear
        var month = current.calendarMonth + delta
        if (month > 11) {
            month = 0
            year++
        } else if (month < 0) {
            month = 11
            year--
        }
        _uiState.update { it.copy(calendarYear = year, calendarMonth = month) }
    }

    fun selectCalendarDate(dateIso: String) {
        viewModelScope.launch {
            val detail = repo.loadCalendarDayDetail(dateIso)
            _uiState.update { it.copy(selectedCalendarDate = dateIso, calendarDayDetail = detail) }
        }
    }

    fun dismissCalendarDetail() {
        _uiState.update { it.copy(selectedCalendarDate = null, calendarDayDetail = null) }
    }

    // Nutrition
    fun logMeal(mealType: String, food: FoodCatalogItemEntity, grams: Double) {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.logMeal(today, mealType, food, grams)
            showToast("Logged ${food.name}")
        }
    }

    fun addCustomFoodAndOptionalLog(
        name: String,
        servingGrams: Int,
        cal100: Double,
        prot100: Double,
        carbs100: Double,
        fat100: Double,
        fiber100: Double,
        mealTypeToLogNow: String?
    ) {
        if (name.isBlank()) return
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            val item = FoodCatalogItemEntity(
                name = name.trim(),
                servingGrams = servingGrams.coerceAtLeast(1),
                caloriesPer100g = cal100.coerceAtLeast(0.0),
                proteinPer100g = prot100.coerceAtLeast(0.0),
                carbsPer100g = carbs100.coerceAtLeast(0.0),
                fatPer100g = fat100.coerceAtLeast(0.0),
                fiberPer100g = fiber100.coerceAtLeast(0.0),
                isFavorite = true,
                isCustom = true
            )
            repo.addCustomFood(item)
            if (mealTypeToLogNow != null) {
                repo.logMeal(today, mealTypeToLogNow, item, servingGrams.toDouble())
            }
            showToast("Saved ${item.name}")
        }
    }

    fun toggleFoodFavorite(item: FoodCatalogItemEntity) {
        viewModelScope.launch { repo.toggleFoodFavorite(item) }
    }

    fun deleteMeal(meal: MealEntryEntity) {
        viewModelScope.launch { repo.deleteMeal(meal) }
    }

    // Water, Steps, Sleep, Recovery, Activities
    fun addWater(deltaMl: Int) {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.updateDailyMetrics(today) { m ->
                m.copy(waterMl = (m.waterMl + deltaMl).coerceIn(0, 15000))
            }
            if (_uiState.value.settings.hapticsEnabled) {
                container.restTimerManager.vibrateLight()
            }
        }
    }

    fun updateDailyMetrics(transform: (DailyMetricsEntity) -> DailyMetricsEntity) {
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.updateDailyMetrics(today, transform)
        }
    }

    fun addActivityLog(name: String, durationMin: Int, estimatedKcal: Int) {
        if (name.isBlank()) return
        val today = _uiState.value.todayIso
        viewModelScope.launch {
            repo.addActivityLog(today, name, durationMin, estimatedKcal)
            showToast("Logged $name (~$estimatedKcal kcal)")
        }
    }

    fun deleteActivityLog(log: ActivityLogEntity) {
        viewModelScope.launch { repo.deleteActivityLog(log) }
    }

    // Body Transformation
    fun addBodyMeasurement(measurement: BodyMeasurementEntity) {
        viewModelScope.launch {
            repo.addBodyMeasurement(measurement)
            showToast("Body measurement saved")
        }
    }

    fun deleteBodyMeasurement(measurement: BodyMeasurementEntity) {
        viewModelScope.launch { repo.deleteBodyMeasurement(measurement) }
    }

    // Progress Analytics
    fun selectChartExercise(name: String) {
        _uiState.update { it.copy(selectedChartExercise = name) }
        loadExerciseHistory(name)
    }

    private fun loadExerciseHistory(name: String) {
        viewModelScope.launch {
            val pts = repo.getExerciseHistory(name)
            _uiState.update { it.copy(selectedExerciseHistory = pts) }
        }
    }

    private fun refreshAnalytics() {
        viewModelScope.launch {
            val suggestions = repo.getOverloadSuggestions()
            _uiState.update { it.copy(overloadSuggestions = suggestions) }
        }
    }

    // Theme & User Settings
    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            prefs.updateSettings(transform)
        }
    }

    // Offline Export
    fun exportJson(context: Context) {
        viewModelScope.launch {
            val json = DataExporter.buildJsonExport(
                repo.getAllSessionsOnce(),
                repo.getAllMealsOnce(),
                repo.getAllBodyMeasurementsOnce()
            )
            DataExporter.shareText(context, "Better Everyday Backup (JSON)", json, "application/json")
        }
    }

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            val csv = DataExporter.buildWorkoutsCsv(repo.getAllSessionsOnce())
            DataExporter.shareText(context, "Better Everyday Workouts (CSV)", csv, "text/csv")
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(prToastMessage = null) }
    }

    fun startStepCounterIfPermitted() {
        container.stepCounterManager.start()
    }

    private fun showToast(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(prToastMessage = message) }
            delay(2800L)
            _uiState.update { if (it.prToastMessage == message) it.copy(prToastMessage = null) else it }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BetterEverydayViewModel(container) as T
        }
    }
}
