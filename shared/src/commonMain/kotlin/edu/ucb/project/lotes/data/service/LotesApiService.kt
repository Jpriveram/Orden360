package edu.ucb.project.lotes.data.service

import edu.ucb.project.core.network.ApiConfig
import edu.ucb.project.lotes.data.datasource.LotesRemoteDataSource
import edu.ucb.project.lotes.data.dto.LoteDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class LotesApiService(private val client: HttpClient) : LotesRemoteDataSource {

    override suspend fun obtenerLotes(): List<LoteDto> {
        return client.get("${ApiConfig.BASE_URL}lotes").body()
    }

    override suspend fun obtenerLote(id: String): LoteDto {
        return client.get("${ApiConfig.BASE_URL}lotes/$id").body()
    }
}
