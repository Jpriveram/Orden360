package edu.ucb.project.lotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FiltrosViewModel(
    private val obtenerLotesUseCase: ObtenerLotesUseCase
) : ViewModel() {

    private val mutableState = MutableStateFlow(FiltrosState())
    val state = mutableState.asStateFlow()

    init {
        cargarLotes()
    }

    fun emitEvent(event: FiltrosEvent) {
        when (event) {
            is FiltrosEvent.OnQueryChanged -> {
                mutableState.update { actual ->
                    val nuevo = actual.copy(searchQuery = event.query)
                    nuevo.copy(lotesFiltrados = filtrarLotes(nuevo))
                }
            }

            FiltrosEvent.LimpiarQuery -> {
                mutableState.update { actual ->
                    val nuevo = actual.copy(searchQuery = "")
                    nuevo.copy(lotesFiltrados = filtrarLotes(nuevo))
                }
            }

            is FiltrosEvent.ToggleZona -> {
                mutableState.update { actual ->
                    val zonasActuales = actual.zonasSeleccionadas
                    val nuevasZonas = if (event.zona in zonasActuales) {
                        zonasActuales - event.zona
                    } else {
                        zonasActuales + event.zona
                    }
                    val nuevo = actual.copy(zonasSeleccionadas = nuevasZonas)
                    nuevo.copy(lotesFiltrados = filtrarLotes(nuevo))
                }
            }

            is FiltrosEvent.OnRangoPrecioChanged -> {
                mutableState.update { actual ->
                    val nuevo = actual.copy(precioRangoActual = event.range)
                    nuevo.copy(lotesFiltrados = filtrarLotes(nuevo))
                }
            }

            is FiltrosEvent.OnRangoSuperficieChanged -> {
                mutableState.update { actual ->
                    val nuevo = actual.copy(superficieRangoActual = event.range)
                    nuevo.copy(lotesFiltrados = filtrarLotes(nuevo))
                }
            }

            FiltrosEvent.RestablecerFiltros -> {
                mutableState.update { actual ->
                    val nuevo = actual.copy(
                        searchQuery = "",
                        zonasSeleccionadas = emptySet(),
                        precioRangoActual = actual.precioMinLimite..actual.precioMaxLimite,
                        superficieRangoActual = actual.superficieMinLimite..actual.superficieMaxLimite
                    )
                    nuevo.copy(lotesFiltrados = filtrarLotes(nuevo))
                }
            }

            FiltrosEvent.Reintentar -> {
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
                    mutableState.update { actual ->
                        val conLotes = actual.copy(
                            lotesOriginales = lotes,
                            isLoading = false,
                            errorMessage = null
                        )
                        conLotes.copy(lotesFiltrados = filtrarLotes(conLotes))
                    }
                }
                .onFailure {
                    mutableState.update { actual ->
                        actual.copy(
                            isLoading = false,
                            errorMessage = "No se pudieron cargar los terrenos para filtrar."
                        )
                    }
                }
        }
    }

    private fun filtrarLotes(s: FiltrosState): List<Lote> {
        val query = s.searchQuery.trim().lowercase()
        val zonas = s.zonasSeleccionadas
        val pMin = s.precioRangoActual.start.toDouble() - 0.01
        val pMax = s.precioRangoActual.endInclusive.toDouble() + 0.01
        val sMin = s.superficieRangoActual.start.toDouble() - 0.01
        val sMax = s.superficieRangoActual.endInclusive.toDouble() + 0.01

        return s.lotesOriginales.filter { lote ->
            val cumpleZona = zonas.isEmpty() || zonas.any { it.equals(lote.zona, ignoreCase = true) }

            val cumpleQuery = query.isEmpty() ||
                lote.titulo.lowercase().contains(query) ||
                lote.zona.lowercase().contains(query) ||
                lote.ciudad.lowercase().contains(query) ||
                lote.descripcion.lowercase().contains(query) ||
                lote.tipo.lowercase().contains(query)

            val cumplePrecio = lote.precio in pMin..pMax
            val cumpleSuperficie = lote.superficieM2.toDouble() in sMin..sMax

            cumpleZona && cumpleQuery && cumplePrecio && cumpleSuperficie
        }
    }
}
