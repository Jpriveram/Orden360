package edu.ucb.project.di

import edu.ucb.project.register.presentation.viewmodel.RegisterViewModel
import org.koin.core.module.dsl.viewModelOf

import org.koin.dsl.module
import edu.ucb.project.login.presentation.viewmodel.LoginViewModel
import edu.ucb.project.user_search.presentation.viewmodel.UserSearchViewModel
import edu.ucb.project.weather.presentation.viewmodel.WeatherViewModel
import edu.ucb.project.exchangerate.presentation.viewmodel.ExchangeRateViewModel
import edu.ucb.project.exchangerate.presentation.viewmodel.ExchangeViewModel
import edu.ucb.project.favoritos.domain.FavoritosStore
import edu.ucb.project.favoritos.presentation.viewmodel.FavoritosViewModel
import edu.ucb.project.consultas.presentation.viewmodel.ContactoViewModel
import edu.ucb.project.consultas.presentation.viewmodel.MisConsultasViewModel
import edu.ucb.project.perfil.presentation.viewmodel.PerfilViewModel
import edu.ucb.project.lotes.presentation.viewmodel.FiltrosViewModel
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteViewModel
import edu.ucb.project.lotes.presentation.viewmodel.InicioViewModel
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoViewModel
val presentationModule = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::UserSearchViewModel)
    viewModelOf(::ExchangeRateViewModel)
    viewModelOf(::ExchangeViewModel)

    single { FavoritosStore(get(), permitirSinSesion = false) }
    viewModelOf(::FavoritosViewModel)

    viewModelOf(::ContactoViewModel)
    viewModelOf(::MisConsultasViewModel)

    viewModelOf(::PerfilViewModel)
    viewModelOf(::FiltrosViewModel)
    viewModelOf(::DetalleLoteViewModel)
    viewModelOf(::InicioViewModel)
    viewModelOf(::CatalogoViewModel)
}
