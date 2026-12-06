package edu.ucb.project.di


import android.content.Context
import edu.ucb.project.favoritos.data.FavoritosStorageAndroid
import edu.ucb.project.favoritos.domain.FavoritosStorage
import edu.ucb.project.config.AppDatabase
import edu.ucb.project.config.getDatabaseBuilder
import org.koin.core.module.Module
import org.koin.dsl.module


actual fun platformModule(): Module = module {
    single<FavoritosStorage> {
        FavoritosStorageAndroid(
            get<Context>().getSharedPreferences("orden360_favoritos", Context.MODE_PRIVATE)
        )
    }

    single<AppDatabase> {
        getDatabaseBuilder(get()).build()
    }
}
