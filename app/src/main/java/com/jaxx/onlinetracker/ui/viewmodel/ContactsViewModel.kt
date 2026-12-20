package com.jaxx.onlinetracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaxx.onlinetracker.data.model.ActivityEventWithContact
import com.jaxx.onlinetracker.data.model.ContactEntity
import com.jaxx.onlinetracker.data.repository.TrackerRepository
import com.jaxx.onlinetracker.util.ContactsImporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ContactsUiState(
    val contacts: List<ContactEntity> = emptyList(),
    val selectedContact: ContactEntity? = null,
    val selectedContactEvents: List<ActivityEventWithContact> = emptyList(),
    val feedbackMessage: String? = null,
    val isImporting: Boolean = false
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ContactsViewModel(
    private val app: Application,
    private val repository: TrackerRepository
) : ViewModel() {

    private val selectedId = MutableStateFlow<Long?>(null)
    private val feedback = MutableStateFlow<String?>(null)
    private val importing = MutableStateFlow(false)

    private val selectedEvents = selectedId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeEventsForContact(id)
    }

    val uiState: StateFlow<ContactsUiState> = combine(
        repository.contacts,
        selectedId,
        selectedEvents,
        feedback,
        importing
    ) { contacts, selId, selEvents, msg, isImp ->
        ContactsUiState(
            contacts = contacts,
            selectedContact = contacts.firstOrNull { it.id == selId },
            selectedContactEvents = selEvents,
            feedbackMessage = msg,
            isImporting = isImp
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ContactsUiState()
    )

    fun selectContact(contactId: Long?) {
        selectedId.value = contactId
    }

    fun clearFeedback() {
        feedback.value = null
    }

    fun addContact(name: String, phone: String, alias: String, notes: String) {
        viewModelScope.launch {
            runCatching {
                repository.addContact(name, phone, alias, notes)
            }.onSuccess {
                feedback.value = "Contacto adicionado localmente."
            }.onFailure { err ->
                feedback.value = err.message ?: "Não foi possível adicionar o contacto."
            }
        }
    }

    fun importFromDevice() {
        viewModelScope.launch {
            importing.value = true
            runCatching {
                val deviceContacts = ContactsImporter.loadDeviceContacts(app)
                repository.importContacts(deviceContacts)
            }.onSuccess { count ->
                feedback.value = if (count > 0) {
                    "$count contacto(s) importado(s) para o Room."
                } else {
                    "Nenhum novo contacto encontrado para importar."
                }
            }.onFailure {
                feedback.value = "Erro ao ler contactos do dispositivo."
            }
            importing.value = false
        }
    }

    fun onImportPermissionDenied() {
        feedback.value = "Permissão de contactos negada. Pode adicionar contactos manualmente."
    }

    fun updateContactDetails(
        contact: ContactEntity,
        name: String,
        phone: String,
        alias: String,
        notes: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            feedback.value = "O nome do contacto não pode estar vazio."
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.updateContact(
                    contact.copy(
                        displayName = cleanName,
                        phoneNumber = phone.trim(),
                        matchAlias = alias.trim(),
                        notes = notes.trim()
                    )
                )
            }.onSuccess {
                feedback.value = "Contacto atualizado localmente."
            }.onFailure {
                feedback.value = "Erro ao atualizar o contacto."
            }
        }
    }

    fun toggleTracking(contact: ContactEntity) {
        viewModelScope.launch {
            repository.setContactTracking(contact.id, !contact.isTrackingEnabled)
        }
    }

    fun toggleAlerts(contact: ContactEntity) {
        viewModelScope.launch {
            repository.setContactAlerts(contact.id, !contact.alertsEnabled)
        }
    }

    fun removeContact(contact: ContactEntity) {
        viewModelScope.launch {
            if (selectedId.value == contact.id) {
                selectedId.value = null
            }
            repository.deleteContact(contact)
            feedback.value = "Contacto removido."
        }
    }
}
