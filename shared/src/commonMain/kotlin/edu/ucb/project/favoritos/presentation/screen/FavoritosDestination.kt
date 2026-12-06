
package edu.ucb.project.favoritos.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.favoritos.presentation.viewmodel.FavoritosViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FavoritosDestination(
    onLoteClick: (String) -> Unit,
    onCatalogoClick: () -> Unit,
    viewModel: FavoritosViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    FavoritosScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        onLoteClick = onLoteClick,
        onCatalogoClick = onCatalogoClick
    )
}
