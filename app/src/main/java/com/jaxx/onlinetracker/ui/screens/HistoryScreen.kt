package com.jaxx.onlinetracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaxx.onlinetracker.data.model.EventSource
import com.jaxx.onlinetracker.ui.components.StatusText
import com.jaxx.onlinetracker.ui.theme.JaxxErrorRed
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxSurface
import com.jaxx.onlinetracker.ui.theme.JaxxTextMuted
import com.jaxx.onlinetracker.ui.viewmodel.HistoryViewModel
import com.jaxx.onlinetracker.util.DateTimeUtils

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Histórico", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.setQuery(it) },
                label = { Text("Pesquisar contacto ou nota") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedSource == null,
                    onClick = { viewModel.setSourceFilter(null) },
                    label = { Text("Todas origens") }
                )
                EventSource.entries.forEach { source ->
                    FilterChip(
                        selected = state.selectedSource == source,
                        onClick = {
                            viewModel.setSourceFilter(if (state.selectedSource == source) null else source)
                        },
                        label = { Text(source.labelPt) }
                    )
                }
            }
            if (state.contacts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.selectedContactId == null,
                        onClick = { viewModel.setContactFilter(null) },
                        label = { Text("Todos contactos") }
                    )
                    state.contacts.forEach { contact ->
                        FilterChip(
                            selected = state.selectedContactId == contact.id,
                            onClick = {
                                viewModel.setContactFilter(
                                    if (state.selectedContactId == contact.id) null else contact.id
                                )
                            },
                            label = { Text(contact.displayName) }
                        )
                    }
                }
            }
        }

        if (state.groupedEvents.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Text(
                        text = "Nenhum registo encontrado para os filtros selecionados.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            state.groupedEvents.forEach { (dateHeader, itemsForDay) ->
                item(key = "header_$dateHeader") {
                    Text(
                        text = dateHeader,
                        style = MaterialTheme.typography.labelMedium.copy(color = JaxxTextMuted),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(itemsForDay, key = { it.event.id }) { item ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.contactName, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${DateTimeUtils.formatTime(item.event.occurredAt)} · ${item.event.source.labelPt}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (item.event.note.isNotBlank()) {
                                    Text(item.event.note, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                StatusText(status = item.event.statusRecorded)
                                TextButton(onClick = { viewModel.deleteEvent(item.event.id) }) {
                                    Text("Apagar", color = JaxxErrorRed)
                                }
                            }
                        }
                        HorizontalDivider(color = JaxxHairline)
                    }
                }
            }
        }
    }
}
