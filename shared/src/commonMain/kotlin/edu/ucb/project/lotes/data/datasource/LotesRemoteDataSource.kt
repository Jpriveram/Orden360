package edu.ucb.project.lotes.data.datasource

import edu.ucb.project.lotes.data.dto.LoteDto

interface LotesRemoteDataSource {
    suspend fun obtenerLotes(): List<LoteDto>
    suspend fun obtenerLote(id: String): LoteDto
}
