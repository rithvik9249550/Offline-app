package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.FloatingRestTimer
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsThemeSheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.AmbientAuraBackground
import com.example.ui.theme.BetterEverydayTheme
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.StatusGreen
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.BetterEverydayViewModel

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { (application as BetterEverydayApp).container }
    private val viewModel: BetterEverydayViewModel by viewModels {
        BetterEverydayViewModel.Factory(appContainer)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val tilt by viewModel.specularTilt.collectAsStateWithLifecycle()
            val restTimer by viewModel.restTimerState.collectAsStateWithLifecycle()
            val context = LocalContext.current

            // Dynamically keep system status/nav bar icons legible for Dark vs Light glass theme
            LaunchedEffect(state.settings.isDarkMode) {
                val style = if (state.settings.isDarkMode) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            // Gracefully request ACTIVITY_RECOGNITION if device has hardware step counter
            val activityPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) viewModel.startStepCounterIfPermitted()
            }
            LaunchedEffect(Unit) {
                if (appContainer.stepCounterManager.isAvailable) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACTIVITY_RECOGNITION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            viewModel.startStepCounterIfPermitted()
                        } else {
                            activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    } else {
                        viewModel.startStepCounterIfPermitted()
                    }
                }
            }

            // Back button returns secondary tabs to Today
            BackHandler(enabled = state.activeTab != AppTab.TODAY && !state.showSettingsSheet) {
                viewModel.selectTab(AppTab.TODAY)
            }

            BetterEverydayTheme(settings = state.settings, specularTilt = tilt) {
                AmbientAuraBackground(modifier = Modifier.fillMaxSize()) {
                    Crossfade(
                        targetState = state.activeTab,
                        label = "tab_crossfade",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            AppTab.TODAY -> TodayScreen(
                                state = state,
                                onStartWorkout = { viewModel.startTodayWorkoutAndOpenTab() },
                                onOpenSettings = { viewModel.openSettingsSheet() },
                                onSelectTab = { viewModel.selectTab(it) },
                                onAddWater = { viewModel.addWater(it) },
                                onUpdateSteps = { steps -> viewModel.updateDailyMetrics { it.copy(steps = steps) } },
                                onUpdateSleep = { hrs -> viewModel.updateDailyMetrics { it.copy(sleepHours = hrs) } }
                            )

                            AppTab.WORKOUT -> WorkoutScreen(
                                state = state,
                                onSwitchDay = { viewModel.switchTodaySplitDay(it) },
                                onUpdateSet = { s, w, r, c -> viewModel.updateSet(s, w, r, c) },
                                onAddSet = { viewModel.addSet(it) },
                                onRemoveSet = { viewModel.removeSet(it) },
                                onAddExerciseToday = { n, m, e, sets -> viewModel.addExerciseToToday(n, m, e, sets) },
                                onRemoveExerciseToday = { viewModel.removeExerciseFromToday(it) },
                                onUpdateNotes = { id, notes -> viewModel.updateExerciseNotes(id, notes) },
                                onCopyPrevious = { viewModel.copyPreviousWorkout() },
                                onFinishWorkout = { viewModel.finishTodayWorkout() },
                                onStartRestTimer = { viewModel.startRestTimer(it) },
                                onUpdateRecovery = { viewModel.updateDailyMetrics(it) },
                                onAddSplitExercise = { d, n, m, s, e -> viewModel.addSplitExercise(d, n, m, s, e) },
                                onDeleteSplitExercise = { viewModel.deleteSplitExercise(it) },
                                onUpdateSplitSets = { ex, s -> viewModel.updateSplitExerciseSets(ex, s) }
                            )

                            AppTab.CALENDAR -> CalendarScreen(
                                state = state,
                                onPrevMonth = { viewModel.navigateMonth(-1) },
                                onNextMonth = { viewModel.navigateMonth(1) },
                                onSelectDate = { viewModel.selectCalendarDate(it) },
                                onDismissDetail = { viewModel.dismissCalendarDetail() }
                            )

                            AppTab.PROGRESS -> ProgressScreen(
                                state = state,
                                onSelectChartExercise = { viewModel.selectChartExercise(it) },
                                onAddBodyMeasurement = { viewModel.addBodyMeasurement(it) },
                                onDeleteBodyMeasurement = { viewModel.deleteBodyMeasurement(it) },
                                onExportJson = { viewModel.exportJson(context) },
                                onExportCsv = { viewModel.exportCsv(context) },
                                onOpenSettings = { viewModel.openSettingsSheet() }
                            )

                            AppTab.NUTRITION -> NutritionScreen(
                                state = state,
                                onLogMeal = { mealType, food, g -> viewModel.logMeal(mealType, food, g) },
                                onAddCustomFood = { n, s, cal, p, c, f, fib, logNow ->
                                    viewModel.addCustomFoodAndOptionalLog(n, s, cal, p, c, f, fib, logNow)
                                },
                                onToggleFavorite = { viewModel.toggleFoodFavorite(it) },
                                onDeleteMeal = { viewModel.deleteMeal(it) },
                                onAddWater = { viewModel.addWater(it) },
                                onAddActivity = { n, d, k -> viewModel.addActivityLog(n, d, k) },
                                onDeleteActivity = { viewModel.deleteActivityLog(it) }
                            )
                        }
                    }

                    // Floating Rest Timer pill elevated cleanly above bottom nav
                    FloatingRestTimer(
                        state = restTimer,
                        onTogglePause = { viewModel.toggleRestTimerPause() },
                        onReset = { viewModel.resetRestTimer() },
                        onAdjust = { viewModel.adjustRestTimer(it) },
                        onStartPreset = { viewModel.startRestTimer(it) },
                        onDismiss = { viewModel.dismissRestTimer() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 92.dp)
                    )

                    // Floating Glass Bottom Navigation Bar
                    FloatingGlassNavBar(
                        activeTab = state.activeTab,
                        onSelectTab = { viewModel.selectTab(it) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    // Floating PR / Action Toast Pill
                    GlassToastBanner(
                        message = state.prToastMessage,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 12.dp, start = 20.dp, end = 20.dp)
                    )

                    // Theme Customizer & Settings Sheet
                    if (state.showSettingsSheet) {
                        SettingsThemeSheet(
                            settings = state.settings,
                            hasHardwareGyro = appContainer.gyroSensorManager.isAvailable,
                            onUpdateSettings = { viewModel.updateSettings(it) },
                            onExportJson = { viewModel.exportJson(context) },
                            onExportCsv = { viewModel.exportCsv(context) },
                            onDismiss = { viewModel.closeSettingsSheet() }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appContainer.gyroSensorManager.start()
    }

    override fun onPause() {
        super.onPause()
        appContainer.gyroSensorManager.stop()
        appContainer.stepCounterManager.stop()
    }
}

@Composable
private fun GlassToastBanner(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        LiquidGlassCard(
            cornerRadius = 50.dp,
            tintColor = StatusGreen,
            opacityBoost = 0.16f,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.EmojiEvents, null, tint = StatusGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
