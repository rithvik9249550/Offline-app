package com.example.core

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.ThemePreferences
import com.example.data.repository.FitnessRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val repository: FitnessRepository = FitnessRepository(database)
    val themePreferences: ThemePreferences = ThemePreferences(appContext)
    val gyroSensorManager: GyroSensorManager = GyroSensorManager(appContext)
    val stepCounterManager: StepCounterManager = StepCounterManager(appContext)
    val restTimerManager: RestTimerManager = RestTimerManager(appContext)
}
