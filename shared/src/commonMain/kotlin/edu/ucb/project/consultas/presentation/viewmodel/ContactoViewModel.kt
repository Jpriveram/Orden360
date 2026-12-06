
package edu.ucb.project.consultas.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.auth.domain.isValidEmail
import edu.ucb.project.auth.domain.isValidPhone
import edu.ucb.project.auth.domain.normalizePhone
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.consultas.domain.usecase.EnviarConsultaUseCase
import edu.ucb.project.lotes.domain.usecase.ObtenerLoteUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactoViewModel(
    private val obtenerLoteUseCase: ObtenerLoteUseCase,
    private val enviarConsultaUseCase: EnviarConsultaUseCase
) : ViewModel() {

    private val mutableState =
        MutableStateFlow(ContactoState())

    val state = mutableState.asStateFlow()

    private var loteIdActual: String? = null
    private var datosActuales: ContactoDatos? = null
    private var cargaJob: Job? = null

    fun emitEvent(event: ContactoEvent) {

        if (state.value.isSending) return

        when (event) {

            is ContactoEvent.CargarLote -> {
                if (loteIdActual != event.loteId || datosActuales != event.datos) {
                    loteIdActual = event.loteId
                    datosActuales = event.datos
                    mutableState.value = ContactoState(
                        nombre = event.datos?.nombre.orEmpty(),
                        correo = event.datos?.correo.orEmpty().trim(),
                        telefono = event.datos?.telefono.orEmpty(),
                        correoBloqueado = event.datos != null
                    )
                    cargarLote(event.loteId)
                }
            }

            is ContactoEvent.OnNombreChanged -> {
                mutableState.update {
                    it.copy(
                        nombre = event.value,
                        nombreError = null,
                        errorMessage = null
                    )
                }
            }

            is ContactoEvent.OnCorreoChanged -> {
                if (state.value.correoBloqueado) return
                mutableState.update {
                    it.copy(
                        correo = event.value,
                        correoError = null,
                        errorMessage = null
                    )
                }
            }

            is ContactoEvent.OnTelefonoChanged -> {
                mutableState.update {
                    it.copy(
                        telefono = event.value,
                        telefonoError = null,
                        errorMessage = null
                    )
                }
            }

            is ContactoEvent.OnMensajeChanged -> {
                mutableState.update {
                    it.copy(
                        mensaje = event.value,
                        mensajeError = null,
                        errorMessage = null
                    )
                }
            }

            ContactoEvent.EnviarConsulta -> {
                enviarConsulta()
            }

            ContactoEvent.Reintentar -> {
                loteIdActual?.let { id ->
                    cargarLote(id)
                }
            }
        }
    }

    private fun cargarLote(id: String) {

        cargaJob?.cancel()

        mutableState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                lote = null
            )
        }

        cargaJob = viewModelScope.launch {

            try {

                val lote = obtenerLoteUseCase(id)
                    .getOrThrow()
                ensureActive()

                mutableState.update {
                    it.copy(
                        lote = lote,
                        isLoading = false
                    )
                }

            } catch (cancelled: CancellationException) {

                throw cancelled

            } catch (error: Exception) {
                ensureActive()

                mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage =
                            "No se pudo cargar la información del terreno."
                    )
                }
            }
        }
    }

    private fun validarFormulario(): Boolean {

        val actual = state.value

        val nombreError =
            if (actual.nombre.isBlank()) {
                "Ingresa tu nombre completo."
            } else {
                null
            }

        val correoError =
            if (!isValidEmail(actual.correo)) {
                "Ingresa un correo electrónico válido."
            } else {
                null
            }

        val telefonoError =
            if (!isValidPhone(actual.telefono)) {
                "Ingresa un número de teléfono válido."
            } else {
                null
            }

        val mensajeError =
            if (actual.mensaje.isBlank()) {
                "Escribe un mensaje."
            } else {
                null
            }

        mutableState.update {
            it.copy(
                nombreError = nombreError,
                correoError = correoError,
                telefonoError = telefonoError,
                mensajeError = mensajeError,
                errorMessage = null
            )
        }

        return nombreError == null &&
            correoError == null &&
            telefonoError == null &&
            mensajeError == null
    }

    private fun enviarConsulta() {

        val actual = state.value

        if (
            actual.isLoading ||
            actual.isSending ||
            actual.consultaEnviada
        ) return

        val lote = actual.lote ?: return

        if (!validarFormulario()) return

        val nuevaConsulta = NuevaConsulta(
            loteId = lote.id,
            tituloLote = lote.titulo,
            nombre = actual.nombre.trim(),
            correo = actual.correo.trim(),
            telefono = normalizePhone(actual.telefono),
            mensaje = actual.mensaje.trim()
        )

        mutableState.update {
            it.copy(
                isSending = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {

            try {

                enviarConsultaUseCase(nuevaConsulta)
                    .getOrThrow()

                mutableState.update {
                    it.copy(
                        consultaEnviada = true
                    )
                }

            } catch (cancelled: CancellationException) {

                throw cancelled

            } catch (error: Exception) {

                mutableState.update {
                    it.copy(
                        errorMessage =
                            "No se pudo confirmar el envío. Inténtalo nuevamente."
                    )
                }

            } finally {

                mutableState.update {
                    it.copy(isSending = false)
                }
            }
        }
    }
}
