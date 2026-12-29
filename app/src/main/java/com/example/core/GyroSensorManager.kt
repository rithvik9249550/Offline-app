package com.example.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

@Immutable
data class SpecularTilt(
    val x: Float = 0f, // -1f .. 1f
    val y: Float = 0f, // -1f .. 1f
    val hasHardwareGyro: Boolean = false
)

class GyroSensorManager(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gyroSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _tilt = MutableStateFlow(SpecularTilt(hasHardwareGyro = gyroSensor != null))
    val tilt: StateFlow<SpecularTilt> = _tilt.asStateFlow()

    private var filteredX = 0f
    private var filteredY = 0f
    private var lastTimestampNs = 0L
    private var isListening = false

    val isAvailable: Boolean get() = gyroSensor != null

    fun start() {
        if (isListening || gyroSensor == null || sensorManager == null) return
        lastTimestampNs = 0L
        sensorManager.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_GAME)
        isListening = true
    }

    fun stop() {
        if (!isListening || sensorManager == null) return
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_GYROSCOPE) return
        val dt = if (lastTimestampNs == 0L) 0.016f else ((event.timestamp - lastTimestampNs) * 1e-9f).coerceIn(0f, 0.1f)
        lastTimestampNs = event.timestamp

        // Integrate pitch (x) and roll (y) with gentle auto-center damping
        val wx = event.values[0]
        val wy = event.values[1]
        filteredX = (filteredX * 0.96f + wy * dt * 1.4f).coerceIn(-1f, 1f)
        filteredY = (filteredY * 0.96f + wx * dt * 1.4f).coerceIn(-1f, 1f)

        val current = _tilt.value
        if (abs(current.x - filteredX) > 0.008f || abs(current.y - filteredY) > 0.008f) {
            _tilt.value = SpecularTilt(x = filteredX, y = filteredY, hasHardwareGyro = true)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
