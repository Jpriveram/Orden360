package edu.ucb.project.lotes.presentation.viewmodel

import edu.ucb.project.lotes.domain.model.Lote

data class InicioState(
    val isLoading: Boolean = false,
    val lotesDestacados: List<Lote> = emptyList(),
    val favoritosIds: Set<String> = emptySet(),
    val bannerPromocion: String = "",
    val hasError: Boolean = false
)
