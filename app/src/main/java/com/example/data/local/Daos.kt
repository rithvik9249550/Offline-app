package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitDao {
    @Query("SELECT * FROM split_days ORDER BY dayNumber ASC")
    fun observeSplitDays(): Flow<List<SplitDayEntity>>

    @Query("SELECT * FROM split_days ORDER BY dayNumber ASC")
    suspend fun getSplitDaysOnce(): List<SplitDayEntity>

    @Query("SELECT * FROM split_days WHERE dayNumber = :dayNumber LIMIT 1")
    suspend fun getSplitDay(dayNumber: Int): SplitDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitDays(days: List<SplitDayEntity>)

    @Query("SELECT * FROM split_exercises ORDER BY dayNumber ASC, orderIndex ASC, id ASC")
    fun observeAllSplitExercises(): Flow<List<SplitExerciseEntity>>

    @Query("SELECT * FROM split_exercises WHERE dayNumber = :dayNumber ORDER BY orderIndex ASC, id ASC")
    suspend fun getExercisesForDay(dayNumber: Int): List<SplitExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitExercise(exercise: SplitExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitExercises(exercises: List<SplitExerciseEntity>)

    @Update
    suspend fun updateSplitExercise(exercise: SplitExerciseEntity)

    @Delete
    suspend fun deleteSplitExercise(exercise: SplitExerciseEntity)

    @Query("SELECT COUNT(*) FROM split_days")
    suspend fun countSplitDays(): Int
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_sessions WHERE date = :date LIMIT 1")
    fun observeSessionByDate(date: String): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE date = :date LIMIT 1")
    suspend fun getSessionByDate(date: String): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun observeSessionsBetween(startDate: String, endDate: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: WorkoutSessionEntity): Long

    @Query("SELECT * FROM workout_exercise_logs WHERE sessionId = :sessionId ORDER BY orderIndex ASC, id ASC")
    fun observeExerciseLogs(sessionId: Long): Flow<List<WorkoutExerciseLogEntity>>

    @Query("SELECT * FROM workout_exercise_logs WHERE sessionId = :sessionId ORDER BY orderIndex ASC, id ASC")
    suspend fun getExerciseLogsOnce(sessionId: Long): List<WorkoutExerciseLogEntity>

    @Query("SELECT * FROM workout_exercise_logs WHERE date = :date ORDER BY orderIndex ASC, id ASC")
    suspend fun getExerciseLogsByDate(date: String): List<WorkoutExerciseLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseLog(log: WorkoutExerciseLogEntity): Long

    @Delete
    suspend fun deleteExerciseLog(log: WorkoutExerciseLogEntity)

    @Query("UPDATE workout_exercise_logs SET notes = :notes, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateExerciseNotes(id: Long, notes: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM workout_set_logs WHERE date = :date ORDER BY exerciseLogId ASC, setNumber ASC")
    fun observeSetLogsByDate(date: String): Flow<List<WorkoutSetLogEntity>>

    @Query("SELECT * FROM workout_set_logs WHERE exerciseLogId = :exerciseLogId ORDER BY setNumber ASC")
    suspend fun getSetLogsForExerciseOnce(exerciseLogId: Long): List<WorkoutSetLogEntity>

    @Query("SELECT * FROM workout_set_logs WHERE date = :date ORDER BY exerciseLogId ASC, setNumber ASC")
    suspend fun getSetLogsByDateOnce(date: String): List<WorkoutSetLogEntity>

    @Query("SELECT * FROM workout_set_logs WHERE exerciseName = :name AND isCompleted = 1 AND date < :beforeDate ORDER BY date DESC, setNumber ASC")
    suspend fun getPreviousCompletedSets(name: String, beforeDate: String): List<WorkoutSetLogEntity>

    @Query("SELECT * FROM workout_set_logs WHERE exerciseName = :name AND isCompleted = 1 ORDER BY date ASC, setNumber ASC")
    suspend fun getCompletedSetsForExerciseHistory(name: String): List<WorkoutSetLogEntity>

    @Query("SELECT * FROM workout_set_logs WHERE isCompleted = 1 ORDER BY date ASC")
    fun observeAllCompletedSets(): Flow<List<WorkoutSetLogEntity>>

    @Query("SELECT DISTINCT exerciseName FROM workout_set_logs WHERE isCompleted = 1 ORDER BY exerciseName ASC")
    fun observeLoggedExerciseNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetLog(setLog: WorkoutSetLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(sets: List<WorkoutSetLogEntity>)

    @Delete
    suspend fun deleteSetLog(setLog: WorkoutSetLogEntity)

    @Query("DELETE FROM workout_set_logs WHERE exerciseLogId = :exerciseLogId")
    suspend fun deleteSetsForExerciseLog(exerciseLogId: Long)

    @Query("SELECT * FROM personal_records ORDER BY achievedDate DESC, exerciseName ASC")
    fun observePersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records WHERE exerciseName = :name LIMIT 1")
    suspend fun getPersonalRecord(name: String): PersonalRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecord(pr: PersonalRecordEntity)
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM food_catalog ORDER BY isFavorite DESC, name ASC")
    fun observeFoodCatalog(): Flow<List<FoodCatalogItemEntity>>

    @Query("SELECT COUNT(*) FROM food_catalog")
    suspend fun countFoodCatalog(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodCatalogItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFood(food: FoodCatalogItemEntity): Long

    @Delete
    suspend fun deleteFood(food: FoodCatalogItemEntity)

    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY id ASC")
    fun observeMealsByDate(date: String): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY id ASC")
    suspend fun getMealsByDateOnce(date: String): List<MealEntryEntity>

    @Query("SELECT * FROM meal_entries ORDER BY date DESC, id DESC")
    suspend fun getAllMealsOnce(): List<MealEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeal(meal: MealEntryEntity): Long

    @Delete
    suspend fun deleteMeal(meal: MealEntryEntity)
}

@Dao
interface MetricsDao {
    @Query("SELECT * FROM daily_metrics WHERE date = :date LIMIT 1")
    fun observeMetricsByDate(date: String): Flow<DailyMetricsEntity?>

    @Query("SELECT * FROM daily_metrics WHERE date = :date LIMIT 1")
    suspend fun getMetricsByDateOnce(date: String): DailyMetricsEntity?

    @Query("SELECT * FROM daily_metrics ORDER BY date DESC LIMIT 60")
    fun observeRecentMetrics(): Flow<List<DailyMetricsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMetrics(metrics: DailyMetricsEntity)

    @Query("SELECT * FROM activity_logs WHERE date = :date ORDER BY id DESC")
    fun observeActivityLogs(date: String): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity): Long

    @Delete
    suspend fun deleteActivityLog(log: ActivityLogEntity)

    @Query("SELECT * FROM body_measurements ORDER BY date DESC, id DESC")
    fun observeBodyMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY date DESC, id DESC")
    suspend fun getAllBodyMeasurementsOnce(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMeasurement(measurement: BodyMeasurementEntity): Long

    @Delete
    suspend fun deleteBodyMeasurement(measurement: BodyMeasurementEntity)
}
