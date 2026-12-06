package edu.ucb.project.di

import edu.ucb.project.consultas.data.datasource.ConsultasRemoteDataSource
import edu.ucb.project.consultas.data.fake.NotificadorConsultasFalso
import edu.ucb.project.consultas.data.repository.ConsultaRepositoryImpl
import edu.ucb.project.consultas.data.service.ConsultasApiService
import edu.ucb.project.consultas.domain.NotificadorConsultas
import edu.ucb.project.consultas.domain.repository.ConsultaRepository
import edu.ucb.project.consultas.domain.usecase.EnviarConsultaUseCase
import edu.ucb.project.consultas.domain.usecase.ObtenerConsultasUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val consultasModule = module {
    single<ConsultasRemoteDataSource> { ConsultasApiService(get()) }
    single<ConsultaRepository> { ConsultaRepositoryImpl(get()) }
    single<NotificadorConsultas> { NotificadorConsultasFalso() }
    singleOf(::ObtenerConsultasUseCase)
    singleOf(::EnviarConsultaUseCase)
}
