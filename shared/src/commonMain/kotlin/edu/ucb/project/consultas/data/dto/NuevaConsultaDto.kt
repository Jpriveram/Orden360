package edu.ucb.project.consultas.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NuevaConsultaDto(
    val loteId: String,
    val tituloLote: String,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val mensaje: String
)
