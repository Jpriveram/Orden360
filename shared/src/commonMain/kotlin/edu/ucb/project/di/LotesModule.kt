package edu.ucb.project.di

import edu.ucb.project.core.network.crearHttpClient
import edu.ucb.project.lotes.data.datasource.LotesRemoteDataSource
import edu.ucb.project.lotes.data.repository.LoteRepositoryImpl
import edu.ucb.project.lotes.data.service.LotesApiService
import edu.ucb.project.lotes.domain.repository.LoteRepository
import edu.ucb.project.lotes.domain.usecase.ObtenerLoteUseCase
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val lotesModule = module {
    single { crearHttpClient() }
    single<LotesRemoteDataSource> { LotesApiService(get()) }
    single<LoteRepository> { LoteRepositoryImpl(get()) }
    singleOf(::ObtenerLotesUseCase)
    singleOf(::ObtenerLoteUseCase)
}
