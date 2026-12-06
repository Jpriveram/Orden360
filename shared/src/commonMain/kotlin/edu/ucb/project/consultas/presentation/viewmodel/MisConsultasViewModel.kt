package edu.ucb.project.consultas.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.usecase.ObtenerConsultasUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MisConsultasState(
    val correo: String = "",
    val consultas: List<Consulta> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

sealed interface MisConsultasEvent {
    data class Cargar(val correo: String) : MisConsultasEvent
    data object Reintentar : MisConsultasEvent
}

class MisConsultasViewModel(
    private val obtenerConsultasUseCase: ObtenerConsultasUseCase
) : ViewModel() {
    private val mutableState = MutableStateFlow(MisConsultasState())
    val state = mutableState.asStateFlow()
    private var cargaJob: Job? = null

    fun emitEvent(event: MisConsultasEvent) {
        when (event) {
            is MisConsultasEvent.Cargar -> cargar(event.correo)
            MisConsultasEvent.Reintentar -> cargar(state.value.correo)
        }
    }

    private fun cargar(correo: String) {
        cargaJob?.cancel()
        val cuenta = correo.trim()
        // Nunca conservar datos de otra cuenta durante una recarga.
        mutableState.value = MisConsultasState(correo = cuenta)
        if (cuenta.isBlank()) {
            mutableState.value = MisConsultasState(
                isLoading = false,
                errorMessage = "Inicia sesión para ver tus consultas."
            )
            return
        }
        cargaJob = viewModelScope.launch {
            try {
                val consultas = obtenerConsultasUseCase().getOrThrow()
                ensureActive()
                // MockAPI: filtro de presentación, no autorización de servidor.
                val propias = consultas.filter { it.correo.trim().equals(cuenta, ignoreCase = true) }
                mutableState.value = MisConsultasState(
                    correo = cuenta, consultas = propias, isLoading = false
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ensureActive()
                mutableState.value = MisConsultasState(
                    correo = cuenta, isLoading = false,
                    errorMessage = "No se pudieron cargar tus consultas."
                )
            }
        }
    }
}
