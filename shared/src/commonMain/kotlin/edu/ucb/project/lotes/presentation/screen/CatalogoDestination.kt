package edu.ucb.project.lotes.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoEvent
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CatalogoDestination(
    onBuscarClick: () -> Unit,
    onLoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    zonaInicial: String? = null,
    idsFiltrados: String? = null,
    viewModel: CatalogoViewModel = koinViewModel()
) {
    val state by viewModel.state
        .collectAsStateWithLifecycle()

    LaunchedEffect(zonaInicial, idsFiltrados, viewModel) {

        val ids = idsFiltrados?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet()

        viewModel.emitEvent(
            CatalogoEvent.InicializarRuta(
                zona = zonaInicial,
                ids = ids
            )
        )
    }

    CatalogoScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        onBuscarClick = onBuscarClick,
        onLoteClick = onLoteClick,
        modifier = modifier
    )
}