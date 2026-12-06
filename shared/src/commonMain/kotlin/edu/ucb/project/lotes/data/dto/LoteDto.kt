package edu.ucb.project.lotes.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoteDto(
    val id: String? = null,
    val titulo: String? = null,
    val tipo: String? = null,
    val zona: String? = null,
    val ciudad: String? = null,
    val precio: Double? = null,
    val superficieM2: Int? = null,
    val estado: String? = null,
    val imagenUrl: String? = null,
    val descripcion: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val destacado: Boolean? = null
)
