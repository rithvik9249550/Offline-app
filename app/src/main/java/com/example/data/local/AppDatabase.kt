package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SplitDayEntity::class,
        SplitExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutExerciseLogEntity::class,
        WorkoutSetLogEntity::class,
        FoodCatalogItemEntity::class,
        MealEntryEntity::class,
        DailyMetricsEntity::class,
        ActivityLogEntity::class,
        BodyMeasurementEntity::class,
        PersonalRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun splitDao(): SplitDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun metricsDao(): MetricsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "better_everyday.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
