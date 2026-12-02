package org.edrodev.itunessearcher.track.domain.di

import org.edrodev.itunessearcher.track.domain.usecase.GetTrackUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val trackDomainModule = module {
    factoryOf(::GetTrackUseCase)
}
