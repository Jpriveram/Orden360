package edu.ucb.project.lotes

import edu.ucb.project.core.network.crearHttpClient
import edu.ucb.project.lotes.data.repository.LoteRepositoryImpl
import edu.ucb.project.lotes.data.service.LotesApiService
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoteRepositoryImplTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private val dosLotesJson = """
        [
          { "id": "1", "titulo": "Condominio Los Ceibos", "tipo": "Lote residencial", "zona": "Tiquipaya", "ciudad": "Cochabamba", "precio": 345000, "superficieM2": 520, "estado": "EN VENTA", "imagenUrl": "https://picsum.photos/seed/orden1/800/500", "descripcion": "Lote en condominio cerrado.", "latitud": -17.338, "longitud": -66.215, "destacado": true },
          { "id": "3", "titulo": "Lote Urbano Sacaba", "tipo": "Lote urbano", "zona": "Sacaba", "ciudad": "Cochabamba", "precio": 120000, "superficieM2": 350, "estado": "EN VENTA", "imagenUrl": "https://picsum.photos/seed/orden3/800/500", "descripcion": "Lote urbano.", "latitud": -17.398, "longitud": -66.04, "destacado": false }
        ]
    """.trimIndent()

    private val unLoteJson = """
        { "id": "1", "titulo": "Condominio Los Ceibos", "tipo": "Lote residencial", "zona": "Tiquipaya", "ciudad": "Cochabamba", "precio": 345000, "superficieM2": 520, "estado": "EN VENTA", "imagenUrl": "https://picsum.photos/seed/orden1/800/500", "descripcion": "Lote en condominio cerrado.", "latitud": -17.338, "longitud": -66.215, "destacado": true }
    """.trimIndent()

    private fun crearRepositorio(engine: MockEngine) = LoteRepositoryImpl(LotesApiService(crearHttpClient(engine)))

    @Test
    fun obtenerLotes_conDosLotes_devuelveDosLotesMapeados() = runTest {
        val engine = MockEngine { respond(dosLotesJson, HttpStatusCode.OK, jsonHeaders) }

        val resultado = crearRepositorio(engine).obtenerLotes()

        assertTrue(resultado.isSuccess)
        val lotes = resultado.getOrThrow()
        assertEquals(2, lotes.size)
        assertEquals("1", lotes[0].id)
        assertEquals("Condominio Los Ceibos", lotes[0].titulo)
        assertEquals("Tiquipaya", lotes[0].zona)
        assertEquals(345000.0, lotes[0].precio)
        assertEquals(520, lotes[0].superficieM2)
        assertEquals(-17.338, lotes[0].latitud)
        assertTrue(lotes[0].destacado)
        assertEquals("Lote Urbano Sacaba", lotes[1].titulo)
        assertEquals(false, lotes[1].destacado)
    }

    @Test
    fun obtenerLotes_conError500_devuelveFailure() = runTest {
        val engine = MockEngine { respond("Error", HttpStatusCode.InternalServerError) }

        val resultado = crearRepositorio(engine).obtenerLotes()

        assertTrue(resultado.isFailure)
    }

    @Test
    fun obtenerLote_pideLaRutaLotesConId() = runTest {
        val engine = MockEngine { respond(unLoteJson, HttpStatusCode.OK, jsonHeaders) }

        val resultado = crearRepositorio(engine).obtenerLote("1")

        val peticion = engine.requestHistory.single()
        assertEquals(HttpMethod.Get, peticion.method)
        assertTrue(peticion.url.encodedPath.endsWith("lotes/1"))
        assertEquals("Condominio Los Ceibos", resultado.getOrThrow().titulo)
    }
}
