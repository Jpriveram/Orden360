package edu.ucb.project.lotes.domain.usecase

import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.domain.repository.LoteRepository

class ObtenerLotesUseCase(
    private val repository: LoteRepository
) {
    suspend operator fun invoke(): Result<List<Lote>> {
        return repository.obtenerLotes()
    }
}
