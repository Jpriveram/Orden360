package edu.ucb.project.di

import edu.ucb.project.favoritos.data.FavoritosStorageIos
import edu.ucb.project.favoritos.domain.FavoritosStorage
import edu.ucb.project.consultas.data.fake.NotificadorConsultasFalso
import edu.ucb.project.consultas.domain.NotificadorConsultas
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<FavoritosStorage> { FavoritosStorageIos() }
    single<NotificadorConsultas> { NotificadorConsultasFalso() }
}
