package edu.ucb.project.configuracion.data.fake

import edu.ucb.project.configuracion.domain.model.ConfiguracionApp
import edu.ucb.project.configuracion.domain.repository.ConfiguracionRepository

class FakeConfiguracionRepository : ConfiguracionRepository {
    override suspend fun obtenerConfiguracion(): ConfiguracionApp {
        return ConfiguracionApp(
            bannerPromocion = "¡Lotes con 10% de descuento en Tiquipaya!",
            whatsappContacto = "+59176543210"
        )
    }
}
