package edu.ucb.project.di

import edu.ucb.project.consultas.data.fake.FakeConsultaRepository
import edu.ucb.project.consultas.data.fake.NotificadorConsultasFalso
import edu.ucb.project.consultas.domain.NotificadorConsultas
import edu.ucb.project.consultas.domain.repository.ConsultaRepository
import edu.ucb.project.consultas.domain.usecase.EnviarConsultaUseCase
import edu.ucb.project.consultas.domain.usecase.ObtenerConsultasUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val consultasModule = module {
    single<ConsultaRepository> { FakeConsultaRepository() }
    single<NotificadorConsultas> { NotificadorConsultasFalso() }
    singleOf(::ObtenerConsultasUseCase)
    singleOf(::EnviarConsultaUseCase)
}
