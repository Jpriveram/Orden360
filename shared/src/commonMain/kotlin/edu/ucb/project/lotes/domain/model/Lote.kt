package edu.ucb.project.lotes.domain.model

data class Lote(
    val id: String,
    val titulo: String,
    val tipo: String,
    val zona: String,
    val ciudad: String,
    val precio: Double,
    val superficieM2: Int,
    val estado: String,
    val imagenUrl: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val destacado: Boolean
)
