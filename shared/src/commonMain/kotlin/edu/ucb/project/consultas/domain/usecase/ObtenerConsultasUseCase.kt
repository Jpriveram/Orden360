package edu.ucb.project.consultas.domain.usecase

import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.repository.ConsultaRepository

class ObtenerConsultasUseCase(
    private val repository: ConsultaRepository
) {
    suspend operator fun invoke(): Result<List<Consulta>> {
        return repository.obtenerConsultas()
    }
}
