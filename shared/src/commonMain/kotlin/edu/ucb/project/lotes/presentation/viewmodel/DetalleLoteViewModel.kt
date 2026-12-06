package edu.ucb.project.lotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.configuracion.domain.usecase.ObtenerConfiguracionUseCase
import edu.ucb.project.favoritos.domain.FavoritosStore
import edu.ucb.project.lotes.domain.usecase.ObtenerLoteUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetalleLoteViewModel(
    private val obtenerLoteUseCase: ObtenerLoteUseCase,
    private val obtenerConfiguracionUseCase: ObtenerConfiguracionUseCase,
    private val favoritosStore: FavoritosStore
) : ViewModel() {

    private val mutableState = MutableStateFlow(DetalleLoteState())
    private var loteIdActual: String? = null
    private var cargaJob: Job? = null

    val state = combine(
        mutableState,
        favoritosStore.ids
    ) { estado, favoritosIds ->
        val id = estado.lote?.id ?: loteIdActual
        estado.copy(
            esFavorito = id != null && id in favoritosIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DetalleLoteState()
    )

    fun emitEvent(event: DetalleLoteEvent) {
        when (event) {
            is DetalleLoteEvent.CargarLote -> {
                if (loteIdActual != event.loteId || (mutableState.value.lote == null && !mutableState.value.isLoading)) {
                    loteIdActual = event.loteId
                    mutableState.value = DetalleLoteState()
                    cargarLote(event.loteId)
                }
            }

            DetalleLoteEvent.ToggleFavorito -> {
                val id = mutableState.value.lote?.id ?: loteIdActual
                if (id != null) {
                    favoritosStore.toggle(id)
                }
            }

            DetalleLoteEvent.Reintentar -> {
                loteIdActual?.let { id ->
                    cargarLote(id)
                }
            }
        }
    }

    private fun cargarLote(id: String) {
        cargaJob?.cancel()

        mutableState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                lote = null
            )
        }

        cargaJob = viewModelScope.launch {
            try {
                val lote = obtenerLoteUseCase(id).getOrThrow()
                val config = obtenerConfiguracionUseCase()

                mutableState.update {
                    it.copy(
                        lote = lote,
                        whatsappContacto = config.whatsappContacto,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se pudo cargar la información del terreno."
                    )
                }
            }
        }
    }
}
