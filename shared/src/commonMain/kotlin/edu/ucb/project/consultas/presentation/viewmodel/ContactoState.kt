
package edu.ucb.project.consultas.presentation.viewmodel

import edu.ucb.project.lotes.domain.model.Lote

data class ContactoState(
    val lote: Lote? = null,

    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val mensaje: String = "",

    val isLoading: Boolean = true,
    val isSending: Boolean = false,
    val consultaEnviada: Boolean = false,

    val nombreError: String? = null,
    val correoError: String? = null,
    val telefonoError: String? = null,
    val mensajeError: String? = null,
    val errorMessage: String? = null,
    val correoBloqueado: Boolean = false
)
