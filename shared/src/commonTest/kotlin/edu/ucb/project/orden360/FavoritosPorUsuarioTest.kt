package edu.ucb.project.orden360

import edu.ucb.project.favoritos.domain.FavoritosStorageMemoria
import edu.ucb.project.favoritos.domain.FavoritosStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoritosPorUsuarioTest {
    @Test
    fun cuentasIndependientesYRecuperacionAlVolver() {
        val store = FavoritosStore(FavoritosStorageMemoria(), permitirSinSesion = false)
        store.seleccionarUsuario("a@example.com")
        store.agregar("1")
        store.cerrarSesion()
        assertTrue(store.ids.value.isEmpty())
        store.seleccionarUsuario("b@example.com")
        assertTrue(store.ids.value.isEmpty())
        store.toggle("2")
        store.seleccionarUsuario(" A@EXAMPLE.COM ")
        assertEquals(setOf("1"), store.ids.value)
        assertFalse(store.esFavorito("2"))
        store.seleccionarUsuario("b@example.com")
        assertEquals(setOf("2"), store.ids.value)
    }

    @Test
    fun conservaDatosAlRecrearStore() {
        val storage = FavoritosStorageMemoria()
        val primero = FavoritosStore(storage, permitirSinSesion = false)
        primero.seleccionarUsuario("a@example.com")
        primero.agregar("1")
        primero.agregar("3")
        primero.eliminar("1")
        val nuevo = FavoritosStore(storage, permitirSinSesion = false)
        assertTrue(nuevo.ids.value.isEmpty())
        nuevo.seleccionarUsuario("a@example.com")
        assertEquals(setOf("3"), nuevo.ids.value)
    }

    @Test
    fun limpiarNoBorraOtrasCuentas() {
        val store = FavoritosStore(FavoritosStorageMemoria(), permitirSinSesion = false)
        store.seleccionarUsuario("a@example.com")
        store.agregar("1")
        store.seleccionarUsuario("b@example.com")
        store.agregar("2")
        store.limpiar()
        store.seleccionarUsuario("a@example.com")
        assertEquals(setOf("1"), store.ids.value)
        store.seleccionarUsuario("b@example.com")
        assertTrue(store.ids.value.isEmpty())
    }

    @Test
    fun sinSesionNoPermiteGuardarEnProduccion() {
        val store = FavoritosStore(FavoritosStorageMemoria(), permitirSinSesion = false)
        store.toggle("1")
        assertTrue(store.ids.value.isEmpty())
        store.seleccionarUsuario("a@example.com")
        store.agregar("2")
        store.cerrarSesion()
        store.agregar("3")
        assertTrue(store.ids.value.isEmpty())
        store.seleccionarUsuario("a@example.com")
        assertEquals(setOf("2"), store.ids.value)
    }
}
