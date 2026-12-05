package edu.ucb.project.consultas.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.consultas.presentation.viewmodel.ContactoEvent
import edu.ucb.project.consultas.presentation.viewmodel.ContactoViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ContactoDestination(
    loteId: String,
    onBack: () -> Unit,
    onConsultaEnviada: () -> Unit = onBack,
    viewModel: ContactoViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(loteId, viewModel) {
        viewModel.emitEvent(ContactoEvent.CargarLote(loteId))
    }
    ContactoScreen(state = state, onEvent = viewModel::emitEvent,
        onBack = onBack, onConsultaEnviada = onConsultaEnviada)
}
