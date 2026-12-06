package edu.ucb.project.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoute {

    @Serializable
    data object Filtros : NavRoute()

    @Serializable
    data object Favoritos : NavRoute()

    @Serializable
    data object Perfil : NavRoute()

    @Serializable
    data object MisConsultas : NavRoute()

    @Serializable
    data class DetalleLote(
        val loteId: String
    ) : NavRoute()

    @Serializable
    data class Contacto(
        val loteId: String
    ) : NavRoute()

    @Serializable
    data class Catalogo(
        val zona: String? = null,
        val idsFiltrados: String? = null
    ) : NavRoute()

    @Serializable
    data object Inicio : NavRoute()
    @Serializable
    data object Welcome : NavRoute()

    @Serializable
    data object Register : NavRoute()


    @Serializable
    object UserSearch: NavRoute()

    @Serializable
    object LogIn: NavRoute()

    @Serializable
    object ExchangeRateList: NavRoute()

    @Serializable
    object ExchangeRateAdd: NavRoute()
}
