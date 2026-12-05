package edu.ucb.project.consultas.domain.repository

import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta

interface ConsultaRepository {
    suspend fun obtenerConsultas(): Result<List<Consulta>>
    suspend fun enviarConsulta(consulta: NuevaConsulta): Result<Consulta>
}
