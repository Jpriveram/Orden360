package edu.ucb.project.configuracion

import edu.ucb.project.configuracion.data.datasource.ClavesRemoteConfig
import edu.ucb.project.configuracion.data.datasource.RemoteConfigDataSource
import edu.ucb.project.configuracion.data.repository.ConfiguracionRepositoryImpl
import edu.ucb.project.configuracion.domain.model.ConfiguracionApp
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConfiguracionRepositoryImplTest {

    private class DataSourceQueFalla : RemoteConfigDataSource {
        override suspend fun fetchAndActivate(): Boolean = throw IllegalStateException("Firebase no disponible")
        override fun getString(key: String): String = throw IllegalStateException("Firebase no disponible")
    }

    private class DataSourceConValores(private val valores: Map<String, String>) : RemoteConfigDataSource {
        var fetchLlamado = false
        override suspend fun fetchAndActivate(): Boolean {
            fetchLlamado = true
            return true
        }
        override fun getString(key: String): String = valores[key] ?: ""
    }

    @Test
    fun obtenerConfiguracion_siFirebaseFalla_devuelveValoresPorDefecto() = runTest {
        val repositorio = ConfiguracionRepositoryImpl(DataSourceQueFalla())

        val configuracion = repositorio.obtenerConfiguracion()

        assertEquals(ConfiguracionApp(bannerPromocion = "", whatsappContacto = "+59165774144"), configuracion)
    }

    @Test
    fun obtenerConfiguracion_conValores_devuelveLosValoresDeRemoteConfig() = runTest {
        val dataSource = DataSourceConValores(
            mapOf(
                ClavesRemoteConfig.BANNER_PROMOCION to "¡Lotes con 10% de descuento en Tiquipaya!",
                ClavesRemoteConfig.WHATSAPP_CONTACTO to "+59170000000"
            )
        )

        val configuracion = ConfiguracionRepositoryImpl(dataSource).obtenerConfiguracion()

        assertTrue(dataSource.fetchLlamado)
        assertEquals("¡Lotes con 10% de descuento en Tiquipaya!", configuracion.bannerPromocion)
        assertEquals("+59170000000", configuracion.whatsappContacto)
    }

    @Test
    fun obtenerConfiguracion_conWhatsappVacio_usaElNumeroPorDefectoYRespetaBannerVacio() = runTest {
        val dataSource = DataSourceConValores(
            mapOf(
                ClavesRemoteConfig.BANNER_PROMOCION to "",
                ClavesRemoteConfig.WHATSAPP_CONTACTO to ""
            )
        )

        val configuracion = ConfiguracionRepositoryImpl(dataSource).obtenerConfiguracion()

        assertEquals("", configuracion.bannerPromocion)
        assertEquals("+59165774144", configuracion.whatsappContacto)
    }
}
