package com.jaxx.onlinetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import com.jaxx.onlinetracker.ui.components.ChartBarPoint
import com.jaxx.onlinetracker.util.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val currentPeriodEvents: Int = 0,
    val previousPeriodEvents: Int = 0,
    val deltaCount: Int = 0,
    val totalObservedEvents: Int = 0,
    val peakHourLabel: String = "Sem registos",
    val weeklyBars: List<ChartBarPoint> = emptyList(),
    val hourlyBars: List<ChartBarPoint> = emptyList()
)

class StatsViewModel(repository: TrackerRepository) : ViewModel() {

    private val sevenDaysStart = DateTimeUtils.startOfDaysAgo(6)
    private val fourteenDaysStart = DateTimeUtils.startOfDaysAgo(13)

    val uiState: StateFlow<StatsUiState> = combine(
        repository.totalEventsCount,
        repository.observeEventCountInRange(sevenDaysStart, Long.MAX_VALUE),
        repository.observeEventCountInRange(fourteenDaysStart, sevenDaysStart),
        repository.observeDailyCounts(sevenDaysStart),
        repository.observeHourlyCounts(DateTimeUtils.startOfDaysAgo(29))
    ) { total, current7d, prev7d, dailyCounts, hourlyCounts ->
        val dayMap = dailyCounts.associate { it.dayKey to it.eventCount }
        val weekly = (6 downTo 0).map { daysAgo ->
            ChartBarPoint(
                label = DateTimeUtils.formatShortDayLabel(daysAgo),
                value = dayMap[DateTimeUtils.dayKeyDaysAgo(daysAgo)] ?: 0
            )
        }

        val hourMap = hourlyCounts.associate { it.hourOfDay to it.eventCount }
        val blocks = listOf(
            "00h" to (0..3).sumOf { hourMap[it] ?: 0 },
            "04h" to (4..7).sumOf { hourMap[it] ?: 0 },
            "08h" to (8..11).sumOf { hourMap[it] ?: 0 },
            "12h" to (12..15).sumOf { hourMap[it] ?: 0 },
            "16h" to (16..19).sumOf { hourMap[it] ?: 0 },
            "20h" to (20..23).sumOf { hourMap[it] ?: 0 }
        ).map { ChartBarPoint(it.first, it.second) }

        val peakEntry = hourlyCounts.maxByOrNull { it.eventCount }
        val peakLabel = if (peakEntry != null && peakEntry.eventCount > 0) {
            "%02d:00 (%d eventos)".format(peakEntry.hourOfDay, peakEntry.eventCount)
        } else {
            "Sem registos"
        }

        StatsUiState(
            currentPeriodEvents = current7d,
            previousPeriodEvents = prev7d,
            deltaCount = current7d - prev7d,
            totalObservedEvents = total,
            peakHourLabel = peakLabel,
            weeklyBars = weekly,
            hourlyBars = blocks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )
}
