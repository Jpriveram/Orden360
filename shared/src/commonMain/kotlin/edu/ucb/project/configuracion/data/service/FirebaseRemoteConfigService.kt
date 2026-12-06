package edu.ucb.project.configuracion.data.service

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.remoteconfig.remoteConfig
import edu.ucb.project.configuracion.data.datasource.ClavesRemoteConfig
import edu.ucb.project.configuracion.data.datasource.RemoteConfigDataSource
import edu.ucb.project.configuracion.data.datasource.ValoresPorDefectoRemoteConfig
import kotlin.time.Duration

class FirebaseRemoteConfigService : RemoteConfigDataSource {

    override suspend fun fetchAndActivate(): Boolean {
        val remoteConfig = Firebase.remoteConfig
        remoteConfig.settings {
            minimumFetchInterval = Duration.ZERO
        }
        remoteConfig.setDefaults(
            ClavesRemoteConfig.BANNER_PROMOCION to ValoresPorDefectoRemoteConfig.BANNER_PROMOCION,
            ClavesRemoteConfig.WHATSAPP_CONTACTO to ValoresPorDefectoRemoteConfig.WHATSAPP_CONTACTO
        )
        return remoteConfig.fetchAndActivate()
    }

    override fun getString(key: String): String {
        return Firebase.remoteConfig.getValue(key).asString()
    }
}
