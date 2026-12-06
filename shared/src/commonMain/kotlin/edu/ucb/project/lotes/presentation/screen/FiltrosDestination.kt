package edu.ucb.project.lotes.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.presentation.viewmodel.FiltrosViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FiltrosDestination(
    onBack: () -> Unit,
    onAplicarFiltros: (List<Lote>) -> Unit,
    viewModel: FiltrosViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    FiltrosScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        onBack = onBack,
        onAplicarFiltros = {
            onAplicarFiltros(state.lotesFiltrados)
        }
    )
}
