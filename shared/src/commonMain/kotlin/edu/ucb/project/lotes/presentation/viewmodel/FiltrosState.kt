package edu.ucb.project.lotes.presentation.viewmodel

import edu.ucb.project.lotes.domain.model.Lote

data class FiltrosState(
    val searchQuery: String = "",
    val zonasDisponibles: List<String> = listOf(
        "Tiquipaya",
        "Sacaba",
        "Quillacollo",
        "Valle Bajo",
        "Zona Sur"
    ),
    val zonasSeleccionadas: Set<String> = emptySet(),
    val precioMinLimite: Float = 50_000f,
    val precioMaxLimite: Float = 500_000f,
    val precioRangoActual: ClosedFloatingPointRange<Float> = 50_000f..500_000f,
    val superficieMinLimite: Float = 100f,
    val superficieMaxLimite: Float = 2_000f,
    val superficieRangoActual: ClosedFloatingPointRange<Float> = 100f..2_000f,
    val lotesOriginales: List<Lote> = emptyList(),
    val lotesFiltrados: List<Lote> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
