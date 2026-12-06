package edu.ucb.project.favoritos.data

import edu.ucb.project.favoritos.domain.FavoritosStorage
import platform.Foundation.NSUserDefaults

class FavoritosStorageIos(
    private val preferencias: NSUserDefaults = NSUserDefaults.standardUserDefaults
) : FavoritosStorage {
    override fun leer(correo: String): Set<String> =
        preferencias.stringArrayForKey("orden360.favoritos:$correo")
            .orEmpty().filterIsInstance<String>().toSet()

    override fun guardar(correo: String, ids: Set<String>) {
        preferencias.setObject(ids.toList(), forKey = "orden360.favoritos:$correo")
    }
}
