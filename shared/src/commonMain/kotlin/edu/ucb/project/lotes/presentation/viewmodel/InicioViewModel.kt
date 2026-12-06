package edu.ucb.project.lotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.configuracion.domain.usecase.ObtenerConfiguracionUseCase
import edu.ucb.project.favoritos.domain.FavoritosStore
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InicioViewModel(
    private val obtenerLotesUseCase: ObtenerLotesUseCase,
    private val obtenerConfiguracionUseCase: ObtenerConfiguracionUseCase,
    private val favoritosStore: FavoritosStore
) : ViewModel() {

    private val mutableState = MutableStateFlow(InicioState())

    private var cargaJob: Job? = null

    val state = combine(
        mutableState,
        favoritosStore.ids
    ) { estado, favoritos ->
        estado.copy(favoritosIds = favoritos)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = InicioState()
    )

    init {
        cargarInicio()
    }

    fun emitEvent(event: InicioEvent) {
        when (event) {
            is InicioEvent.ToggleFavorito -> {
                favoritosStore.toggle(event.loteId)
            }

            InicioEvent.Reintentar -> {
                cargarInicio()
            }
        }
    }

    private fun cargarInicio() {

        if (cargaJob?.isActive == true) return

        mutableState.update {
            it.copy(
                isLoading = true,
                hasError = false
            )
        }

        cargaJob = viewModelScope.launch {
            try {

                val lotes = obtenerLotesUseCase().getOrThrow()

                val configuracion = obtenerConfiguracionUseCase()

                mutableState.update {
                    it.copy(
                        isLoading = false,
                        lotesDestacados = lotes.filter { lote ->
                            lote.destacado
                        },
                        bannerPromocion = configuracion.bannerPromocion,
                        hasError = false
                    )
                }

            } catch (cancelled: CancellationException) {
                throw cancelled

            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        hasError = true
                    )
                }
            }
        }
    }
}
