package edu.ucb.project.configuracion.data.repository

import edu.ucb.project.configuracion.data.datasource.ClavesRemoteConfig
import edu.ucb.project.configuracion.data.datasource.RemoteConfigDataSource
import edu.ucb.project.configuracion.data.datasource.ValoresPorDefectoRemoteConfig
import edu.ucb.project.configuracion.domain.model.ConfiguracionApp
import edu.ucb.project.configuracion.domain.repository.ConfiguracionRepository

class ConfiguracionRepositoryImpl(private val dataSource: RemoteConfigDataSource) : ConfiguracionRepository {

    override suspend fun obtenerConfiguracion(): ConfiguracionApp = runCatching {
        dataSource.fetchAndActivate()
        ConfiguracionApp(
            bannerPromocion = dataSource.getString(ClavesRemoteConfig.BANNER_PROMOCION),
            whatsappContacto = dataSource.getString(ClavesRemoteConfig.WHATSAPP_CONTACTO)
                .ifBlank { ValoresPorDefectoRemoteConfig.WHATSAPP_CONTACTO }
        )
    }.getOrElse {
        ConfiguracionApp(
            bannerPromocion = ValoresPorDefectoRemoteConfig.BANNER_PROMOCION,
            whatsappContacto = ValoresPorDefectoRemoteConfig.WHATSAPP_CONTACTO
        )
    }
}
