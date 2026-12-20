package com.jaxx.onlinetracker.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaxx.onlinetracker.ui.components.ActivityBarChart
import com.jaxx.onlinetracker.ui.components.JaxxLogo
import com.jaxx.onlinetracker.ui.components.StatusText
import com.jaxx.onlinetracker.ui.navigation.JaxxDestination
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurpleBright
import com.jaxx.onlinetracker.ui.theme.JaxxObsidian
import com.jaxx.onlinetracker.ui.theme.JaxxSurface
import com.jaxx.onlinetracker.ui.theme.JaxxTextMuted
import com.jaxx.onlinetracker.ui.theme.JaxxWhite
import com.jaxx.onlinetracker.ui.viewmodel.DashboardViewModel
import com.jaxx.onlinetracker.util.DateTimeUtils

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigate: (JaxxDestination) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JaxxLogo(iconSize = 36.dp, showWordmark = true)
                Text(
                    text = "ONLINE TRACKER",
                    style = MaterialTheme.typography.labelMedium.copy(color = JaxxTextMuted)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    label = "Contactos",
                    value = state.totalContacts.toString(),
                    detail = "${state.trackedContacts} em acompanhamento",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Eventos registados",
                    value = state.totalEvents.toString(),
                    detail = "Fontes autorizadas",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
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
                        Text("Atividade diária (7 dias)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Ver estatísticas",
                            style = MaterialTheme.typography.labelMedium.copy(color = JaxxNeonPurpleBright),
                            modifier = Modifier.clickable { onNavigate(JaxxDestination.STATS) }
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    ActivityBarChart(points = state.dailyActivity)
                }
            }
        }

        item {
            Text("Atalhos", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShortcutTile("Contactos", Modifier.weight(1f)) { onNavigate(JaxxDestination.CONTACTS) }
                ShortcutTile("Monitorizar", Modifier.weight(1f)) { onNavigate(JaxxDestination.MONITORING) }
                ShortcutTile("Histórico", Modifier.weight(1f)) { onNavigate(JaxxDestination.HISTORY) }
            }
        }

        item {
            Text("Últimas atividades observadas", style = MaterialTheme.typography.titleMedium)
        }

        if (state.recentEvents.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Sem eventos registados.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = JaxxWhite)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "A aplicação não simula estados online. Adicione contactos e ative uma fonte autorizada ou registe uma observação real em Monitorização.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            items(state.recentEvents, key = { it.event.id }) { item ->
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
                                text = "${item.event.source.labelPt} · ${DateTimeUtils.formatDateTime(item.event.occurredAt)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        StatusText(status = item.event.statusRecorded)
                    }
                    HorizontalDivider(color = JaxxHairline)
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = JaxxSurface,
        border = BorderStroke(1.dp, JaxxHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.displaySmall)
            Spacer(modifier = Modifier.height(2.dp))
            Text(detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ShortcutTile(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = JaxxObsidian,
        border = BorderStroke(1.dp, JaxxHairline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = JaxxWhite),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp)
        )
    }
}
