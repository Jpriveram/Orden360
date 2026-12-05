package edu.ucb.project.favoritos.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FavoritosStore {

    private val mutableIds =
        MutableStateFlow<Set<String>>(emptySet())

    val ids = mutableIds.asStateFlow()

    fun agregar(id: String) {
        mutableIds.update { it + id }
    }

    fun eliminar(id: String) {
        mutableIds.update { it - id }
    }

    fun toggle(id: String) {
        mutableIds.update { favoritos ->
            if (id in favoritos) {
                favoritos - id
            } else {
                favoritos + id
            }
        }
    }

    fun esFavorito(id: String): Boolean {
        return id in ids.value
    }

    fun limpiar() {
        mutableIds.value = emptySet()
    }
}