package edu.ucb.project.lotes.data.repository

import edu.ucb.project.lotes.data.datasource.LotesRemoteDataSource
import edu.ucb.project.lotes.data.mapper.toDomain
import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.domain.repository.LoteRepository

class LoteRepositoryImpl(private val dataSource: LotesRemoteDataSource) : LoteRepository {

    override suspend fun obtenerLotes(): Result<List<Lote>> = runCatching {
        dataSource.obtenerLotes().map { it.toDomain() }
    }

    override suspend fun obtenerLote(id: String): Result<Lote> = runCatching {
        dataSource.obtenerLote(id).toDomain()
    }
}
