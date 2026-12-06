package edu.ucb.project.lotes

import edu.ucb.project.lotes.data.dto.LoteDto
import edu.ucb.project.lotes.data.mapper.toDomain
import edu.ucb.project.lotes.domain.model.Lote
import kotlin.test.Test
import kotlin.test.assertEquals

class LoteMapperTest {

    @Test
    fun toDomain_conCamposNulos_usaValoresPorDefecto() {
        val lote = LoteDto().toDomain()

        val esperado = Lote(
            id = "",
            titulo = "",
            tipo = "",
            zona = "",
            ciudad = "",
            precio = 0.0,
            superficieM2 = 0,
            estado = "",
            imagenUrl = "",
            descripcion = "",
            latitud = 0.0,
            longitud = 0.0,
            destacado = false
        )
        assertEquals(esperado, lote)
    }

    @Test
    fun toDomain_conCamposLlenos_copiaLosValores() {
        val dto = LoteDto(
            id = "8",
            titulo = "Quinta Valle Bajo",
            tipo = "Lote residencial",
            zona = "Valle Bajo",
            ciudad = "Cochabamba",
            precio = 410000.0,
            superficieM2 = 1200,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden8/800/500",
            descripcion = "Terreno amplio.",
            latitud = -17.38,
            longitud = -66.26,
            destacado = true
        )

        val lote = dto.toDomain()

        assertEquals("8", lote.id)
        assertEquals("Quinta Valle Bajo", lote.titulo)
        assertEquals(410000.0, lote.precio)
        assertEquals(1200, lote.superficieM2)
        assertEquals(-66.26, lote.longitud)
        assertEquals(true, lote.destacado)
    }
}
