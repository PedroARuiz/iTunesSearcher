package org.edrodev.itunessearcher.search.presentation.di

import org.edrodev.itunessearcher.search.presentation.SearchViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val searchPresentationModule = module {
    viewModelOf(::SearchViewModel)
}
