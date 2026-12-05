package edu.ucb.project.configuracion.domain.repository

import edu.ucb.project.configuracion.domain.model.ConfiguracionApp

interface ConfiguracionRepository {
    suspend fun obtenerConfiguracion(): ConfiguracionApp
}
