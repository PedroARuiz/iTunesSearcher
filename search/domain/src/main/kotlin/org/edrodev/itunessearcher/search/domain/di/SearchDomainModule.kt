package org.edrodev.itunessearcher.search.domain.di

import org.edrodev.itunessearcher.search.domain.usecase.SearchTracksUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val searchDomainModule = module {
    factoryOf(::SearchTracksUseCase)
}
