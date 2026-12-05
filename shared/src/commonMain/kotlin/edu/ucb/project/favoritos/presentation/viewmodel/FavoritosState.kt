package edu.ucb.project.favoritos.presentation.viewmodel

import edu.ucb.project.lotes.domain.model.Lote

data class FavoritosState(
    val isLoading: Boolean = true,
    val lotes: List<Lote> = emptyList(),
    val errorMessage: String? = null
)