package com.example.data.repository

import com.example.core.DateUtils
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.DailyMetricsEntity
import com.example.data.local.FoodCatalogItemEntity
import com.example.data.local.MealEntryEntity
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.SeedData
import com.example.data.local.SplitDayEntity
import com.example.data.local.SplitExerciseEntity
import com.example.data.local.WorkoutExerciseLogEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

data class ExerciseHistoryPoint(
    val date: String,
    val bestWeightKg: Double,
    val estimated1Rm: Double,
    val totalVolumeKg: Double
)

data class OverloadSuggestion(
    val exerciseName: String,
    val currentBestWeightKg: Double,
    val suggestedWeightKg: Double,
    val reason: String
)

data class CalendarDayDetail(
    val session: WorkoutSessionEntity?,
    val exercises: List<Pair<WorkoutExerciseLogEntity, List<WorkoutSetLogEntity>>>,
    val metrics: DailyMetricsEntity?
)

class FitnessRepository(private val db: AppDatabase) {
    private val splitDao = db.splitDao()
    private val workoutDao = db.workoutDao()
    private val nutritionDao = db.nutritionDao()
    private val metricsDao = db.metricsDao()

    // Reactive streams
    val splitDays: Flow<List<SplitDayEntity>> = splitDao.observeSplitDays()
    val allSplitExercises: Flow<List<SplitExerciseEntity>> = splitDao.observeAllSplitExercises()
    val allSessions: Flow<List<WorkoutSessionEntity>> = workoutDao.observeAllSessions()
    val allCompletedSets: Flow<List<WorkoutSetLogEntity>> = workoutDao.observeAllCompletedSets()
    val loggedExerciseNames: Flow<List<String>> = workoutDao.observeLoggedExerciseNames()
    val personalRecords: Flow<List<PersonalRecordEntity>> = workoutDao.observePersonalRecords()
    val foodCatalog: Flow<List<FoodCatalogItemEntity>> = nutritionDao.observeFoodCatalog()
    val recentMetrics: Flow<List<DailyMetricsEntity>> = metricsDao.observeRecentMetrics()
    val bodyMeasurements: Flow<List<BodyMeasurementEntity>> = metricsDao.observeBodyMeasurements()

    fun observeSessionByDate(date: String): Flow<WorkoutSessionEntity?> =
        workoutDao.observeSessionByDate(date)

    fun observeSessionsBetween(startDate: String, endDate: String): Flow<List<WorkoutSessionEntity>> =
        workoutDao.observeSessionsBetween(startDate, endDate)

    fun observeExerciseLogs(sessionId: Long): Flow<List<WorkoutExerciseLogEntity>> =
        workoutDao.observeExerciseLogs(sessionId)

    fun observeSetLogsByDate(date: String): Flow<List<WorkoutSetLogEntity>> =
        workoutDao.observeSetLogsByDate(date)

    fun observeMealsByDate(date: String): Flow<List<MealEntryEntity>> =
        nutritionDao.observeMealsByDate(date)

    fun observeMetricsByDate(date: String): Flow<DailyMetricsEntity?> =
        metricsDao.observeMetricsByDate(date)

    fun observeActivityLogs(date: String): Flow<List<ActivityLogEntity>> =
        metricsDao.observeActivityLogs(date)

    // Pre-seed split templates & food catalog on first launch only
    suspend fun ensureSeeded() {
        if (splitDao.countSplitDays() == 0) {
            splitDao.insertSplitDays(SeedData.splitDays)
            splitDao.insertSplitExercises(SeedData.splitExercises)
        }
        if (nutritionDao.countFoodCatalog() == 0) {
            nutritionDao.insertFoods(SeedData.foodCatalog)
        }
    }

    /**
     * Ensures a workout session exists for [date]. Never overwrites historical completed logs.
     * Snapshots the current split day template when first created.
     */
    suspend fun ensureSessionForDate(date: String, dayNumber: Int): WorkoutSessionEntity {
        val existing = workoutDao.getSessionByDate(date)
        if (existing != null) return existing

        val splitDay = splitDao.getSplitDay(dayNumber) ?: SplitDayEntity(dayNumber, "Rest & Recovery", "Recovery", true)
        val initialStatus = if (splitDay.isRestDay) "REST" else "PLANNED"
        val templateExercises = if (splitDay.isRestDay) emptyList() else splitDao.getExercisesForDay(dayNumber)
        val totalSetsPlanned = templateExercises.sumOf { it.defaultSets.coerceAtLeast(1) }

        val sessionId = workoutDao.upsertSession(
            WorkoutSessionEntity(
                date = date,
                dayNumber = splitDay.dayNumber,
                titleSnapshot = splitDay.title,
                muscleGroupSnapshot = splitDay.muscleGroup,
                isRestDay = splitDay.isRestDay,
                status = initialStatus,
                totalSets = totalSetsPlanned,
                completedSets = 0,
                totalVolumeKg = 0.0,
                estimatedCaloriesBurned = 0
            )
        )

        templateExercises.forEachIndexed { idx, ex ->
            val exLogId = workoutDao.insertExerciseLog(
                WorkoutExerciseLogEntity(
                    sessionId = sessionId,
                    date = date,
                    exerciseName = ex.name,
                    muscleGroup = ex.muscleGroup,
                    equipmentType = ex.equipmentType,
                    orderIndex = idx,
                    notes = ex.notes
                )
            )
            val prevSets = getLatestSessionSetsForExercise(ex.name, date)
            val sets = (1..ex.defaultSets.coerceAtLeast(1)).map { setNum ->
                val prev = prevSets.firstOrNull { it.setNumber == setNum } ?: prevSets.lastOrNull()
                WorkoutSetLogEntity(
                    exerciseLogId = exLogId,
                    date = date,
                    exerciseName = ex.name,
                    setNumber = setNum,
                    weightKg = prev?.weightKg ?: 0.0,
                    reps = prev?.reps ?: 0,
                    prevWeightKg = prev?.weightKg,
                    prevReps = prev?.reps,
                    isCompleted = false
                )
            }
            workoutDao.insertSetLogs(sets)
        }

        return workoutDao.getSessionByDate(date)!!
    }

    /**
     * Switches today's session to a different split day ONLY if the user explicitly chooses to swap.
     */
    suspend fun switchSessionDay(date: String, newDayNumber: Int) {
        val existing = workoutDao.getSessionByDate(date)
        val splitDay = splitDao.getSplitDay(newDayNumber) ?: return
        val sessionId = if (existing != null) {
            // Remove previous uncompleted logs by replacing the exercise logs for this session
            val oldLogs = workoutDao.getExerciseLogsOnce(existing.id)
            oldLogs.forEach { workoutDao.deleteExerciseLog(it) }
            workoutDao.upsertSession(
                existing.copy(
                    dayNumber = splitDay.dayNumber,
                    titleSnapshot = splitDay.title,
                    muscleGroupSnapshot = splitDay.muscleGroup,
                    isRestDay = splitDay.isRestDay,
                    status = if (splitDay.isRestDay) "REST" else "PLANNED",
                    totalSets = 0,
                    completedSets = 0,
                    totalVolumeKg = 0.0,
                    estimatedCaloriesBurned = 0,
                    updatedAt = System.currentTimeMillis()
                )
            )
            existing.id
        } else {
            return ensureSessionForDate(date, newDayNumber).let { Unit }
        }

        if (!splitDay.isRestDay) {
            val templateExercises = splitDao.getExercisesForDay(newDayNumber)
            templateExercises.forEachIndexed { idx, ex ->
                val exLogId = workoutDao.insertExerciseLog(
                    WorkoutExerciseLogEntity(
                        sessionId = sessionId,
                        date = date,
                        exerciseName = ex.name,
                        muscleGroup = ex.muscleGroup,
                        equipmentType = ex.equipmentType,
                        orderIndex = idx,
                        notes = ex.notes
                    )
                )
                val prevSets = getLatestSessionSetsForExercise(ex.name, date)
                val sets = (1..ex.defaultSets.coerceAtLeast(1)).map { setNum ->
                    val prev = prevSets.firstOrNull { it.setNumber == setNum } ?: prevSets.lastOrNull()
                    WorkoutSetLogEntity(
                        exerciseLogId = exLogId,
                        date = date,
                        exerciseName = ex.name,
                        setNumber = setNum,
                        weightKg = prev?.weightKg ?: 0.0,
                        reps = prev?.reps ?: 0,
                        prevWeightKg = prev?.weightKg,
                        prevReps = prev?.reps,
                        isCompleted = false
                    )
                }
                workoutDao.insertSetLogs(sets)
            }
        }
        recalculateSessionStats(date)
    }

    suspend fun startWorkoutSession(date: String) {
        val session = workoutDao.getSessionByDate(date) ?: return
        if (session.startedAt == 0L) {
            workoutDao.upsertSession(
                session.copy(
                    startedAt = System.currentTimeMillis(),
                    status = if (session.isRestDay) "REST" else if (session.completedSets > 0) session.status else "IN_PROGRESS",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun finishWorkoutSession(date: String) {
        val session = workoutDao.getSessionByDate(date) ?: return
        val now = System.currentTimeMillis()
        val durationMin = if (session.startedAt > 0L) {
            (((now - session.startedAt) / 60000L).toInt()).coerceAtLeast(1)
        } else {
            (session.completedSets * 3).coerceAtLeast(0)
        }
        workoutDao.upsertSession(
            session.copy(
                finishedAt = now,
                durationMinutes = maxOf(session.durationMinutes, durationMin),
                updatedAt = now
            )
        )
        recalculateSessionStats(date)
    }

    /**
     * Updates a set and checks Personal Record status when completed.
     * Returns true if completing this set hit a new PR!
     */
    suspend fun updateSet(
        setLog: WorkoutSetLogEntity,
        weightKg: Double? = null,
        reps: Int? = null,
        completed: Boolean? = null
    ): Boolean {
        val nextWeight = (weightKg ?: setLog.weightKg).coerceAtLeast(0.0)
        val nextReps = (reps ?: setLog.reps).coerceAtLeast(0)
        val nextCompleted = completed ?: setLog.isCompleted

        var hitPr = setLog.isPr
        if (nextCompleted && !setLog.isCompleted && (nextWeight > 0 || nextReps > 0)) {
            hitPr = evaluateAndSavePr(setLog.exerciseName, nextWeight, nextReps, setLog.date)
        } else if (!nextCompleted) {
            hitPr = false
        }

        workoutDao.upsertSetLog(
            setLog.copy(
                weightKg = nextWeight,
                reps = nextReps,
                isCompleted = nextCompleted,
                isPr = hitPr,
                updatedAt = System.currentTimeMillis()
            )
        )

        // Start session clock automatically on first completed set
        if (nextCompleted) {
            startWorkoutSession(setLog.date)
        }
        recalculateSessionStats(setLog.date)
        return hitPr && nextCompleted && !setLog.isCompleted
    }

    suspend fun addSetToExercise(exerciseLog: WorkoutExerciseLogEntity) {
        val existingSets = workoutDao.getSetLogsForExerciseOnce(exerciseLog.id)
        val last = existingSets.lastOrNull()
        val nextSetNumber = (last?.setNumber ?: 0) + 1
        workoutDao.upsertSetLog(
            WorkoutSetLogEntity(
                exerciseLogId = exerciseLog.id,
                date = exerciseLog.date,
                exerciseName = exerciseLog.exerciseName,
                setNumber = nextSetNumber,
                weightKg = last?.weightKg ?: 0.0,
                reps = last?.reps ?: 0,
                prevWeightKg = last?.prevWeightKg,
                prevReps = last?.prevReps,
                isCompleted = false
            )
        )
        recalculateSessionStats(exerciseLog.date)
    }

    suspend fun removeSet(setLog: WorkoutSetLogEntity) {
        workoutDao.deleteSetLog(setLog)
        // Renumber remaining sets sequentially
        val remaining = workoutDao.getSetLogsForExerciseOnce(setLog.exerciseLogId)
        remaining.forEachIndexed { idx, s ->
            if (s.setNumber != idx + 1) {
                workoutDao.upsertSetLog(s.copy(setNumber = idx + 1))
            }
        }
        recalculateSessionStats(setLog.date)
    }

    suspend fun addExerciseToSession(
        sessionId: Long,
        date: String,
        name: String,
        muscleGroup: String,
        equipmentType: String,
        defaultSets: Int
    ) {
        val existing = workoutDao.getExerciseLogsOnce(sessionId)
        val exLogId = workoutDao.insertExerciseLog(
            WorkoutExerciseLogEntity(
                sessionId = sessionId,
                date = date,
                exerciseName = name.trim(),
                muscleGroup = muscleGroup.trim().ifEmpty { "General" },
                equipmentType = equipmentType,
                orderIndex = existing.size
            )
        )
        val prevSets = getLatestSessionSetsForExercise(name.trim(), date)
        val sets = (1..defaultSets.coerceIn(1, 10)).map { setNum ->
            val prev = prevSets.firstOrNull { it.setNumber == setNum } ?: prevSets.lastOrNull()
            WorkoutSetLogEntity(
                exerciseLogId = exLogId,
                date = date,
                exerciseName = name.trim(),
                setNumber = setNum,
                weightKg = prev?.weightKg ?: 0.0,
                reps = prev?.reps ?: 0,
                prevWeightKg = prev?.weightKg,
                prevReps = prev?.reps,
                isCompleted = false
            )
        }
        workoutDao.insertSetLogs(sets)
        recalculateSessionStats(date)
    }

    suspend fun removeExerciseFromSession(exerciseLog: WorkoutExerciseLogEntity) {
        workoutDao.deleteExerciseLog(exerciseLog)
        recalculateSessionStats(exerciseLog.date)
    }

    suspend fun updateExerciseNotes(exerciseLogId: Long, notes: String) {
        workoutDao.updateExerciseNotes(exerciseLogId, notes)
    }

    /**
     * One-tap "Copy Previous Workout": fills uncompleted sets with the last completed values
     * for each exercise in today's session.
     */
    suspend fun copyPreviousWorkoutIntoDate(date: String): Int {
        val currentLogs = workoutDao.getExerciseLogsByDate(date)
        var filledCount = 0
        for (exLog in currentLogs) {
            val prevSets = getLatestSessionSetsForExercise(exLog.exerciseName, date)
            if (prevSets.isEmpty()) continue
            val currentSets = workoutDao.getSetLogsForExerciseOnce(exLog.id)
            currentSets.forEachIndexed { idx, set ->
                val prev = prevSets.getOrNull(idx) ?: prevSets.last()
                if (!set.isCompleted) {
                    workoutDao.upsertSetLog(
                        set.copy(
                            weightKg = prev.weightKg,
                            reps = prev.reps,
                            prevWeightKg = prev.weightKg,
                            prevReps = prev.reps,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    filledCount++
                }
            }
        }
        return filledCount
    }

    // Edit future split template without ever touching historical workout_sessions
    suspend fun addSplitExercise(dayNumber: Int, name: String, muscleGroup: String, sets: Int, equipmentType: String) {
        val existing = splitDao.getExercisesForDay(dayNumber)
        splitDao.insertSplitExercise(
            SplitExerciseEntity(
                dayNumber = dayNumber,
                name = name.trim(),
                muscleGroup = muscleGroup.trim().ifEmpty { "General" },
                defaultSets = sets.coerceIn(1, 10),
                equipmentType = equipmentType,
                orderIndex = existing.size
            )
        )
    }

    suspend fun deleteSplitExercise(exercise: SplitExerciseEntity) {
        splitDao.deleteSplitExercise(exercise)
    }

    suspend fun updateSplitExerciseSets(exercise: SplitExerciseEntity, sets: Int) {
        splitDao.updateSplitExercise(exercise.copy(defaultSets = sets.coerceIn(1, 10), updatedAt = System.currentTimeMillis()))
    }

    // Calendar detail loader
    suspend fun loadCalendarDayDetail(date: String): CalendarDayDetail {
        val session = workoutDao.getSessionByDate(date)
        val metrics = metricsDao.getMetricsByDateOnce(date)
        val exercises = if (session != null) {
            val exLogs = workoutDao.getExerciseLogsOnce(session.id)
            exLogs.map { ex ->
                ex to workoutDao.getSetLogsForExerciseOnce(ex.id)
            }
        } else {
            emptyList()
        }
        return CalendarDayDetail(session, exercises, metrics)
    }

    // Analytics helpers
    suspend fun getExerciseHistory(name: String): List<ExerciseHistoryPoint> {
        val sets = workoutDao.getCompletedSetsForExerciseHistory(name)
        return sets.groupBy { it.date }.map { (date, daySets) ->
            val bestWeight = daySets.maxOfOrNull { it.weightKg } ?: 0.0
            val best1Rm = daySets.maxOfOrNull { compute1Rm(it.weightKg, it.reps) } ?: 0.0
            val vol = daySets.sumOf { (if (it.weightKg > 0) it.weightKg else 1.0) * it.reps }
            ExerciseHistoryPoint(date, bestWeight, best1Rm, vol)
        }.sortedBy { it.date }
    }

    suspend fun getOverloadSuggestions(): List<OverloadSuggestion> {
        val allSessions = workoutDao.getAllSessionsOnce()
        if (allSessions.isEmpty()) return emptyList()
        val suggestions = mutableListOf<OverloadSuggestion>()
        val prs = mutableListOf<String>()
        val names = allSessions.flatMap { workoutDao.getExerciseLogsOnce(it.id).map { e -> e.exerciseName } }.distinct()
        for (name in names.take(12)) {
            val history = workoutDao.getCompletedSetsForExerciseHistory(name)
            if (history.size < 3) continue
            val latestDate = history.maxOf { it.date }
            val latestSets = history.filter { it.date == latestDate && it.weightKg > 0 }
            if (latestSets.isEmpty()) continue
            val allStrong = latestSets.all { it.reps >= 10 }
            if (allStrong) {
                val topW = latestSets.maxOf { it.weightKg }
                val step = if (topW >= 40.0) 2.5 else 1.25
                suggestions.add(
                    OverloadSuggestion(
                        exerciseName = name,
                        currentBestWeightKg = topW,
                        suggestedWeightKg = topW + step,
                        reason = "All ${latestSets.size} sets hit 10+ reps last session"
                    )
                )
                prs.add(name)
            }
        }
        return suggestions.take(5)
    }

    // Nutrition
    suspend fun logMeal(
        date: String,
        mealType: String,
        food: FoodCatalogItemEntity,
        servingGrams: Double
    ) {
        val factor = servingGrams / 100.0
        nutritionDao.upsertMeal(
            MealEntryEntity(
                date = date,
                mealType = mealType,
                foodName = food.name,
                servingGrams = servingGrams,
                calories = (food.caloriesPer100g * factor),
                proteinG = (food.proteinPer100g * factor),
                carbsG = (food.carbsPer100g * factor),
                fatG = (food.fatPer100g * factor),
                fiberG = (food.fiberPer100g * factor),
                isFavorite = food.isFavorite
            )
        )
    }

    suspend fun addCustomFood(item: FoodCatalogItemEntity): Long = nutritionDao.upsertFood(item)

    suspend fun toggleFoodFavorite(item: FoodCatalogItemEntity) {
        nutritionDao.upsertFood(item.copy(isFavorite = !item.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteMeal(meal: MealEntryEntity) = nutritionDao.deleteMeal(meal)

    // Metrics, Water, Recovery & Body
    suspend fun updateDailyMetrics(date: String, transform: (DailyMetricsEntity) -> DailyMetricsEntity) {
        val current = metricsDao.getMetricsByDateOnce(date) ?: DailyMetricsEntity(date = date)
        val updated = transform(current).copy(updatedAt = System.currentTimeMillis())
        metricsDao.upsertMetrics(updated)
    }

    suspend fun addActivityLog(date: String, name: String, durationMinutes: Int, estimatedCalories: Int, source: String = "Manual Estimate") {
        metricsDao.insertActivityLog(
            ActivityLogEntity(
                date = date,
                name = name.trim(),
                durationMinutes = durationMinutes.coerceAtLeast(1),
                estimatedCalories = estimatedCalories.coerceAtLeast(0),
                source = source
            )
        )
        updateDailyMetrics(date) { m ->
            m.copy(
                activeMinutes = m.activeMinutes + durationMinutes.coerceAtLeast(0),
                manualBurnKcal = m.manualBurnKcal + estimatedCalories.coerceAtLeast(0)
            )
        }
    }

    suspend fun deleteActivityLog(log: ActivityLogEntity) {
        metricsDao.deleteActivityLog(log)
        updateDailyMetrics(log.date) { m ->
            m.copy(
                activeMinutes = (m.activeMinutes - log.durationMinutes).coerceAtLeast(0),
                manualBurnKcal = (m.manualBurnKcal - log.estimatedCalories).coerceAtLeast(0)
            )
        }
    }

    suspend fun addBodyMeasurement(measurement: BodyMeasurementEntity) {
        metricsDao.insertBodyMeasurement(measurement)
    }

    suspend fun deleteBodyMeasurement(measurement: BodyMeasurementEntity) {
        metricsDao.deleteBodyMeasurement(measurement)
    }

    // Export helpers
    suspend fun getAllSessionsOnce() = workoutDao.getAllSessionsOnce()
    suspend fun getAllMealsOnce() = nutritionDao.getAllMealsOnce()
    suspend fun getAllBodyMeasurementsOnce() = metricsDao.getAllBodyMeasurementsOnce()

    // Private helpers
    private suspend fun getLatestSessionSetsForExercise(name: String, beforeDate: String): List<WorkoutSetLogEntity> {
        val history = workoutDao.getPreviousCompletedSets(name, beforeDate)
        if (history.isEmpty()) return emptyList()
        val mostRecentDate = history.first().date
        return history.filter { it.date == mostRecentDate }.sortedBy { it.setNumber }
    }

    private suspend fun evaluateAndSavePr(
        exerciseName: String,
        weightKg: Double,
        reps: Int,
        date: String
    ): Boolean {
        val vol = (if (weightKg > 0) weightKg else 1.0) * reps
        val est1Rm = compute1Rm(weightKg, reps)
        val existing = workoutDao.getPersonalRecord(exerciseName)
        val isNewPr = existing == null ||
            est1Rm > existing.estimated1Rm + 0.01 ||
            weightKg > existing.bestWeightKg + 0.01 ||
            (weightKg == existing.bestWeightKg && reps > existing.bestReps)

        if (isNewPr) {
            workoutDao.upsertPersonalRecord(
                PersonalRecordEntity(
                    exerciseName = exerciseName,
                    bestWeightKg = maxOf(weightKg, existing?.bestWeightKg ?: 0.0),
                    bestReps = if (weightKg >= (existing?.bestWeightKg ?: 0.0)) reps else (existing?.bestReps ?: reps),
                    bestVolumeKg = maxOf(vol, existing?.bestVolumeKg ?: 0.0),
                    estimated1Rm = maxOf(est1Rm, existing?.estimated1Rm ?: 0.0),
                    achievedDate = date,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        return existing != null && isNewPr
    }

    private suspend fun recalculateSessionStats(date: String) {
        val session = workoutDao.getSessionByDate(date) ?: return
        val allSets = workoutDao.getSetLogsByDateOnce(date)
        val totalSets = allSets.size
        val completed = allSets.filter { it.isCompleted }
        val completedCount = completed.size
        val totalVol = completed.sumOf { (if (it.weightKg > 0) it.weightKg else 0.0) * it.reps }

        val status = when {
            session.isRestDay -> "REST"
            totalSets > 0 && completedCount >= totalSets -> "COMPLETED"
            completedCount > 0 -> "PARTIAL"
            session.startedAt > 0L -> "IN_PROGRESS"
            else -> "PLANNED"
        }

        // Conservative strength-training active calorie estimate (~6 kcal per completed set + volume factor)
        val estKcal = (completedCount * 8 + (totalVol * 0.025)).roundToInt()
        val estDuration = if (session.startedAt > 0L) {
            val mins = (((System.currentTimeMillis() - session.startedAt) / 60000L).toInt()).coerceAtLeast(1)
            maxOf(session.durationMinutes, mins)
        } else {
            if (completedCount > 0) completedCount * 3 else 0
        }

        workoutDao.upsertSession(
            session.copy(
                status = status,
                totalSets = totalSets,
                completedSets = completedCount,
                totalVolumeKg = totalVol,
                estimatedCaloriesBurned = estKcal,
                durationMinutes = estDuration,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    private fun compute1Rm(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return reps.toDouble()
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }

    companion object {
        fun computeWeeklyStreak(sessions: List<WorkoutSessionEntity>, todayIso: String = DateUtils.todayIso()): Int {
            val byDate = sessions.associateBy { it.date }
            var streak = 0
            for (offset in 0..60) {
                val d = DateUtils.addDays(todayIso, -offset)
                val s = byDate[d]
                when {
                    s != null && (s.status == "COMPLETED" || s.status == "PARTIAL" || s.status == "REST") -> streak++
                    offset == 0 -> continue // Today may still be in progress
                    else -> break
                }
            }
            return streak
        }
    }
}
