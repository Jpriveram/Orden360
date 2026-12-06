package edu.ucb.project.perfil.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.consultas.domain.usecase.ObtenerConsultasUseCase
import edu.ucb.project.favoritos.domain.FavoritosStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val obtenerConsultasUseCase: ObtenerConsultasUseCase,
    private val favoritosStore: FavoritosStore
) : ViewModel() {

    private val mutableState = MutableStateFlow(PerfilState())
    private var cargaJob: Job? = null

    val state = combine(mutableState, favoritosStore.ids) { perfil, ids ->
        perfil.copy(cantidadFavoritos = ids.size)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PerfilState(cantidadFavoritos = favoritosStore.ids.value.size)
    )

    fun emitEvent(event: PerfilEvent) {
        when (event) {
            is PerfilEvent.CargarPerfil -> cargarPerfil(event.datos)
            PerfilEvent.Reintentar -> cargarPerfil(mutableState.value.datos)
        }
    }

    private fun cargarPerfil(datos: PerfilDatos) {
        cargaJob?.cancel()
        val correo = datos.correo.trim()

        mutableState.update {
            it.copy(
                datos = datos,
                cantidadConsultas = null,
                isLoadingConsultas = correo.isNotBlank(),
                errorMessage = null
            )
        }

        // Sin un correo de sesión no mostramos consultas de otros usuarios.
        if (correo.isBlank()) return

        cargaJob = viewModelScope.launch {
            try {
                val consultas = obtenerConsultasUseCase().getOrThrow()
                ensureActive()

                // MockAPI no autoriza por usuario: el filtro es solo para la demo.
                // Un backend de producción debe aplicar autorización por cuenta.
                val cantidad = consultas.count {
                    it.correo.trim().equals(correo, ignoreCase = true)
                }

                mutableState.update {
                    it.copy(
                        cantidadConsultas = cantidad,
                        isLoadingConsultas = false
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ensureActive()
                mutableState.update {
                    it.copy(
                        isLoadingConsultas = false,
                        errorMessage = "No se pudieron cargar tus consultas."
                    )
                }
            }
        }
    }
}
