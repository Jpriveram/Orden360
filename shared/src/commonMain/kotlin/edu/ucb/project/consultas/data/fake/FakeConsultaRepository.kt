package edu.ucb.project.consultas.data.fake

import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.domain.model.NuevaConsulta
import edu.ucb.project.consultas.domain.repository.ConsultaRepository

class FakeConsultaRepository : ConsultaRepository {

    private val consultas = mutableListOf<Consulta>()
    private var siguienteId = 1

    override suspend fun obtenerConsultas(): Result<List<Consulta>> {
        return Result.success(consultas.toList())
    }

    override suspend fun enviarConsulta(consulta: NuevaConsulta): Result<Consulta> {
        val creada = Consulta(
            id = (siguienteId++).toString(),
            loteId = consulta.loteId,
            tituloLote = consulta.tituloLote,
            nombre = consulta.nombre,
            correo = consulta.correo,
            telefono = consulta.telefono,
            mensaje = consulta.mensaje,
            fecha = "2026-12-05"
        )
        consultas.add(creada)
        return Result.success(creada)
    }
}
