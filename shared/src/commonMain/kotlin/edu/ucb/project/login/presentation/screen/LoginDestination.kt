package edu.ucb.project.login.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import edu.ucb.project.login.domain.model.User
import edu.ucb.project.login.presentation.viewmodel.LoginEffect
import edu.ucb.project.login.presentation.viewmodel.LoginEvent
import edu.ucb.project.login.presentation.viewmodel.LoginViewModel

@Composable
internal fun LoginDestination(
    onRegister: () -> Unit,
    onAuthenticated: (User) -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val register by rememberUpdatedState(onRegister)
    val authenticated by rememberUpdatedState(onAuthenticated)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToRegistration -> register()
                is LoginEffect.NavigateToHome -> authenticated(effect.user)
            }
        }
    }
    SigninPage(
        state = state,
        onRecovery = { viewModel.emitEvent(LoginEvent.OnRecoveryClick) },
        onRegister = { viewModel.emitEvent(LoginEvent.OnRegisterLinkClick) },
        onEvent = viewModel::emitEvent,
    )
}
