package edu.ucb.project.perfil.presentation.viewmodel

// Datos que recibiremos desde la sesión cuando esté integrada.
data class PerfilDatos(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val fotoUrl: String? = null
)

data class PerfilState(
    val datos: PerfilDatos = PerfilDatos(),
    val cantidadFavoritos: Int = 0,
    val cantidadConsultas: Int? = null,
    val isLoadingConsultas: Boolean = false,
    val errorMessage: String? = null
)
