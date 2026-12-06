package edu.ucb.project.lotes.presentation.viewmodel

import edu.ucb.project.lotes.domain.model.Lote

data class CatalogoState(
    val isLoading: Boolean = false,
    val lotes: List<Lote> = emptyList(),
    val favoritosIds: Set<String> = emptySet(),
    val zonaSeleccionada: String? = null,
    val precioMaximo: Double? = null,
    val superficieMinima: Int? = null,
    val idsFiltrados: Set<String>? = null,
    val hasError: Boolean = false
) {
    val lotesFiltrados: List<Lote>
        get() = lotes.filter { lote ->

            val coincideZona =
                zonaSeleccionada == null ||
                    lote.zona == zonaSeleccionada

            val coincidePrecio =
                precioMaximo == null ||
                    lote.precio <= precioMaximo

            val coincideSuperficie =
                superficieMinima == null ||
                    lote.superficieM2 >= superficieMinima

            val coincideFiltroAvanzado =
                idsFiltrados == null ||
                    lote.id in idsFiltrados

            coincideZona &&
                coincidePrecio &&
                coincideSuperficie &&
                coincideFiltroAvanzado
        }
}