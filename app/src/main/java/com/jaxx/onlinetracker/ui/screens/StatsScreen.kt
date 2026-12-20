package com.jaxx.onlinetracker.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaxx.onlinetracker.ui.components.ActivityBarChart
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurpleBright
import com.jaxx.onlinetracker.ui.theme.JaxxSurface
import com.jaxx.onlinetracker.ui.viewmodel.StatsViewModel

@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Estatísticas", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Todas as métricas abaixo são calculadas diretamente a partir dos eventos guardados no Room Database.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Últimos 7 dias", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(state.currentPeriodEvents.toString(), style = MaterialTheme.typography.displaySmall)
                        val deltaText = when {
                            state.deltaCount > 0 -> "+${state.deltaCount} vs período anterior"
                            state.deltaCount < 0 -> "${state.deltaCount} vs período anterior"
                            else -> "Igual ao período anterior"
                        }
                        Text(deltaText, style = MaterialTheme.typography.bodySmall.copy(color = JaxxNeonPurpleBright))
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = JaxxSurface,
                    border = BorderStroke(1.dp, JaxxHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Período anterior", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(state.previousPeriodEvents.toString(), style = MaterialTheme.typography.displaySmall)
                        Text("Total geral: ${state.totalObservedEvents}", style = MaterialTheme.typography.bodySmall)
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
                    Text("Eventos por dia (7 dias)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    ActivityBarChart(points = state.weeklyBars)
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
                    Text("Horários de atividade (30 dias)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Faixa mais frequente: ${state.peakHourLabel}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    ActivityBarChart(points = state.hourlyBars)
                }
            }
        }
    }
}
