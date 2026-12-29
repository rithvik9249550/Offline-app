package com.example.core

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RestTimerState(
    val isVisible: Boolean = false,
    val isRunning: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val finishedPulse: Boolean = false
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

class RestTimerManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null
    private var hapticsEnabled: Boolean = true

    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    fun setHapticsEnabled(enabled: Boolean) {
        hapticsEnabled = enabled
    }

    fun startTimer(seconds: Int) {
        timerJob?.cancel()
        val safeSec = seconds.coerceIn(5, 900)
        _state.value = RestTimerState(
            isVisible = true,
            isRunning = true,
            totalSeconds = safeSec,
            remainingSeconds = safeSec,
            finishedPulse = false
        )
        runLoop()
    }

    fun togglePause() {
        val current = _state.value
        if (!current.isVisible) return
        if (current.isRunning) {
            timerJob?.cancel()
            _state.value = current.copy(isRunning = false)
        } else {
            val restartSec = if (current.remainingSeconds <= 0) current.totalSeconds else current.remainingSeconds
            _state.value = current.copy(isRunning = true, remainingSeconds = restartSec, finishedPulse = false)
            runLoop()
        }
    }

    fun reset(seconds: Int = _state.value.totalSeconds) {
        timerJob?.cancel()
        val safe = seconds.coerceIn(5, 900)
        _state.value = _state.value.copy(
            isRunning = false,
            totalSeconds = safe,
            remainingSeconds = safe,
            finishedPulse = false
        )
    }

    fun adjustBy(deltaSeconds: Int) {
        val current = _state.value
        val nextRem = (current.remainingSeconds + deltaSeconds).coerceIn(0, 900)
        val nextTotal = maxOf(current.totalSeconds, nextRem).coerceAtLeast(10)
        _state.value = current.copy(totalSeconds = nextTotal, remainingSeconds = nextRem, finishedPulse = false)
    }

    fun dismiss() {
        timerJob?.cancel()
        _state.value = RestTimerState(isVisible = false, isRunning = false, totalSeconds = _state.value.totalSeconds, remainingSeconds = _state.value.totalSeconds)
    }

    fun vibrateLight() {
        if (!hapticsEnabled) return
        triggerVibration(35L, 120)
    }

    private fun runLoop() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (_state.value.isRunning && _state.value.remainingSeconds > 0) {
                delay(1000L)
                val next = (_state.value.remainingSeconds - 1).coerceAtLeast(0)
                if (next == 0) {
                    _state.value = _state.value.copy(isRunning = false, remainingSeconds = 0, finishedPulse = true)
                    if (hapticsEnabled) {
                        triggerFinishPattern()
                    }
                } else {
                    _state.value = _state.value.copy(remainingSeconds = next)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerVibration(durationMs: Long, amplitude: Int) {
        try {
            val vib = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerFinishPattern() {
        try {
            val vib = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 180, 100, 180, 100, 260), -1))
            } else {
                vib.vibrate(longArrayOf(0, 180, 100, 180, 100, 260), -1)
            }
        } catch (_: Exception) {
        }
    }
}
