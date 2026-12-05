package edu.ucb.project.register.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.auth.domain.AuthUnavailable
import edu.ucb.project.auth.domain.InvalidAuthInput
import edu.ucb.project.register.domain.usecase.RegisterUseCase
import edu.ucb.project.register.domain.vo.Email
import edu.ucb.project.register.domain.vo.FullName
import edu.ucb.project.register.domain.vo.Password
import edu.ucb.project.register.presentation.state.RegisterEffect
import edu.ucb.project.register.presentation.state.RegisterEvent
import edu.ucb.project.register.presentation.state.RegisterState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(private val registerUseCase: RegisterUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow(RegisterState())
    val state = mutableState.asStateFlow()
    private val effectChannel = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun emitEvent(event: RegisterEvent) {
        if (state.value.isLoading) return
        when (event) {
            is RegisterEvent.OnFullNameChanged ->
                mutableState.update { it.copy(fullName = event.value, errorMessage = null) }
            is RegisterEvent.OnEmailChanged ->
                mutableState.update { it.copy(email = event.value, errorMessage = null) }
            is RegisterEvent.OnPhoneChanged ->
                mutableState.update { it.copy(phone = event.value, errorMessage = null) }
            is RegisterEvent.OnPasswordChanged ->
                mutableState.update { it.copy(password = event.value, errorMessage = null) }
            RegisterEvent.OnLoginLinkClick -> effectChannel.trySend(RegisterEffect.NavigateBackToLogin)
            RegisterEvent.OnRegisterClick -> submit(state.value)
        }
    }

    private fun submit(input: RegisterState) {
        mutableState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                registerUseCase(FullName(input.fullName), Email(input.email), Password(input.password), input.phone)
                    .getOrThrow()
                mutableState.update { it.copy(password = "") }
                effectChannel.send(RegisterEffect.NavigateBackToLogin)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val message = when (error) {
                    is InvalidAuthInput -> error.message
                    is AuthUnavailable -> "Formulario válido. El registro de cuentas aún no está conectado."
                    else -> "No se pudo crear la cuenta. Inténtalo de nuevo."
                }
                mutableState.update { it.copy(errorMessage = message) }
            } finally {
                mutableState.update { it.copy(isLoading = false) }
            }
        }
    }
}
