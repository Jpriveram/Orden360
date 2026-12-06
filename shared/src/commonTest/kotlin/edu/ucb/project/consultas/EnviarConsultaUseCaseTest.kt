package edu.ucb.project.consultas

import edu.ucb.project.consultas.domain.NotificadorConsultas
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.consultas.domain.repository.ConsultaRepository
import edu.ucb.project.consultas.domain.usecase.EnviarConsultaUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class EnviarConsultaUseCaseTest {

    private class RepositorioFalso(private val resultado: Result<Consulta>) : ConsultaRepository {
        var enviadas = 0

        override suspend fun obtenerConsultas(): Result<List<Consulta>> = Result.success(emptyList())

        override suspend fun enviarConsulta(consulta: NuevaConsulta): Result<Consulta> {
            enviadas++
            return resultado
        }
    }

    private class NotificadorQueCuenta : NotificadorConsultas {
        val titulos = mutableListOf<String>()

        override fun consultaEnviada(tituloLote: String) {
            titulos.add(tituloLote)
        }
    }

    private val nuevaConsulta = NuevaConsulta(
        loteId = "2",
        tituloLote = "Terreno Residencial Tiquipaya",
        nombre = "Ana Pérez",
        correo = "ana@correo.com",
        telefono = "70000000",
        mensaje = "Me interesa el terreno"
    )

    private val consultaCreada = Consulta(
        id = "15",
        loteId = "2",
        tituloLote = "Terreno Residencial Tiquipaya",
        nombre = "Ana Pérez",
        correo = "ana@correo.com",
        telefono = "70000000",
        mensaje = "Me interesa el terreno",
        fecha = "2026-12-05T10:00:00.000Z"
    )

    @Test
    fun envioExitosoNotificaUnaVezConElTituloDelLote() = runTest {
        val esperado = Result.success(consultaCreada)
        val repositorio = RepositorioFalso(esperado)
        val notificador = NotificadorQueCuenta()
        val useCase = EnviarConsultaUseCase(repositorio, notificador)

        val resultado = useCase(nuevaConsulta)

        assertEquals(1, repositorio.enviadas)
        assertEquals(listOf("Terreno Residencial Tiquipaya"), notificador.titulos)
        assertEquals(esperado, resultado)
        assertEquals(consultaCreada, resultado.getOrNull())
    }

    @Test
    fun envioFallidoNoNotificaYDevuelveFallo() = runTest {
        val error = IllegalStateException("Sin conexión")
        val repositorio = RepositorioFalso(Result.failure(error))
        val notificador = NotificadorQueCuenta()
        val useCase = EnviarConsultaUseCase(repositorio, notificador)

        val resultado = useCase(nuevaConsulta)

        assertEquals(1, repositorio.enviadas)
        assertEquals(0, notificador.titulos.size)
        assertTrue(resultado.isFailure)
        assertSame(error, resultado.exceptionOrNull())
    }
}
