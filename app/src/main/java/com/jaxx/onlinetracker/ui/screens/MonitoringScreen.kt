package com.jaxx.onlinetracker.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaxx.onlinetracker.data.model.ContactStatus
import com.jaxx.onlinetracker.ui.components.StatusText
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxSurface
import com.jaxx.onlinetracker.ui.theme.JaxxWarningAmber
import com.jaxx.onlinetracker.ui.viewmodel.MonitoringViewModel

@Composable
fun MonitoringScreen(viewModel: MonitoringViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var noteText by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshListenerStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Monitorização", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Regista exclusivamente eventos legitimamente observáveis. Não simula estados online nem acede a APIs privadas do WhatsApp.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = JaxxSurface,
                border = BorderStroke(1.dp, JaxxHairline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Acesso a notificações do sistema", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.listenerEnabled) {
                            "Autorizado — apenas data/hora de notificações dos pacotes permitidos serão registadas. O texto privado das mensagens é descartado."
                        } else {
                            "Não autorizado — sem esta permissão, o estado dos contactos permanece Desconhecido até um registo manual."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                    ) {
                        Text(if (state.listenerEnabled) "Gerir permissão" else "Abrir definições de acesso")
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = JaxxSurface,
                border = BorderStroke(1.dp, JaxxHairline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Limitações técnicas do WhatsApp",
                        style = MaterialTheme.typography.titleMedium.copy(color = JaxxWarningAmber)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "O WhatsApp não disponibiliza uma API pública para leitura de estado online ou visto por último. Esta aplicação respeita integralmente as configurações de privacidade e não utiliza métodos não oficiais.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        state.statusMessage?.let { msg ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(msg, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { viewModel.clearMessage() }) { Text("Fechar") }
                }
            }
        }

        item {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Nota para registo manual verificado (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        if (state.trackedContacts.isEmpty()) {
            item {
                Text(
                    "Nenhum contacto com acompanhamento ativo. Ative o acompanhamento no ecrã Contactos.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else {
            items(state.trackedContacts, key = { it.id }) { contact ->
                Surface(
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
                            Text(contact.displayName, style = MaterialTheme.typography.titleMedium)
                            StatusText(status = contact.currentStatus)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.recordManualEvent(
                                        contact,
                                        ContactStatus.OBSERVED_ACTIVITY,
                                        noteText
                                    )
                                    noteText = ""
                                }
                            ) {
                                Text("Registar atividade")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.recordManualEvent(
                                        contact,
                                        ContactStatus.UNKNOWN,
                                        noteText.ifBlank { "Estado marcado como desconhecido" }
                                    )
                                    noteText = ""
                                }
                            ) {
                                Text("Desconhecido")
                            }
                        }
                    }
                }
            }
        }
    }
}
