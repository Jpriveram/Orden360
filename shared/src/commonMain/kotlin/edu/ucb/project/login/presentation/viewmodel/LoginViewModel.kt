package edu.ucb.project.login.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.auth.domain.AuthUnavailable
import edu.ucb.project.auth.domain.InvalidAuthInput
import edu.ucb.project.login.domain.usecase.LoginUseCase
import edu.ucb.project.login.domain.vo.Email
import edu.ucb.project.login.domain.vo.Password
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow(LoginState())
    val state = mutableState.asStateFlow()
    private val effectChannel = Channel<LoginEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun emitEvent(event: LoginEvent) {
        if (state.value.isLoading) return
        when (event) {
            is LoginEvent.OnUsernameChanged ->
                mutableState.update { it.copy(username = event.value, errorMessage = null) }
            is LoginEvent.OnPasswordChanged ->
                mutableState.update { it.copy(password = event.value, errorMessage = null) }
            LoginEvent.OnRecoveryClick -> mutableState.update {
                it.copy(errorMessage = "La recuperación de contraseña aún no está disponible.")
            }
            LoginEvent.OnRegisterLinkClick -> {
                mutableState.update { it.copy(password = "", errorMessage = null) }
                effectChannel.trySend(LoginEffect.NavigateToRegistration)
            }
            LoginEvent.OnLoginClick -> submit(state.value)
        }
    }

    private fun submit(input: LoginState) {
        mutableState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                loginUseCase(Email(input.username), Password(input.password)).getOrThrow()
                mutableState.update { it.copy(password = "") }
                effectChannel.send(LoginEffect.NavigateToHome)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val message = when (error) {
                    is InvalidAuthInput -> error.message
                    is AuthUnavailable -> "Formulario válido. La autenticación aún no está conectada."
                    else -> "No se pudo iniciar sesión. Revisa tus datos e inténtalo de nuevo."
                }
                mutableState.update { it.copy(errorMessage = message) }
            } finally {
                mutableState.update { it.copy(isLoading = false) }
            }
        }
    }
}
