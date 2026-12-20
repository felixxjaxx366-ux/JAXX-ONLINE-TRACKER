package com.jaxx.onlinetracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaxx.onlinetracker.data.model.AppPreferencesEntity
import com.jaxx.onlinetracker.data.model.ContactEntity
import com.jaxx.onlinetracker.data.model.ContactStatus
import com.jaxx.onlinetracker.data.model.EventSource
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import com.jaxx.onlinetracker.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MonitoringUiState(
    val trackedContacts: List<ContactEntity> = emptyList(),
    val preferences: AppPreferencesEntity = AppPreferencesEntity(),
    val listenerEnabled: Boolean = false,
    val statusMessage: String? = null
)

class MonitoringViewModel(
    private val app: Application,
    private val repository: TrackerRepository
) : ViewModel() {

    private val listenerEnabledState = MutableStateFlow(NotificationHelper.isListenerEnabled(app))
    private val messageState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MonitoringUiState> = combine(
        repository.trackedContacts,
        repository.preferences,
        listenerEnabledState,
        messageState
    ) { contacts, prefs, listenerActive, msg ->
        MonitoringUiState(
            trackedContacts = contacts,
            preferences = prefs,
            listenerEnabled = listenerActive,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MonitoringUiState(listenerEnabled = NotificationHelper.isListenerEnabled(app))
    )

    fun refreshListenerStatus() {
        val enabled = NotificationHelper.isListenerEnabled(app)
        listenerEnabledState.value = enabled
        viewModelScope.launch {
            val current = repository.getPreferencesOnce()
            if (current.notificationListenerAuthorized != enabled) {
                repository.savePreferences(current.copy(notificationListenerAuthorized = enabled))
            }
        }
    }

    fun recordManualEvent(contact: ContactEntity, status: ContactStatus, note: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.recordObservedEvent(
                contactId = contact.id,
                status = status,
                source = EventSource.MANUAL_ENTRY,
                sourcePackage = app.packageName,
                note = note.ifBlank { "Observação manual verificada pelo utilizador" },
                occurredAt = now
            )
            val prefs = repository.getPreferencesOnce()
            if (contact.alertsEnabled) {
                NotificationHelper.showObservedEventNotification(
                    context = app,
                    prefs = prefs,
                    contactName = contact.displayName,
                    sourceLabel = EventSource.MANUAL_ENTRY.labelPt,
                    occurredAtMillis = now
                )
            }
            messageState.value = "Evento real registado para ${contact.displayName}."
        }
    }

    fun clearMessage() {
        messageState.value = null
    }
}
