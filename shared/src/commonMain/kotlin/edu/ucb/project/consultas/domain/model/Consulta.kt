package edu.ucb.project.consultas.domain.model

data class Consulta(
    val id: String,
    val loteId: String,
    val tituloLote: String,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val mensaje: String,
    val fecha: String
)

data class NuevaConsulta(
    val loteId: String,
    val tituloLote: String,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val mensaje: String
)
