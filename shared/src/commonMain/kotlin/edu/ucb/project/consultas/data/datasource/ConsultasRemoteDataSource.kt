package edu.ucb.project.consultas.data.datasource

import edu.ucb.project.consultas.data.dto.ConsultaDto
import edu.ucb.project.consultas.data.dto.NuevaConsultaDto

interface ConsultasRemoteDataSource {
    suspend fun obtenerConsultas(): List<ConsultaDto>
    suspend fun enviarConsulta(dto: NuevaConsultaDto): ConsultaDto
}
