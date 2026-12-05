package edu.ucb.project.lotes.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteEvent
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DetalleLoteDestination(
    loteId: String,
    onBack: () -> Unit,
    onContactarInmobiliaria: (loteId: String, whatsappNumber: String?) -> Unit,
    viewModel: DetalleLoteViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(loteId, viewModel) {
        viewModel.emitEvent(DetalleLoteEvent.CargarLote(loteId))
    }

    DetalleLoteScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        onBack = onBack,
        onContactarInmobiliaria = {
            onContactarInmobiliaria(loteId, state.whatsappContacto)
        }
    )
}
