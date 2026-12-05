package edu.ucb.project.di

import edu.ucb.project.configuracion.data.fake.FakeConfiguracionRepository
import edu.ucb.project.configuracion.domain.repository.ConfiguracionRepository
import edu.ucb.project.configuracion.domain.usecase.ObtenerConfiguracionUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val configuracionModule = module {
    single<ConfiguracionRepository> { FakeConfiguracionRepository() }
    singleOf(::ObtenerConfiguracionUseCase)
}
