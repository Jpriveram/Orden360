package edu.ucb.project.favoritos.domain

/** Almacenamiento local de IDs, separado por correo normalizado. */
interface FavoritosStorage {
    fun leer(correo: String): Set<String>
    fun guardar(correo: String, ids: Set<String>)
}

/** Implementación sin dependencias de plataforma, útil para pruebas. */
class FavoritosStorageMemoria : FavoritosStorage {
    private val cuentas = mutableMapOf<String, Set<String>>()

    override fun leer(correo: String): Set<String> =
        cuentas[correo].orEmpty().toSet()

    override fun guardar(correo: String, ids: Set<String>) {
        cuentas[correo] = ids.toSet()
    }
}
