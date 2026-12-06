package edu.ucb.project.lotes.data.mapper

import edu.ucb.project.lotes.data.dto.LoteDto
import edu.ucb.project.lotes.domain.model.Lote

fun LoteDto.toDomain(): Lote = Lote(
    id = id ?: "",
    titulo = titulo ?: "",
    tipo = tipo ?: "",
    zona = zona ?: "",
    ciudad = ciudad ?: "",
    precio = precio ?: 0.0,
    superficieM2 = superficieM2 ?: 0,
    estado = estado ?: "",
    imagenUrl = imagenUrl ?: "",
    descripcion = descripcion ?: "",
    latitud = latitud ?: 0.0,
    longitud = longitud ?: 0.0,
    destacado = destacado ?: false
)
