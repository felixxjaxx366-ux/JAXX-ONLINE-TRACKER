package com.jaxx.onlinetracker.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.jaxx.onlinetracker.ui.theme.JaxxErrorRed
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxSurface
import com.jaxx.onlinetracker.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var packagesDraft by remember(state.preferences.authorizedPackagesCsv) {
        mutableStateOf(state.preferences.authorizedPackagesCsv)
    }
    var confirmWipe by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setLocalNotificationsEnabled(granted)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Definições", style = MaterialTheme.typography.headlineMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = JaxxSurface,
                border = BorderStroke(1.dp, JaxxHairline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Notificações locais", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alertas de atividade observada", style = MaterialTheme.typography.bodyMedium)
                            Text("Dispara apenas para eventos reais registados", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = state.preferences.localNotificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.setLocalNotificationsEnabled(enabled)
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Período de silêncio", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Silenciar entre ${state.preferences.quietStartHour}:00 e ${state.preferences.quietEndHour}:00",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = state.preferences.quietHoursEnabled,
                            onCheckedChange = { viewModel.setQuietHoursEnabled(it) }
                        )
                    }
                    if (state.preferences.quietHoursEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    viewModel.updateQuietHours(
                                        state.preferences.quietStartHour + 1,
                                        state.preferences.quietEndHour
                                    )
                                }
                            ) {
                                Text("Início: ${state.preferences.quietStartHour}:00")
                            }
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    viewModel.updateQuietHours(
                                        state.preferences.quietStartHour,
                                        state.preferences.quietEndHour + 1
                                    )
                                }
                            ) {
                                Text("Fim: ${state.preferences.quietEndHour}:00")
                            }
                        }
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pacotes autorizados", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Lista separada por vírgulas para o serviço opcional de notificações.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = packagesDraft,
                        onValueChange = { packagesDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedButton(onClick = { viewModel.updateAuthorizedPackages(packagesDraft) }) {
                        Text("Guardar pacotes")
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Privacidade e dados locais", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Permissão INTERNET ausente no manifesto. Nenhum contacto, evento ou histórico sai do dispositivo. Não recolhe mensagens privadas nem palavras-passe.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { confirmWipe = true },
                        colors = ButtonDefaults.buttonColors(containerColor = JaxxErrorRed)
                    ) {
                        Text("Apagar todos os dados")
                    }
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
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Apagar todos os dados") },
            text = { Text("Esta ação remove permanentemente contactos, eventos, histórico e preferências do Room Database.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.wipeAllData()
                    confirmWipe = false
                }) {
                    Text("Confirmar eliminação", color = JaxxErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { Text("Cancelar") }
            }
        )
    }
}
