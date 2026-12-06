package edu.ucb.project.consultas

import edu.ucb.project.consultas.data.repository.ConsultaRepositoryImpl
import edu.ucb.project.consultas.data.service.ConsultasApiService
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.core.network.crearHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConsultaRepositoryImplTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private val nuevaConsulta = NuevaConsulta(
        loteId = "2",
        tituloLote = "Terreno Residencial Tiquipaya",
        nombre = "Ana Pérez",
        correo = "ana@correo.com",
        telefono = "70000000",
        mensaje = "Me interesa el terreno"
    )

    private val consultaCreadaJson = """
        { "id": "15", "createdAt": "2026-12-05T10:00:00.000Z", "loteId": "2", "tituloLote": "Terreno Residencial Tiquipaya", "nombre": "Ana Pérez", "correo": "ana@correo.com", "telefono": "70000000", "mensaje": "Me interesa el terreno" }
    """.trimIndent()

    @Test
    fun enviarConsulta_haceUnPostConElJsonCorrecto_yDevuelveLaConsultaCreada() = runTest {
        var cuerpoEnviado = ""
        val engine = MockEngine { peticion ->
            cuerpoEnviado = peticion.body.toByteArray().decodeToString()
            respond(consultaCreadaJson, HttpStatusCode.Created, jsonHeaders)
        }
        val repositorio = ConsultaRepositoryImpl(ConsultasApiService(crearHttpClient(engine)))

        val resultado = repositorio.enviarConsulta(nuevaConsulta)

        val peticion = engine.requestHistory.single()
        assertEquals(HttpMethod.Post, peticion.method)
        assertTrue(peticion.url.encodedPath.endsWith("consultas"))
        assertEquals(ContentType.Application.Json, peticion.body.contentType?.withoutParameters())

        val json = Json.parseToJsonElement(cuerpoEnviado).jsonObject
        assertEquals("2", json["loteId"]?.jsonPrimitive?.content)
        assertEquals("Terreno Residencial Tiquipaya", json["tituloLote"]?.jsonPrimitive?.content)
        assertEquals("Ana Pérez", json["nombre"]?.jsonPrimitive?.content)
        assertEquals("ana@correo.com", json["correo"]?.jsonPrimitive?.content)
        assertEquals("70000000", json["telefono"]?.jsonPrimitive?.content)
        assertEquals("Me interesa el terreno", json["mensaje"]?.jsonPrimitive?.content)

        assertTrue(resultado.isSuccess)
        val consulta = resultado.getOrThrow()
        assertEquals("15", consulta.id)
        assertEquals("2", consulta.loteId)
        assertEquals("Ana Pérez", consulta.nombre)
        assertEquals("2026-12-05T10:00:00.000Z", consulta.fecha)
    }

    @Test
    fun enviarConsulta_conError500_devuelveFailure() = runTest {
        val engine = MockEngine { respond("Error", HttpStatusCode.InternalServerError) }
        val repositorio = ConsultaRepositoryImpl(ConsultasApiService(crearHttpClient(engine)))

        val resultado = repositorio.enviarConsulta(nuevaConsulta)

        assertTrue(resultado.isFailure)
    }
}
