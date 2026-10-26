package com.vitalis.mobile.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vitalis.model.AdministrationRoute

private val moods = listOf(
    "ANSIOSO" to "Ansioso",
    "NEUTRAL" to "Neutral",
    "RELAJADO" to "Relajado",
    "DEPRESIVO" to "Depresivo",
    "EUFORICO" to "Eufórico",
)

@Composable
fun RegisterEventScreen(
    viewModel: RegisterEventViewModel,
    onDone: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            if (viewModel.mode == EventMode.DOSE) "Registrar dosis" else "Evaluación del estado",
            style = MaterialTheme.typography.headlineSmall,
        )

        if (viewModel.mode == EventMode.DOSE) {
            DoseForm(state, viewModel)
        } else {
            AssessmentForm(state, viewModel)
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = viewModel::save,
            enabled = !state.saving &&
                (viewModel.mode == EventMode.ASSESSMENT || state.canSaveDose),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.saving) "Guardando..." else "Guardar")
        }
        OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}

@Composable
private fun DoseForm(state: RegisterEventUiState, viewModel: RegisterEventViewModel) {
    OutlinedTextField(
        value = state.compound,
        onValueChange = viewModel::onCompoundChange,
        label = { Text("Producto / fórmula") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.doseText,
        onValueChange = viewModel::onDoseChange,
        label = { Text("Dosis (mg)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Text("Vía de administración", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AdministrationRoute.entries.forEach { route ->
            FilterChip(
                selected = state.route == route,
                onClick = { viewModel.onRouteChange(route) },
                label = { Text(routeLabel(route)) },
            )
        }
    }
}

@Composable
private fun AssessmentForm(state: RegisterEventUiState, viewModel: RegisterEventViewModel) {
    Text("Dolor (EVA): ${state.painEva.toInt()} / 10", style = MaterialTheme.typography.titleSmall)
    Slider(
        value = state.painEva,
        onValueChange = viewModel::onPainChange,
        valueRange = 0f..10f,
        steps = 9,
    )

    Text("Ansiedad: ${state.anxiety.toInt()} / 5", style = MaterialTheme.typography.titleSmall)
    Slider(
        value = state.anxiety,
        onValueChange = viewModel::onAnxietyChange,
        valueRange = 1f..5f,
        steps = 3,
    )

    Text("Ánimo", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        moods.take(3).forEach { (value, label) ->
            FilterChip(
                selected = state.mood == value,
                onClick = { viewModel.onMoodChange(value) },
                label = { Text(label) },
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        moods.drop(3).forEach { (value, label) ->
            FilterChip(
                selected = state.mood == value,
                onClick = { viewModel.onMoodChange(value) },
                label = { Text(label) },
            )
        }
    }

    OutlinedTextField(
        value = state.notes,
        onValueChange = viewModel::onNotesChange,
        label = { Text("Notas (opcional)") },
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun routeLabel(route: AdministrationRoute): String = when (route) {
    AdministrationRoute.SUBLINGUAL -> "Sublingual"
    AdministrationRoute.INHALED -> "Inhalada"
    AdministrationRoute.TOPICAL -> "Tópica"
}
