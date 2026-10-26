package com.vitalis.mobile.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vitalis.mobile.ui.common.durationBetween
import com.vitalis.mobile.ui.common.formatDateTime
import com.vitalis.mobile.ui.common.formatTime
import com.vitalis.model.ClinicalEvent
import com.vitalis.model.ClinicalEventType
import com.vitalis.model.Measurement

@Composable
fun SessionDetailScreen(
    viewModel: SessionDetailViewModel,
    onBack: () -> Unit,
    onRegisterDose: () -> Unit,
    onRegisterAssessment: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val session = state.session

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedButton(onClick = onBack) { Text("Volver") }
        Spacer(Modifier.height(12.dp))

        if (session == null) {
            Text("Cargando sesión...")
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(formatDateTime(session.startedAt), style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Duración: ${durationBetween(session.startedAt, session.endedAt)}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (state.syncPending) {
                    Text(
                        "Pendiente de sincronizar",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            if (state.isActive) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onRegisterDose) { Text("Registrar dosis") }
                        OutlinedButton(onClick = onRegisterAssessment) { Text("Evaluación") }
                    }
                }
                item {
                    OutlinedButton(onClick = viewModel::finishSession, modifier = Modifier.fillMaxWidth()) {
                        Text("Finalizar sesión")
                    }
                }
            }

            item {
                StatsRow(state.measurements)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Frecuencia cardíaca (BPM)", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        if (state.measurements.size >= 2) {
                            BpmChart(measurements = state.measurements, events = state.events)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Línea discontinua: administración de dosis",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        } else {
                            Text("Sin mediciones para graficar.", style = MaterialTheme.typography.bodyMedium)
                        }
                        state.message?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(it, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            item {
                Text("Eventos", style = MaterialTheme.typography.titleSmall)
            }
            if (state.events.isEmpty()) {
                item { Text("Sin eventos registrados.") }
            }
            items(state.events, key = { it.id }) { event ->
                EventCard(event)
            }
        }
    }
}

@Composable
private fun StatsRow(measurements: List<Measurement>) {
    val bpm = measurements.map { it.bpm }
    val average = if (bpm.isEmpty()) 0.0 else bpm.average()
    val min = bpm.minOrNull() ?: 0.0
    val max = bpm.maxOrNull() ?: 0.0

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        StatCard("Promedio", if (bpm.isEmpty()) "-" else "%.0f".format(average))
        StatCard("Mínimo", if (bpm.isEmpty()) "-" else "%.0f".format(min))
        StatCard("Máximo", if (bpm.isEmpty()) "-" else "%.0f".format(max))
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun EventCard(event: ClinicalEvent) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${formatTime(event.timestamp)} · ${labelOf(event.type)}",
                style = MaterialTheme.typography.titleSmall,
            )
            event.dose?.let {
                Text(
                    "${it.compound} · ${it.doseMg} mg · ${it.route.name.lowercase()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            event.assessment?.let {
                Text(
                    "Dolor (EVA): ${it.painEva}/10 · Ansiedad: ${it.anxiety}/5" +
                        (it.mood?.let { mood -> " · Ánimo: $mood" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            event.assessment?.notes?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun labelOf(type: ClinicalEventType): String = when (type) {
    ClinicalEventType.DOSE -> "Dosis"
    ClinicalEventType.SYMPTOM -> "Evaluación"
    ClinicalEventType.MARKER -> "Marcador"
}
