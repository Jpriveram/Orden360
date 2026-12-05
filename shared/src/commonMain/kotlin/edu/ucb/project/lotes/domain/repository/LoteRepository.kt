package edu.ucb.project.lotes.domain.repository

import edu.ucb.project.lotes.domain.model.Lote

interface LoteRepository {
    suspend fun obtenerLotes(): Result<List<Lote>>
    suspend fun obtenerLote(id: String): Result<Lote>
}
