package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "split_days")
data class SplitDayEntity(
    @PrimaryKey val dayNumber: Int, // 1..7
    val title: String,
    val muscleGroup: String,
    val isRestDay: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "split_exercises",
    foreignKeys = [
        ForeignKey(
            entity = SplitDayEntity::class,
            parentColumns = ["dayNumber"],
            childColumns = ["dayNumber"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("dayNumber")]
)
data class SplitExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayNumber: Int,
    val name: String,
    val muscleGroup: String,
    val defaultSets: Int = 3,
    val equipmentType: String = "WEIGHTED", // WEIGHTED, BODYWEIGHT, ASSISTED, UNILATERAL
    val orderIndex: Int = 0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workout_sessions",
    indices = [Index(value = ["date"], unique = true)]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // ISO YYYY-MM-DD
    val dayNumber: Int,
    val titleSnapshot: String,
    val muscleGroupSnapshot: String,
    val isRestDay: Boolean = false,
    val status: String = "PLANNED", // PLANNED, IN_PROGRESS, COMPLETED, PARTIAL, MISSED, REST
    val durationMinutes: Int = 0,
    val startedAt: Long = 0L,
    val finishedAt: Long = 0L,
    val totalSets: Int = 0,
    val completedSets: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val estimatedCaloriesBurned: Int = 0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workout_exercise_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("date"), Index("exerciseName")]
)
data class WorkoutExerciseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val date: String,
    val exerciseName: String,
    val muscleGroup: String,
    val equipmentType: String = "WEIGHTED",
    val orderIndex: Int = 0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workout_set_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutExerciseLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseLogId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("exerciseLogId"), Index("date"), Index("exerciseName")]
)
data class WorkoutSetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseLogId: Long,
    val date: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val prevWeightKg: Double? = null,
    val prevReps: Int? = null,
    val isCompleted: Boolean = false,
    val isPr: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_catalog")
data class FoodCatalogItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val servingGrams: Int = 100,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "meal_entries",
    indices = [Index("date")]
)
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mealType: String, // Breakfast, Lunch, Evening Snacks, Dinner, Extra
    val foodName: String,
    val servingGrams: Double,
    val calories: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val isFavorite: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_metrics",
    indices = [Index(value = ["date"], unique = true)]
)
data class DailyMetricsEntity(
    @PrimaryKey val date: String,
    val waterMl: Int = 0,
    val steps: Int = 0,
    val activeMinutes: Int = 0,
    val sleepHours: Double = 0.0,
    val manualBurnKcal: Int = 0,
    val fatigueScore: Int = 3, // 1..5
    val sorenessScore: Int = 2, // 1..5
    val restingHr: Int = 0,
    val hrvMs: Int = 0,
    val recoveryNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "activity_logs",
    indices = [Index("date")]
)
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val name: String,
    val durationMinutes: Int,
    val estimatedCalories: Int,
    val source: String = "Manual Estimate",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "body_measurements",
    indices = [Index("date")]
)
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weightKg: Double = 0.0,
    val bodyFatPct: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val armsCm: Double? = null,
    val forearmsCm: Double? = null,
    val shouldersCm: Double? = null,
    val thighsCm: Double? = null,
    val calvesCm: Double? = null,
    val photoUri: String? = null,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "personal_records",
    indices = [Index(value = ["exerciseName"], unique = true)]
)
data class PersonalRecordEntity(
    @PrimaryKey val exerciseName: String,
    val bestWeightKg: Double,
    val bestReps: Int,
    val bestVolumeKg: Double,
    val estimated1Rm: Double,
    val achievedDate: String,
    val updatedAt: Long = System.currentTimeMillis()
)
