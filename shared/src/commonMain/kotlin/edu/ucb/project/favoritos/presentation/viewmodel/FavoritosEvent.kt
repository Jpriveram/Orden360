package edu.ucb.project.favoritos.presentation.viewmodel

sealed interface FavoritosEvent {

    data class EliminarFavorito(
        val id: String
    ) : FavoritosEvent

    data object Reintentar : FavoritosEvent
}