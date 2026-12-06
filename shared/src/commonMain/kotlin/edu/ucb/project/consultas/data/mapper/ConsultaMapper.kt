package edu.ucb.project.consultas.data.mapper

import edu.ucb.project.consultas.data.dto.ConsultaDto
import edu.ucb.project.consultas.data.dto.NuevaConsultaDto
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta

fun ConsultaDto.toDomain(): Consulta = Consulta(
    id = id ?: "",
    loteId = loteId ?: "",
    tituloLote = tituloLote ?: "",
    nombre = nombre ?: "",
    correo = correo ?: "",
    telefono = telefono ?: "",
    mensaje = mensaje ?: "",
    fecha = createdAt ?: ""
)

fun NuevaConsulta.toDto(): NuevaConsultaDto = NuevaConsultaDto(
    loteId = loteId,
    tituloLote = tituloLote,
    nombre = nombre,
    correo = correo,
    telefono = telefono,
    mensaje = mensaje
)
