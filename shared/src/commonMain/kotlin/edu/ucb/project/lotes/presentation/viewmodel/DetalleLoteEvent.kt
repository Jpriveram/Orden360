package edu.ucb.project.lotes.presentation.viewmodel

sealed interface DetalleLoteEvent {
    data class CargarLote(val loteId: String) : DetalleLoteEvent
    data object ToggleFavorito : DetalleLoteEvent
    data object Reintentar : DetalleLoteEvent
}
