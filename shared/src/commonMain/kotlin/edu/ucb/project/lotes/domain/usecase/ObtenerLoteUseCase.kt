package edu.ucb.project.lotes.domain.usecase

import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.domain.repository.LoteRepository

class ObtenerLoteUseCase(
    private val repository: LoteRepository
) {
    suspend operator fun invoke(id: String): Result<Lote> {
        return repository.obtenerLote(id)
    }
}
