package edu.ucb.project.configuracion.domain.usecase

import edu.ucb.project.configuracion.domain.model.ConfiguracionApp
import edu.ucb.project.configuracion.domain.repository.ConfiguracionRepository

class ObtenerConfiguracionUseCase(
    private val repository: ConfiguracionRepository
) {
    suspend operator fun invoke(): ConfiguracionApp {
        return repository.obtenerConfiguracion()
    }
}
