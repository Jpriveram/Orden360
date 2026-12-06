package edu.ucb.project.di

import edu.ucb.project.configuracion.data.datasource.RemoteConfigDataSource
import edu.ucb.project.configuracion.data.repository.ConfiguracionRepositoryImpl
import edu.ucb.project.configuracion.data.service.FirebaseRemoteConfigService
import edu.ucb.project.configuracion.domain.repository.ConfiguracionRepository
import edu.ucb.project.configuracion.domain.usecase.ObtenerConfiguracionUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val configuracionModule = module {
    single<RemoteConfigDataSource> { FirebaseRemoteConfigService() }
    single<ConfiguracionRepository> { ConfiguracionRepositoryImpl(get()) }
    singleOf(::ObtenerConfiguracionUseCase)
}
