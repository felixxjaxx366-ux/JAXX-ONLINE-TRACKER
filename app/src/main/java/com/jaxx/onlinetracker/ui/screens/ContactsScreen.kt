package com.jaxx.onlinetracker.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaxx.onlinetracker.data.model.ContactEntity
import com.jaxx.onlinetracker.ui.components.StatusText
import com.jaxx.onlinetracker.ui.theme.JaxxErrorRed
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxSurface
import com.jaxx.onlinetracker.ui.theme.JaxxTextMuted
import com.jaxx.onlinetracker.ui.viewmodel.ContactsViewModel
import com.jaxx.onlinetracker.util.DateTimeUtils

@Composable
fun ContactsScreen(viewModel: ContactsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var contactToEdit by remember { mutableStateOf<ContactEntity?>(null) }
    var contactToDelete by remember { mutableStateOf<ContactEntity?>(null) }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.importFromDevice()
        } else {
            viewModel.onImportPermissionDenied()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Contactos", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { showAddDialog = true }) {
                    Text("Adicionar")
                }
                OutlinedButton(
                    enabled = !state.isImporting,
                    onClick = { contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS) }
                ) {
                    Text(if (state.isImporting) "A importar..." else "Importar")
                }
            }
        }

        state.feedbackMessage?.let { msg ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.clearFeedback() }) { Text("Fechar") }
                    }
                }
            }
        }

        if (state.contacts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Nenhum contacto guardado.", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Adicione manualmente ou importe da agenda do dispositivo com autorização explícita.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            items(state.contacts, key = { it.id }) { contact ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectContact(contact.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.displayName, style = MaterialTheme.typography.titleMedium)
                                val meta = buildString {
                                    if (contact.phoneNumber.isNotBlank()) append(contact.phoneNumber)
                                    if (contact.phoneNumber.isNotBlank()) append(" · ")
                                    append(
                                        contact.lastObservedAt?.let {
                                            "Última obs. ${DateTimeUtils.formatDateTime(it)}"
                                        } ?: "Sem observações"
                                    )
                                }
                                Text(meta, style = MaterialTheme.typography.bodySmall)
                            }
                            StatusText(status = contact.currentStatus)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = JaxxHairline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Switch(
                                    checked = contact.isTrackingEnabled,
                                    onCheckedChange = { viewModel.toggleTracking(contact) }
                                )
                                Text(
                                    if (contact.isTrackingEnabled) "Acompanhamento ativo" else "Pausado",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = { contactToDelete = contact }) {
                                Text("Remover", color = JaxxErrorRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ContactFormDialog(
            title = "Adicionar contacto",
            initialName = "",
            initialPhone = "",
            initialAlias = "",
            initialNotes = "",
            onDismiss = { showAddDialog = false },
            onSave = { name, phone, alias, notes ->
                viewModel.addContact(name, phone, alias, notes)
                showAddDialog = false
            }
        )
    }

    contactToEdit?.let { editing ->
        ContactFormDialog(
            title = "Editar contacto",
            initialName = editing.displayName,
            initialPhone = editing.phoneNumber,
            initialAlias = editing.matchAlias,
            initialNotes = editing.notes,
            onDismiss = { contactToEdit = null },
            onSave = { name, phone, alias, notes ->
                viewModel.updateContactDetails(editing, name, phone, alias, notes)
                contactToEdit = null
            }
        )
    }

    state.selectedContact?.let { selected ->
        AlertDialog(
            onDismissRequest = { viewModel.selectContact(null) },
            title = { Text(selected.displayName) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Estado atual: ${selected.currentStatus.labelPt}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (selected.phoneNumber.isNotBlank()) {
                        Text("Telefone: ${selected.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected.matchAlias.isNotBlank()) {
                        Text("Alias de notificação: ${selected.matchAlias}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected.notes.isNotBlank()) {
                        Text("Notas: ${selected.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Alertas locais", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = selected.alertsEnabled,
                            onCheckedChange = { viewModel.toggleAlerts(selected) }
                        )
                    }
                    HorizontalDivider(color = JaxxHairline)
                    Text(
                        "Eventos registados (${state.selectedContactEvents.size})",
                        style = MaterialTheme.typography.labelMedium.copy(color = JaxxTextMuted)
                    )
                    if (state.selectedContactEvents.isEmpty()) {
                        Text("Sem eventos registados para este contacto.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        state.selectedContactEvents.take(10).forEach { ev ->
                            Text(
                                "${DateTimeUtils.formatDateTime(ev.event.occurredAt)} · ${ev.event.source.labelPt}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    contactToEdit = selected
                    viewModel.selectContact(null)
                }) {
                    Text("Editar")
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.selectContact(null) }) { Text("Fechar") }
            }
        )
    }

    contactToDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            title = { Text("Remover contacto") },
            text = { Text("Remover ${pending.displayName} e todo o histórico associado?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeContact(pending)
                    contactToDelete = null
                }) {
                    Text("Remover", color = JaxxErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { contactToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun ContactFormDialog(
    title: String,
    initialName: String,
    initialPhone: String,
    initialAlias: String,
    initialNotes: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var alias by remember(initialAlias) { mutableStateOf(initialAlias) }
    var notes by remember(initialNotes) { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome completo") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefone (opcional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text("Alias nas notificações (opcional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") }
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty(),
                onClick = { onSave(name, phone, alias, notes) }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
