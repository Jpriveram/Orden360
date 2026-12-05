package edu.ucb.project.consultas.data.fake

import edu.ucb.project.consultas.domain.NotificadorConsultas

class NotificadorConsultasFalso : NotificadorConsultas {
    override fun consultaEnviada(tituloLote: String) {
        println("Notificación: consulta enviada sobre $tituloLote")
    }
}
