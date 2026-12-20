package com.jaxx.onlinetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaxx.onlinetracker.data.model.ActivityEventWithContact
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import com.jaxx.onlinetracker.ui.components.ChartBarPoint
import com.jaxx.onlinetracker.util.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val totalContacts: Int = 0,
    val trackedContacts: Int = 0,
    val totalEvents: Int = 0,
    val recentEvents: List<ActivityEventWithContact> = emptyList(),
    val dailyActivity: List<ChartBarPoint> = emptyList()
)

class DashboardViewModel(repository: TrackerRepository) : ViewModel() {

    private val sevenDaysAgoMillis = DateTimeUtils.startOfDaysAgo(6)

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.totalContactsCount,
        repository.trackedContactsCount,
        repository.totalEventsCount,
        repository.observeRecentEvents(limit = 6),
        repository.observeDailyCounts(sevenDaysAgoMillis)
    ) { totalContacts, trackedContacts, totalEvents, recent, dailyCounts ->
        val countMap = dailyCounts.associate { it.dayKey to it.eventCount }
        val chartPoints = (6 downTo 0).map { daysAgo ->
            ChartBarPoint(
                label = DateTimeUtils.formatShortDayLabel(daysAgo),
                value = countMap[DateTimeUtils.dayKeyDaysAgo(daysAgo)] ?: 0
            )
        }
        DashboardUiState(
            totalContacts = totalContacts,
            trackedContacts = trackedContacts,
            totalEvents = totalEvents,
            recentEvents = recent,
            dailyActivity = chartPoints
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )
}
