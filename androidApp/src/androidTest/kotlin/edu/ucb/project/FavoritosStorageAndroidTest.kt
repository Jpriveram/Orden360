package edu.ucb.project

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import edu.ucb.project.favoritos.data.FavoritosStorageAndroid
import edu.ucb.project.favoritos.domain.FavoritosStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoritosStorageAndroidTest {
    @Test
    fun preferenciasConservanFavoritosSeparadosPorCuenta() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "orden360_favoritos_test"
        val prefs = context.getSharedPreferences(nombre, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            val store = FavoritosStore(FavoritosStorageAndroid(prefs), permitirSinSesion = false)
            store.seleccionarUsuario("a@example.com")
            store.agregar("1")
            store.cerrarSesion()
            store.seleccionarUsuario("b@example.com")
            assertTrue(store.ids.value.isEmpty())
            store.agregar("2")
            val nuevo = FavoritosStore(
                FavoritosStorageAndroid(context.getSharedPreferences(nombre, Context.MODE_PRIVATE)),
                permitirSinSesion = false
            )
            nuevo.seleccionarUsuario("a@example.com")
            assertEquals(setOf("1"), nuevo.ids.value)
            nuevo.seleccionarUsuario("b@example.com")
            assertEquals(setOf("2"), nuevo.ids.value)
        } finally {
            prefs.edit().clear().commit()
        }
    }
}
