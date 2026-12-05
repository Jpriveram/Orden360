package edu.ucb.project.di

import edu.ucb.project.lotes.data.fake.FakeLoteRepository
import edu.ucb.project.lotes.domain.repository.LoteRepository
import edu.ucb.project.lotes.domain.usecase.ObtenerLoteUseCase
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val lotesModule = module {
    single<LoteRepository> { FakeLoteRepository() }
    singleOf(::ObtenerLotesUseCase)
    singleOf(::ObtenerLoteUseCase)
}
