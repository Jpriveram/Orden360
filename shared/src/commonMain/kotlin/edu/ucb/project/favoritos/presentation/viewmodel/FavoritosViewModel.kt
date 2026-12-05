package edu.ucb.project.favoritos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.favoritos.domain.FavoritosStore
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritosViewModel(
    private val obtenerLotesUseCase: ObtenerLotesUseCase,
    private val favoritosStore: FavoritosStore
) : ViewModel() {

    private val mutableState =
        MutableStateFlow(FavoritosState())

    val state = combine(
        mutableState,
        favoritosStore.ids
    ) { estado, ids ->

        estado.copy(
            lotes = estado.lotes.filter { it.id in ids }
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = FavoritosState()
    )

    init {
        cargarLotes()
    }

    fun emitEvent(event: FavoritosEvent) {
        when (event) {

            is FavoritosEvent.EliminarFavorito -> {
                favoritosStore.eliminar(event.id)
            }

            FavoritosEvent.Reintentar -> {
                cargarLotes()
            }
        }
    }

    private fun cargarLotes() {

        mutableState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {

            obtenerLotesUseCase()
                .onSuccess { lotes ->

                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            lotes = lotes
                        )
                    }
                }
                .onFailure {

                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage =
                                "No se pudieron cargar los terrenos."
                        )
                    }
                }
        }
    }
}