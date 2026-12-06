package edu.ucb.project.consultas.data.service

import edu.ucb.project.consultas.data.datasource.ConsultasRemoteDataSource
import edu.ucb.project.consultas.data.dto.ConsultaDto
import edu.ucb.project.consultas.data.dto.NuevaConsultaDto
import edu.ucb.project.core.network.ApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ConsultasApiService(private val client: HttpClient) : ConsultasRemoteDataSource {

    override suspend fun obtenerConsultas(): List<ConsultaDto> {
        return client.get("${ApiConfig.BASE_URL}consultas").body()
    }

    override suspend fun enviarConsulta(dto: NuevaConsultaDto): ConsultaDto {
        return client.post("${ApiConfig.BASE_URL}consultas") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }
}
