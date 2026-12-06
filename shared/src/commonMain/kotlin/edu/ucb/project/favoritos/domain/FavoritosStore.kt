package edu.ucb.project.favoritos.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Operaciones síncronas desde el hilo de UI, compartidas por los ViewModels. */
class FavoritosStore(
    private val almacenamiento: FavoritosStorage = FavoritosStorageMemoria(),
    // Conserva el comportamiento de los tests/preview que construyen el store sin sesión.
    private val permitirSinSesion: Boolean = true
) {
    private var correoActivo: String? = null
    private val mutableIds = MutableStateFlow<Set<String>>(emptySet())
    val ids = mutableIds.asStateFlow()

    fun seleccionarUsuario(correo: String) {
        val clave = correo.trim().lowercase()
        if (clave.isEmpty()) {
            cerrarSesion()
            return
        }
        if (correoActivo == clave) return
        correoActivo = clave
        mutableIds.value = almacenamiento.leer(clave).toSet()
    }

    fun cerrarSesion() {
        correoActivo = null
        mutableIds.value = emptySet()
    }

    fun agregar(id: String) = actualizar { it + id }

    fun eliminar(id: String) = actualizar { it - id }

    fun toggle(id: String) = actualizar { favoritos ->
        if (id in favoritos) favoritos - id else favoritos + id
    }

    fun esFavorito(id: String): Boolean = id in ids.value

    /** Elimina únicamente los favoritos de la cuenta activa. */
    fun limpiar() = actualizar { emptySet() }

    private fun actualizar(transformar: (Set<String>) -> Set<String>) {
        val correo = correoActivo
        if (correo == null && !permitirSinSesion) return
        val nuevos = transformar(mutableIds.value)
        if (correo != null) almacenamiento.guardar(correo, nuevos)
        mutableIds.value = nuevos
    }
}
