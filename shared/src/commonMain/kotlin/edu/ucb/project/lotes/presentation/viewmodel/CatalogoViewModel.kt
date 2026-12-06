package edu.ucb.project.lotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class CatalogoViewModel(
    private val obtenerLotesUseCase: ObtenerLotesUseCase,
    private val favoritosStore: FavoritosStore
) : ViewModel() {

    private val mutableState =
        MutableStateFlow(CatalogoState())

    private var cargaJob: Job? = null
    private var rutaInicializada = false

    val state = combine(
        mutableState,
        favoritosStore.ids
    ) { estado, favoritos ->

        estado.copy(
            favoritosIds = favoritos
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CatalogoState()
    )

    init {
        cargarLotes()
    }

    fun emitEvent(event: CatalogoEvent) {

        when (event) {

            is CatalogoEvent.ToggleFavorito -> {
                favoritosStore.toggle(event.loteId)
            }

            is CatalogoEvent.SeleccionarZona -> {
                mutableState.update {
                    it.copy(
                        zonaSeleccionada = event.zona
                    )
                }
            }
            is CatalogoEvent.SeleccionarPrecio -> {
                mutableState.update {
                    it.copy(
                        precioMaximo = event.precioMaximo
                    )
                }
            }

            is CatalogoEvent.SeleccionarSuperficie -> {
                mutableState.update {
                    it.copy(
                        superficieMinima = event.superficieMinima
                    )
                }
            }

            CatalogoEvent.Reintentar -> {
                cargarLotes()
            }
            is CatalogoEvent.InicializarRuta -> {
                if (!rutaInicializada) {
                    rutaInicializada = true

                    mutableState.update {
                        it.copy(
                            zonaSeleccionada = event.zona,
                            idsFiltrados = event.ids
                        )
                    }
                }
            }

            CatalogoEvent.QuitarFiltrosAvanzados -> {
                mutableState.update {
                    it.copy(idsFiltrados = null)
                }
            }
        }
    }

    private fun cargarLotes() {

        if (cargaJob?.isActive == true) return

        mutableState.update {
            it.copy(
                isLoading = true,
                hasError = false
            )
        }

        cargaJob = viewModelScope.launch {

            try {

                val lotes =
                    obtenerLotesUseCase().getOrThrow()

                mutableState.update {
                    it.copy(
                        isLoading = false,
                        lotes = lotes,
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