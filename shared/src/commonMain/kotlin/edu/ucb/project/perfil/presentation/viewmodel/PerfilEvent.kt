package edu.ucb.project.perfil.presentation.viewmodel

sealed interface PerfilEvent {
    data class CargarPerfil(val datos: PerfilDatos) : PerfilEvent
    data object Reintentar : PerfilEvent
}
