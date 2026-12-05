package edu.ucb.project.lotes.presentation.viewmodel

import edu.ucb.project.lotes.domain.model.Lote

data class DetalleLoteState(
    val lote: Lote? = null,
    val esFavorito: Boolean = false,
    val whatsappContacto: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
