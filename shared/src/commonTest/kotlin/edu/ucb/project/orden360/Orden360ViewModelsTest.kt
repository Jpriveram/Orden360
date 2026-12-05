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
import edu.ucb.project.consultas.presentation.viewmodel.ContactoEvent
import edu.ucb.project.consultas.presentation.viewmodel.ContactoViewModel
import edu.ucb.project.favoritos.domain.FavoritosStore
import edu.ucb.project.favoritos.presentation.viewmodel.FavoritosEvent
import edu.ucb.project.favoritos.presentation.viewmodel.FavoritosViewModel
import edu.ucb.project.lotes.data.fake.FakeLoteRepository
import edu.ucb.project.lotes.domain.usecase.ObtenerLoteUseCase
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import edu.ucb.project.perfil.presentation.viewmodel.PerfilDatos
import edu.ucb.project.perfil.presentation.viewmodel.PerfilEvent
import edu.ucb.project.perfil.presentation.viewmodel.PerfilViewModel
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
class Orden360ViewModelsTest {
    private val dispatcher = StandardTestDispatcher()
    private val modelos = mutableListOf<ViewModel>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() {
        modelos.forEach { it.viewModelScope.cancel() }
        dispatcher.scheduler.runCurrent()
        Dispatchers.resetMain()
    }

    private fun <T : ViewModel> track(model: T): T = model.also { modelos.add(it) }

    private fun contacto(repository: ConsultaRepository) = track(ContactoViewModel(
        ObtenerLoteUseCase(FakeLoteRepository()),
        EnviarConsultaUseCase(repository, NotificadorConsultasFalso())
    ))

    private fun llenar(model: ContactoViewModel, correo: String = "carlos@correo.com") {
        model.emitEvent(ContactoEvent.OnNombreChanged(" Carlos Mendoza "))
        model.emitEvent(ContactoEvent.OnCorreoChanged(correo))
        model.emitEvent(ContactoEvent.OnTelefonoChanged("+591 7654-3210"))
        model.emitEvent(ContactoEvent.OnMensajeChanged("Quiero coordinar una visita."))
    }

    @Test
    fun favoritosFiltraYEliminaLotes() = runTest(dispatcher) {
        val store = FavoritosStore()
        store.agregar("1")
        store.agregar("2")
        val model = track(FavoritosViewModel(ObtenerLotesUseCase(FakeLoteRepository()), store))
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertEquals(setOf("1", "2"), model.state.value.lotes.map { it.id }.toSet())
        model.emitEvent(FavoritosEvent.EliminarFavorito("1"))
        runCurrent()
        assertEquals(listOf("2"), model.state.value.lotes.map { it.id })
        store.toggle("2")
        runCurrent()
        assertTrue(model.state.value.lotes.isEmpty())
    }

    @Test
    fun contactoRechazaCamposVacios() = runTest(dispatcher) {
        val repo = FakeConsultaRepository()
        val model = contacto(repo)
        model.emitEvent(ContactoEvent.CargarLote("2"))
        runCurrent()
        assertEquals("2", model.state.value.lote?.id)
        model.emitEvent(ContactoEvent.EnviarConsulta)
        runCurrent()
        with(model.state.value) {
            assertNotNull(nombreError)
            assertNotNull(correoError)
            assertNotNull(telefonoError)
            assertNotNull(mensajeError)
            assertFalse(consultaEnviada)
        }
        assertTrue(repo.obtenerConsultas().getOrThrow().isEmpty())
    }

    @Test
    fun contactoEnviaUnaSolaConsultaYNormalizaDatos() = runTest(dispatcher) {
        val repo = FakeConsultaRepository()
        val model = contacto(repo)
        model.emitEvent(ContactoEvent.CargarLote("2"))
        runCurrent()
        llenar(model)
        model.emitEvent(ContactoEvent.EnviarConsulta)
        model.emitEvent(ContactoEvent.EnviarConsulta)
        runCurrent()
        assertTrue(model.state.value.consultaEnviada)
        assertFalse(model.state.value.isSending)
        val consulta = repo.obtenerConsultas().getOrThrow().single()
        assertEquals("2", consulta.loteId)
        assertEquals("Carlos Mendoza", consulta.nombre)
        assertEquals("+59176543210", consulta.telefono)
        model.emitEvent(ContactoEvent.EnviarConsulta)
        runCurrent()
        assertEquals(1, repo.obtenerConsultas().getOrThrow().size)
    }

    @Test
    fun contactoMuestraErrorCuandoFallaElEnvio() = runTest(dispatcher) {
        val repo = object : ConsultaRepository {
            override suspend fun obtenerConsultas(): Result<List<Consulta>> = Result.success(emptyList())
            override suspend fun enviarConsulta(consulta: NuevaConsulta): Result<Consulta> =
                Result.failure(IllegalStateException("Error simulado"))
        }
        val model = contacto(repo)
        model.emitEvent(ContactoEvent.CargarLote("2"))
        runCurrent()
        llenar(model)
        model.emitEvent(ContactoEvent.EnviarConsulta)
        runCurrent()
        assertNotNull(model.state.value.errorMessage)
        assertFalse(model.state.value.consultaEnviada)
        assertFalse(model.state.value.isSending)
    }

    @Test
    fun perfilActualizaFavoritosYConsultasDelCorreo() = runTest(dispatcher) {
        val store = FavoritosStore()
        store.agregar("1")
        store.agregar("2")
        val repo = FakeConsultaRepository()
        val perfil = track(PerfilViewModel(ObtenerConsultasUseCase(repo), store))
        val datos = PerfilDatos(nombre = "Carlos Mendoza", correo = "carlos@correo.com")
        perfil.emitEvent(PerfilEvent.CargarPerfil(datos))
        runCurrent()
        assertEquals(2, perfil.state.value.cantidadFavoritos)
        assertEquals(0, perfil.state.value.cantidadConsultas)
        store.eliminar("1")
        runCurrent()
        assertEquals(1, perfil.state.value.cantidadFavoritos)

        val model = contacto(repo)
        model.emitEvent(ContactoEvent.CargarLote("2"))
        runCurrent()
        llenar(model)
        model.emitEvent(ContactoEvent.EnviarConsulta)
        runCurrent()
        assertTrue(model.state.value.consultaEnviada)
        repo.enviarConsulta(NuevaConsulta("1", "Otro lote", "Otro usuario", "otro@correo.com", "76543210", "Consulta" )).getOrThrow()
        perfil.emitEvent(PerfilEvent.CargarPerfil(datos))
        runCurrent()
        assertEquals(1, perfil.state.value.cantidadConsultas)
    }
}
