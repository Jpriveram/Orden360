package edu.ucb.project.lotes.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteEvent
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteViewModel
import io.ktor.http.encodeURLParameter
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DetalleLoteDestination(
    loteId: String,
    onBack: () -> Unit,
    onContactarInmobiliaria: (loteId: String, whatsappNumber: String?) -> Unit,
    viewModel: DetalleLoteViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(loteId, viewModel) {
        viewModel.emitEvent(DetalleLoteEvent.CargarLote(loteId))
    }

    DetalleLoteScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        onBack = onBack,
        onContactarInmobiliaria = {
            onContactarInmobiliaria(loteId, state.whatsappContacto)
        },
        onEscribirWhatsapp = {
            val numero = state.whatsappContacto
            if (!numero.isNullOrBlank()) {
                runCatching {
                    uriHandler.openUri(crearEnlaceWhatsapp(numero, state.lote?.titulo))
                }
            }
        }
    )
}

private fun crearEnlaceWhatsapp(numero: String, tituloLote: String?): String {
    val digitos = numero.filter { it.isDigit() }
    val mensaje = if (tituloLote.isNullOrBlank()) {
        "Hola, me interesa un terreno de Orden360"
    } else {
        "Hola, me interesa el terreno $tituloLote"
    }
    return "https://wa.me/$digitos?text=${mensaje.encodeURLParameter()}"
}
