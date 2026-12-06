package edu.ucb.project.lotes.presentation.viewmodel

sealed interface InicioEvent {

    data class ToggleFavorito(
        val loteId: String
    ) : InicioEvent

    data object Reintentar : InicioEvent
}
