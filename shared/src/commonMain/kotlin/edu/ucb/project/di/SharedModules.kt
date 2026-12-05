package edu.ucb.project.di

import org.koin.core.module.Module

fun sharedModule(): List<Module> = listOf(
    platformModule(),
    dataModule,
    presentationModule,
    domainModule,
    lotesModule,
    consultasModule,
    configuracionModule
)