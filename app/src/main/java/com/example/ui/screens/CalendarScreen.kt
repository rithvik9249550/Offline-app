package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.DateUtils
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGrey
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: MainUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (String) -> Unit,
    onDismissDetail: () -> Unit
) {
    val cfg = LocalLiquidGlass.current
    val cells = DateUtils.buildMonthGrid(state.calendarYear, state.calendarMonth)
    val sessionsByDate = state.allSessions.associateBy { it.date }
    val monthTitle = DateUtils.formatMonthYear(state.calendarYear, state.calendarMonth)
    val (startIso, endIso) = DateUtils.monthStartEnd(state.calendarYear, state.calendarMonth)
    val monthSessions = state.allSessions.filter { it.date in startIso..endIso }

    val completedCount = monthSessions.count { it.status == "COMPLETED" }
    val partialCount = monthSessions.count { it.status == "PARTIAL" }
    val totalMonthVol = monthSessions.sumOf { it.totalVolumeKg }.roundToInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("HISTORY", style = MaterialTheme.typography.labelMedium, color = cfg.accentPrimary)
                Text(
                    text = "Calendar",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Monthly stats summary
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, contentPadding = PaddingValues(12.dp)) {
                    Column {
                        Text("$completedCount", style = MaterialTheme.typography.headlineMedium, color = StatusGreen)
                        Text("Completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                LiquidGlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, contentPadding = PaddingValues(12.dp)) {
                    Column {
                        Text("$partialCount", style = MaterialTheme.typography.headlineMedium, color = StatusYellow)
                        Text("Partial", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                LiquidGlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, contentPadding = PaddingValues(12.dp)) {
                    Column {
                        Text("${totalMonthVol}", style = MaterialTheme.typography.headlineMedium, color = cfg.accentPrimary)
                        Text("Volume kg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Monthly Grid Glass Card
        item {
            LiquidGlassCard(cornerRadius = 26.dp, contentPadding = PaddingValues(14.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("calendar_prev_month")) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month")
                        }
                        Text(monthTitle, style = MaterialTheme.typography.titleLarge)
                        IconButton(onClick = onNextMonth, modifier = Modifier.testTag("calendar_next_month")) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month")
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    val rows = cells.chunked(7)
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { iso ->
                                if (iso == null) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val s = sessionsByDate[iso]
                                    val isToday = iso == state.todayIso
                                    val isPast = iso < state.todayIso
                                    val dayOfWeek = DateUtils.dayOfWeekIndex1To7(iso)
                                    val dotColor = when {
                                        s?.status == "COMPLETED" -> StatusGreen
                                        s?.status == "PARTIAL" || s?.status == "IN_PROGRESS" -> StatusYellow
                                        s?.status == "REST" -> StatusBlue
                                        s?.status == "MISSED" -> StatusRed
                                        isPast && dayOfWeek != 7 && s != null && s.completedSets == 0 -> StatusRed
                                        dayOfWeek == 7 -> StatusBlue.copy(alpha = 0.5f)
                                        else -> StatusGrey.copy(alpha = 0.4f)
                                    }
                                    val dayNum = iso.takeLast(2).toIntOrNull() ?: 1
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(1.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    isToday -> cfg.accentPrimary.copy(alpha = 0.22f)
                                                    s != null && s.status == "COMPLETED" -> StatusGreen.copy(alpha = 0.14f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isToday) 1.2.dp else 0.dp,
                                                color = if (isToday) cfg.accentPrimary else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectDate(iso) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isToday) cfg.accentPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot("Done", StatusGreen)
                        LegendDot("Partial", StatusYellow)
                        LegendDot("Missed", StatusRed)
                        LegendDot("Rest", StatusBlue)
                        LegendDot("None", StatusGrey)
                    }
                }
            }
        }

        // Recent History List
        item {
            Text(
                text = "Recent Sessions",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        val recent = state.allSessions.take(10)
        if (recent.isEmpty()) {
            item {
                LiquidGlassCard(cornerRadius = 20.dp) {
                    Text(
                        "No workout logs recorded yet. Complete sets in the Workout tab to populate your history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(recent, key = { it.id }) { s ->
                val statusColor = when (s.status) {
                    "COMPLETED" -> StatusGreen
                    "PARTIAL", "IN_PROGRESS" -> StatusYellow
                    "REST" -> StatusBlue
                    "MISSED" -> StatusRed
                    else -> StatusGrey
                }
                LiquidGlassCard(
                    cornerRadius = 20.dp,
                    onClick = { onSelectDate(s.date) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Day ${s.dayNumber} • ${s.titleSnapshot}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${DateUtils.formatDisplayDate(s.date)} • ${s.completedSets}/${s.totalSets} sets",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${s.totalVolumeKg.roundToInt()} kg",
                            style = MaterialTheme.typography.labelLarge,
                            color = cfg.accentPrimary
                        )
                    }
                }
            }
        }
    }

    // Glass bottom sheet for tapped calendar date
    val selectedDate = state.selectedCalendarDate
    val detail = state.calendarDayDetail
    if (selectedDate != null && detail != null) {
        ModalBottomSheet(onDismissRequest = onDismissDetail) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = DateUtils.formatWeekday(selectedDate).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = cfg.accentPrimary
                )
                Text(
                    text = DateUtils.formatDisplayDate(selectedDate),
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(10.dp))

                val s = detail.session
                if (s == null) {
                    Text(
                        "No workout logged on this date.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Day ${s.dayNumber} — ${s.titleSnapshot} (${s.status})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatTile("Sets", "${s.completedSets}/${s.totalSets}", Modifier.weight(1f))
                        MiniStatTile("Volume", "${s.totalVolumeKg.roundToInt()} kg", Modifier.weight(1f))
                        MiniStatTile("Duration", "${s.durationMinutes}m", Modifier.weight(1f))
                        MiniStatTile("Burn", "~${s.estimatedCaloriesBurned}", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(detail.exercises, key = { it.first.id }) { (ex, sets) ->
                            val doneSets = sets.filter { it.isCompleted }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(ex.exerciseName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${doneSets.size}/${sets.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (doneSets.size == sets.size && sets.isNotEmpty()) StatusGreen else StatusYellow
                                    )
                                }
                                if (sets.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    sets.forEach { set ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "Set ${set.setNumber}: ${formatCleanNumber(set.weightKg)} kg × ${set.reps} reps",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (set.isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (set.isPr) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(Icons.Filled.EmojiEvents, "PR", tint = StatusYellow, modifier = Modifier.size(14.dp))
                                            }
                                            if (!set.isCompleted) {
                                                Spacer(Modifier.width(6.dp))
                                                Text("(skipped)", style = MaterialTheme.typography.labelSmall, color = StatusRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
