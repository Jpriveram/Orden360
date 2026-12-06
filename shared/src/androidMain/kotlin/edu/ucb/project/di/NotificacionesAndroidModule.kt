package edu.ucb.project.di

import edu.ucb.project.consultas.domain.NotificadorConsultas
import edu.ucb.project.notificaciones.NotificadorConsultasAndroid
import org.koin.dsl.module

val notificacionesAndroidModule = module {
    single<NotificadorConsultas> { NotificadorConsultasAndroid(get()) }
}
