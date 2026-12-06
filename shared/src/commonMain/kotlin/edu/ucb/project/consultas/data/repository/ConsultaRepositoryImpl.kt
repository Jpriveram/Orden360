package edu.ucb.project.consultas.data.repository

import edu.ucb.project.consultas.data.datasource.ConsultasRemoteDataSource
import edu.ucb.project.consultas.data.mapper.toDomain
import edu.ucb.project.consultas.data.mapper.toDto
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.consultas.domain.repository.ConsultaRepository

class ConsultaRepositoryImpl(private val dataSource: ConsultasRemoteDataSource) : ConsultaRepository {

    override suspend fun obtenerConsultas(): Result<List<Consulta>> = runCatching {
        dataSource.obtenerConsultas().map { it.toDomain() }
    }

    override suspend fun enviarConsulta(consulta: NuevaConsulta): Result<Consulta> = runCatching {
        dataSource.enviarConsulta(consulta.toDto()).toDomain()
    }
}
