package edu.ucb.project.lotes.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.lotes.presentation.viewmodel.InicioViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InicioDestination(
    nombreUsuario: String,
    onBuscarClick: () -> Unit,
    onFiltrosClick: () -> Unit,
    onVerTodosClick: () -> Unit,
    onLoteClick: (String) -> Unit,
    onZonaClick: (String) -> Unit,
    onNotificacionesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InicioViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    InicioScreen(
        state = state,
        nombreUsuario = nombreUsuario,
        onEvent = viewModel::emitEvent,
        onBuscarClick = onBuscarClick,
        onFiltrosClick = onFiltrosClick,
        onVerTodosClick = onVerTodosClick,
        onLoteClick = onLoteClick,
        onZonaClick = onZonaClick,
        onNotificacionesClick = onNotificacionesClick,
        modifier = modifier
    )
}