package edu.ucb.project.lotes.data.fake

import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.domain.repository.LoteRepository

class FakeLoteRepository : LoteRepository {

    private val lotes = listOf(
        Lote(
            id = "1",
            titulo = "Condominio Los Ceibos",
            tipo = "Lote residencial",
            zona = "Tiquipaya",
            ciudad = "Cochabamba",
            precio = 345000.0,
            superficieM2 = 520,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden1/800/500",
            descripcion = "Lote en condominio cerrado con seguridad, áreas verdes y todos los servicios básicos.",
            latitud = -17.3380,
            longitud = -66.2150,
            destacado = true
        ),
        Lote(
            id = "2",
            titulo = "Terreno Residencial Tiquipaya",
            tipo = "Lote residencial",
            zona = "Tiquipaya",
            ciudad = "Cochabamba",
            precio = 185000.0,
            superficieM2 = 450,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden2/800/500",
            descripcion = "Excelente oportunidad de inversión en uno de los sectores con mayor plusvalía de Cochabamba. Terreno plano con agua, luz y alcantarillado.",
            latitud = -17.3410,
            longitud = -66.2080,
            destacado = true
        ),
        Lote(
            id = "3",
            titulo = "Lote Urbano Sacaba",
            tipo = "Lote urbano",
            zona = "Sacaba",
            ciudad = "Cochabamba",
            precio = 120000.0,
            superficieM2 = 350,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden3/800/500",
            descripcion = "Lote urbano cerca de la avenida principal, ideal para vivienda familiar.",
            latitud = -17.3980,
            longitud = -66.0400,
            destacado = true
        ),
        Lote(
            id = "4",
            titulo = "Terreno en Esquina Colcapirhua",
            tipo = "Lote residencial",
            zona = "Valle Bajo",
            ciudad = "Cochabamba",
            precio = 230000.0,
            superficieM2 = 500,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden4/800/500",
            descripcion = "Terreno en esquina con doble frente, apto para vivienda o comercio.",
            latitud = -17.3870,
            longitud = -66.2380,
            destacado = false
        ),
        Lote(
            id = "5",
            titulo = "Lote Familiar Quillacollo",
            tipo = "Lote residencial",
            zona = "Quillacollo",
            ciudad = "Cochabamba",
            precio = 98000.0,
            superficieM2 = 300,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden5/800/500",
            descripcion = "Lote en zona tranquila, a pocas cuadras de la plaza principal.",
            latitud = -17.3920,
            longitud = -66.2780,
            destacado = false
        ),
        Lote(
            id = "6",
            titulo = "Terreno Vista Cerro Sacaba",
            tipo = "Lote residencial",
            zona = "Sacaba",
            ciudad = "Cochabamba",
            precio = 160000.0,
            superficieM2 = 420,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden6/800/500",
            descripcion = "Terreno con vista panorámica al cerro, acceso asfaltado.",
            latitud = -17.4050,
            longitud = -66.0300,
            destacado = false
        ),
        Lote(
            id = "7",
            titulo = "Lote Zona Sur Comercial",
            tipo = "Lote comercial",
            zona = "Zona Sur",
            ciudad = "Cochabamba",
            precio = 275000.0,
            superficieM2 = 600,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden7/800/500",
            descripcion = "Amplio lote sobre avenida, apto para comercio o depósito.",
            latitud = -17.4300,
            longitud = -66.1500,
            destacado = false
        ),
        Lote(
            id = "8",
            titulo = "Quinta Valle Bajo",
            tipo = "Lote residencial",
            zona = "Valle Bajo",
            ciudad = "Cochabamba",
            precio = 410000.0,
            superficieM2 = 1200,
            estado = "EN VENTA",
            imagenUrl = "https://picsum.photos/seed/orden8/800/500",
            descripcion = "Terreno amplio ideal para quinta o casa de campo, con pozo de agua propio.",
            latitud = -17.3800,
            longitud = -66.2600,
            destacado = true
        )
    )

    override suspend fun obtenerLotes(): Result<List<Lote>> {
        return Result.success(lotes)
    }

    override suspend fun obtenerLote(id: String): Result<Lote> {
        val lote = lotes.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el lote con id $id"))
        return Result.success(lote)
    }
}
