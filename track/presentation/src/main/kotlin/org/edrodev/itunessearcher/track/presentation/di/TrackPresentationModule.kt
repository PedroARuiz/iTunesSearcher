package org.edrodev.itunessearcher.track.presentation.di

import org.edrodev.itunessearcher.track.presentation.DetailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val trackPresentationModule = module {
    viewModelOf(::DetailViewModel)
}
