package edu.ucb.project.lotes.presentation.viewmodel

sealed interface CatalogoEvent {

    data class ToggleFavorito(
        val loteId: String
    ) : CatalogoEvent

    data class SeleccionarZona(
        val zona: String?
    ) : CatalogoEvent

    data class SeleccionarPrecio(
        val precioMaximo: Double?
    ) : CatalogoEvent

    data class SeleccionarSuperficie(
        val superficieMinima: Int?
    ) : CatalogoEvent

    data object Reintentar : CatalogoEvent
    data class InicializarRuta(
        val zona: String?,
        val ids: Set<String>?
    ) : CatalogoEvent

    data object QuitarFiltrosAvanzados : CatalogoEvent
}