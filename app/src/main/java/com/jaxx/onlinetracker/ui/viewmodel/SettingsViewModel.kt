package com.jaxx.onlinetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaxx.onlinetracker.data.model.AppPreferencesEntity
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: AppPreferencesEntity = AppPreferencesEntity(),
    val statusMessage: String? = null
)

class SettingsViewModel(private val repository: TrackerRepository) : ViewModel() {

    private val messageState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.preferences,
        messageState
    ) { prefs, msg ->
        SettingsUiState(preferences = prefs, statusMessage = msg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setLocalNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = repository.getPreferencesOnce()
            repository.savePreferences(current.copy(localNotificationsEnabled = enabled))
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = repository.getPreferencesOnce()
            repository.savePreferences(current.copy(quietHoursEnabled = enabled))
        }
    }

    fun updateQuietHours(startHour: Int, endHour: Int) {
        val safeStart = ((startHour % 24) + 24) % 24
        val safeEnd = ((endHour % 24) + 24) % 24
        viewModelScope.launch {
            val current = repository.getPreferencesOnce()
            repository.savePreferences(
                current.copy(quietStartHour = safeStart, quietEndHour = safeEnd)
            )
        }
    }

    fun updateAuthorizedPackages(csv: String) {
        val normalized = csv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(",")
        viewModelScope.launch {
            val current = repository.getPreferencesOnce()
            repository.savePreferences(current.copy(authorizedPackagesCsv = normalized))
            messageState.value = if (normalized.isEmpty()) {
                "Lista de pacotes autorizados limpa — notificações externas ignoradas."
            } else {
                "Pacotes autorizados atualizados."
            }
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            repository.wipeAllLocalData()
            messageState.value = "Todos os dados locais foram apagados."
        }
    }

    fun clearMessage() {
        messageState.value = null
    }
}
