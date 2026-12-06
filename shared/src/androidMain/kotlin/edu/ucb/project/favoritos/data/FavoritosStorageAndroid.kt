package edu.ucb.project.favoritos.data

import android.content.SharedPreferences
import edu.ucb.project.favoritos.domain.FavoritosStorage

class FavoritosStorageAndroid(
    private val preferencias: SharedPreferences
) : FavoritosStorage {
    override fun leer(correo: String): Set<String> =
        preferencias.getStringSet("favoritos:$correo", emptySet()).orEmpty().toSet()

    override fun guardar(correo: String, ids: Set<String>) {
        preferencias.edit().putStringSet("favoritos:$correo", ids.toSet()).apply()
    }
}
