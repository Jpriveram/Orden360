package edu.ucb.project.register.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import edu.ucb.project.register.presentation.viewmodel.RegisterViewModel

@Composable
internal fun RegisterDestination(onBack: () -> Unit, viewModel: RegisterViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val back by rememberUpdatedState(onBack)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { back() }
    }
    RegisterPage(state, viewModel::emitEvent)
}
