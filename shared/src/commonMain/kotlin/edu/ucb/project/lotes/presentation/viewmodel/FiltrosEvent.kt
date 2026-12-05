package edu.ucb.project.lotes.presentation.viewmodel

sealed interface FiltrosEvent {
    data class OnQueryChanged(val query: String) : FiltrosEvent
    data object LimpiarQuery : FiltrosEvent
    data class ToggleZona(val zona: String) : FiltrosEvent
    data class OnRangoPrecioChanged(val range: ClosedFloatingPointRange<Float>) : FiltrosEvent
    data class OnRangoSuperficieChanged(val range: ClosedFloatingPointRange<Float>) : FiltrosEvent
    data object RestablecerFiltros : FiltrosEvent
    data object Reintentar : FiltrosEvent
}
