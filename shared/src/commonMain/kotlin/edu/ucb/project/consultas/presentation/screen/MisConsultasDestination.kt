package edu.ucb.project.consultas.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.consultas.presentation.viewmodel.MisConsultasEvent
import edu.ucb.project.consultas.presentation.viewmodel.MisConsultasState
import edu.ucb.project.consultas.presentation.viewmodel.MisConsultasViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MisConsultasDestination(
    correo: String,
    onBack: () -> Unit,
    viewModel: MisConsultasViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(correo, viewModel) {
        viewModel.emitEvent(MisConsultasEvent.Cargar(correo))
        onPauseOrDispose { }
    }
    MisConsultasScreen(
        state = if (state.correo == correo.trim()) state else MisConsultasState(),
        onBack = onBack,
        onReintentar = { viewModel.emitEvent(MisConsultasEvent.Cargar(correo)) }
    )
}
