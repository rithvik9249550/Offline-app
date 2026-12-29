package com.example.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StepCounterManager(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private var baselineSteps: Int = -1
    private var isListening = false

    private val _sessionSteps = MutableStateFlow(0)
    val sessionSteps: StateFlow<Int> = _sessionSteps.asStateFlow()

    val isAvailable: Boolean get() = stepSensor != null

    fun start() {
        if (isListening || stepSensor == null || sensorManager == null) return
        try {
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
            isListening = true
        } catch (_: SecurityException) {
            // Permission denied — gracefully stay manual-entry only
        }
    }

    fun stop() {
        if (!isListening || sensorManager == null) return
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val totalSinceBoot = event.values.firstOrNull()?.toInt() ?: return
        if (baselineSteps < 0) {
            baselineSteps = totalSinceBoot
        }
        val delta = (totalSinceBoot - baselineSteps).coerceAtLeast(0)
        _sessionSteps.value = delta
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
