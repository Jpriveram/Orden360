package edu.ucb.project.consultas.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ConsultaDto(
    val id: String? = null,
    val createdAt: String? = null,
    val loteId: String? = null,
    val tituloLote: String? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val telefono: String? = null,
    val mensaje: String? = null
)
