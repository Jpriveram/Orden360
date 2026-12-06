
package edu.ucb.project.consultas.presentation.viewmodel

data class ContactoDatos(
    val nombre: String,
    val correo: String,
    val telefono: String
)

sealed interface ContactoEvent {

    data class CargarLote(
        val loteId: String,
        val datos: ContactoDatos? = null
    ) : ContactoEvent

    data class OnNombreChanged(
        val value: String
    ) : ContactoEvent

    data class OnCorreoChanged(
        val value: String
    ) : ContactoEvent

    data class OnTelefonoChanged(
        val value: String
    ) : ContactoEvent

    data class OnMensajeChanged(
        val value: String
    ) : ContactoEvent

    data object EnviarConsulta : ContactoEvent

    data object Reintentar : ContactoEvent
}
