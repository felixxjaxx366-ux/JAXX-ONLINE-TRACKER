package com.jaxx.onlinetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaxx.onlinetracker.data.model.ActivityEventWithContact
import com.jaxx.onlinetracker.data.model.ContactEntity
import com.jaxx.onlinetracker.data.model.EventSource
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import com.jaxx.onlinetracker.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val query: String = "",
    val selectedContactId: Long? = null,
    val selectedSource: EventSource? = null,
    val contacts: List<ContactEntity> = emptyList(),
    val groupedEvents: Map<String, List<ActivityEventWithContact>> = emptyMap(),
    val totalMatching: Int = 0
)

class HistoryViewModel(private val repository: TrackerRepository) : ViewModel() {

    private val queryState = MutableStateFlow("")
    private val contactFilterState = MutableStateFlow<Long?>(null)
    private val sourceFilterState = MutableStateFlow<EventSource?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.allEvents,
        repository.contacts,
        queryState,
        contactFilterState,
        sourceFilterState
    ) { events, contacts, query, contactId, source ->
        val normalized = query.trim().lowercase()
        val filtered = events.filter { item ->
            val matchContact = contactId == null || item.event.contactId == contactId
            val matchSource = source == null || item.event.source == source
            val matchQuery = normalized.isEmpty() ||
                item.contactName.lowercase().contains(normalized) ||
                item.event.note.lowercase().contains(normalized) ||
                item.event.statusRecorded.labelPt.lowercase().contains(normalized)
            matchContact && matchSource && matchQuery
        }
        val grouped = filtered.groupBy { DateTimeUtils.formatDateHeader(it.event.occurredAt) }
        HistoryUiState(
            query = query,
            selectedContactId = contactId,
            selectedSource = source,
            contacts = contacts,
            groupedEvents = grouped,
            totalMatching = filtered.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun setQuery(value: String) {
        queryState.value = value
    }

    fun setContactFilter(contactId: Long?) {
        contactFilterState.value = contactId
    }

    fun setSourceFilter(source: EventSource?) {
        sourceFilterState.value = source
    }

    fun deleteEvent(eventId: Long) {
        viewModelScope.launch {
            repository.deleteEvent(eventId)
        }
    }
}
