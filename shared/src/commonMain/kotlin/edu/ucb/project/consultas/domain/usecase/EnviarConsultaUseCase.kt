package edu.ucb.project.consultas.domain.usecase

import edu.ucb.project.consultas.domain.NotificadorConsultas
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.consultas.domain.repository.ConsultaRepository

class EnviarConsultaUseCase(
    private val repository: ConsultaRepository,
    private val notificador: NotificadorConsultas
) {
    suspend operator fun invoke(consulta: NuevaConsulta): Result<Consulta> {
        return repository.enviarConsulta(consulta).onSuccess {
            notificador.consultaEnviada(consulta.tituloLote)
        }
    }
}
