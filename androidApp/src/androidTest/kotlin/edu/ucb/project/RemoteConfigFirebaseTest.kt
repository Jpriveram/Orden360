package edu.ucb.project

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.ucb.project.configuracion.data.datasource.ClavesRemoteConfig
import edu.ucb.project.configuracion.data.repository.ConfiguracionRepositoryImpl
import edu.ucb.project.configuracion.data.service.FirebaseRemoteConfigService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemoteConfigFirebaseTest {

    @Test
    fun remoteConfig_leeLosValoresPublicadosEnFirebase(): Unit = runBlocking {
        val servicio = FirebaseRemoteConfigService()

        servicio.fetchAndActivate()
        val banner = servicio.getString(ClavesRemoteConfig.BANNER_PROMOCION)
        val whatsapp = servicio.getString(ClavesRemoteConfig.WHATSAPP_CONTACTO)
        Log.i("RemoteConfigFirebaseTest", "banner_promocion=$banner | whatsapp_contacto=$whatsapp")

        assertTrue("banner_promocion llegó vacío: no se leyó el valor publicado en Firebase", banner.isNotBlank())
        assertTrue("whatsapp_contacto llegó vacío", whatsapp.isNotBlank())

        val configuracion = ConfiguracionRepositoryImpl(servicio).obtenerConfiguracion()
        assertEquals(banner, configuracion.bannerPromocion)
        assertEquals(whatsapp, configuracion.whatsappContacto)
    }
}
