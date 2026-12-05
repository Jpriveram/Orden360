package edu.ucb.project.perfil.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.perfil.presentation.viewmodel.PerfilDatos
import edu.ucb.project.perfil.presentation.viewmodel.PerfilEvent
import edu.ucb.project.perfil.presentation.viewmodel.PerfilViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PerfilDestination(
    datos: PerfilDatos,
    onFavoritosClick: () -> Unit,
    onConsultasClick: () -> Unit,
    onConfiguracionClick: () -> Unit,
    onNotificacionesClick: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PerfilViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Recarga las consultas al regresar al perfil (también tras un envío).
    LifecycleResumeEffect(datos, viewModel) {
        viewModel.emitEvent(PerfilEvent.CargarPerfil(datos))
        onPauseOrDispose { }
    }
    PerfilScreen(state, viewModel::emitEvent, onFavoritosClick, onConsultasClick,
        onConfiguracionClick, onNotificacionesClick, onCerrarSesion)
}
