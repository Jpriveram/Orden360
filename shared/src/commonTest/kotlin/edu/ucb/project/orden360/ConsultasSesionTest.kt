package edu.ucb.project.orden360

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.consultas.data.fake.FakeConsultaRepository
import edu.ucb.project.consultas.data.fake.NotificadorConsultasFalso
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.consultas.domain.repository.ConsultaRepository
import edu.ucb.project.consultas.domain.usecase.EnviarConsultaUseCase
import edu.ucb.project.consultas.domain.usecase.ObtenerConsultasUseCase
import edu.ucb.project.consultas.presentation.viewmodel.*
import edu.ucb.project.lotes.data.fake.FakeLoteRepository
import edu.ucb.project.lotes.domain.usecase.ObtenerLoteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class ConsultasSesionTest {
    private val dispatcher = StandardTestDispatcher()
    private val modelos = mutableListOf<ViewModel>()
    private val carlos = ContactoDatos("Carlos Mendoza", "carlos@example.com", "76543210")
    private val otra = ContactoDatos("Otra cuenta", "otra@example.com", "76543211")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() {
        modelos.forEach { it.viewModelScope.cancel() }
        dispatcher.scheduler.runCurrent()
        Dispatchers.resetMain()
    }

    private fun <T : ViewModel> track(model: T): T = model.also { modelos.add(it) }
    private fun contacto(repo: ConsultaRepository) = track(ContactoViewModel(
        ObtenerLoteUseCase(FakeLoteRepository()), EnviarConsultaUseCase(repo, NotificadorConsultasFalso())
    ))
    private fun historial(repo: ConsultaRepository) = track(MisConsultasViewModel(ObtenerConsultasUseCase(repo)))
    private fun nueva(correo: String) = NuevaConsulta("1", "Lote de prueba", "Nombre", correo, "76543210", "Consulta de prueba")

    @Test
    fun autocompletaYProtegeCorreoDeSesionAlEnviar() = runTest(dispatcher) {
        val repo = FakeConsultaRepository()
        val model = contacto(repo)
        model.emitEvent(ContactoEvent.CargarLote("1", carlos))
        runCurrent()
        assertEquals(carlos.nombre, model.state.value.nombre)
        assertEquals(carlos.telefono, model.state.value.telefono)
        assertTrue(model.state.value.correoBloqueado)
        model.emitEvent(ContactoEvent.OnCorreoChanged(otra.correo))
        model.emitEvent(ContactoEvent.OnTelefonoChanged("76543212"))
        model.emitEvent(ContactoEvent.OnMensajeChanged("Deseo una visita"))
        model.emitEvent(ContactoEvent.EnviarConsulta)
        runCurrent()
        val consulta = repo.obtenerConsultas().getOrThrow().single()
        assertEquals(carlos.correo, consulta.correo)
        assertEquals("76543212", consulta.telefono)
        assertTrue(model.state.value.consultaEnviada)
        val historial = historial(repo)
        historial.emitEvent(MisConsultasEvent.Cargar(carlos.correo))
        runCurrent()
        assertEquals(listOf(consulta), historial.state.value.consultas)
    }

    @Test
    fun noSobrescribeEdicionesAlCargarMismaSesionYReiniciaAlCambiarCuenta() = runTest(dispatcher) {
        val model = contacto(FakeConsultaRepository())
        model.emitEvent(ContactoEvent.CargarLote("1", carlos))
        runCurrent()
        model.emitEvent(ContactoEvent.OnMensajeChanged("Mi borrador"))
        model.emitEvent(ContactoEvent.CargarLote("1", carlos))
        assertEquals("Mi borrador", model.state.value.mensaje)
        model.emitEvent(ContactoEvent.CargarLote("1", otra))
        runCurrent()
        assertEquals(otra.correo, model.state.value.correo)
        assertEquals(otra.nombre, model.state.value.nombre)
        assertTrue(model.state.value.mensaje.isEmpty())
    }

    @Test
    fun historialFiltraPorCorreoYNoPorCoincidenciaParcial() = runTest(dispatcher) {
        val repo = FakeConsultaRepository()
        repo.enviarConsulta(nueva(" CARLOS@example.com ")).getOrThrow()
        repo.enviarConsulta(nueva("carlos2@example.com")).getOrThrow()
        repo.enviarConsulta(nueva(otra.correo)).getOrThrow()
        val model = historial(repo)
        model.emitEvent(MisConsultasEvent.Cargar(carlos.correo))
        runCurrent()
        assertEquals("1", model.state.value.consultas.single().id)
        model.emitEvent(MisConsultasEvent.Cargar(otra.correo))
        assertTrue(model.state.value.consultas.isEmpty())
        runCurrent()
        assertEquals("3", model.state.value.consultas.single().id)
    }

    @Test
    fun historialSinSesionNoConsultaRepositorio() = runTest(dispatcher) {
        var llamadas = 0
        val repo = object : ConsultaRepository {
            override suspend fun obtenerConsultas(): Result<List<Consulta>> {
                llamadas++
                return Result.success(emptyList())
            }
            override suspend fun enviarConsulta(consulta: NuevaConsulta): Result<Consulta> = error("No esperado")
        }
        val model = historial(repo)
        model.emitEvent(MisConsultasEvent.Cargar(" "))
        runCurrent()
        assertEquals(0, llamadas)
        assertTrue(model.state.value.consultas.isEmpty())
        assertFalse(model.state.value.isLoading)
        assertNotNull(model.state.value.errorMessage)
    }

    @Test
    fun historialMuestraVacioParaCuentaSinConsultas() = runTest(dispatcher) {
        val repo = FakeConsultaRepository()
        repo.enviarConsulta(nueva(carlos.correo)).getOrThrow()
        val model = historial(repo)
        model.emitEvent(MisConsultasEvent.Cargar(otra.correo))
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertNull(model.state.value.errorMessage)
        assertTrue(model.state.value.consultas.isEmpty())
    }

    @Test
    fun historialPermiteReintentarTrasError() = runTest(dispatcher) {
        var fallar = true
        val fake = FakeConsultaRepository()
        fake.enviarConsulta(nueva(carlos.correo)).getOrThrow()
        val repo = object : ConsultaRepository by fake {
            override suspend fun obtenerConsultas(): Result<List<Consulta>> =
                if (fallar) Result.failure(IllegalStateException("Error simulado")) else fake.obtenerConsultas()
        }
        val model = historial(repo)
        model.emitEvent(MisConsultasEvent.Cargar(carlos.correo))
        runCurrent()
        assertNotNull(model.state.value.errorMessage)
        assertFalse(model.state.value.isLoading)
        fallar = false
        model.emitEvent(MisConsultasEvent.Reintentar)
        runCurrent()
        assertNull(model.state.value.errorMessage)
        assertEquals(1, model.state.value.consultas.size)
    }
}
