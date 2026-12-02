package org.edrodev.itunessearcher.track.data.di

import org.edrodev.itunessearcher.track.data.cache.TrackCache
import org.edrodev.itunessearcher.track.data.remote.TrackApi
import org.edrodev.itunessearcher.track.data.repository.TrackRepositoryImpl
import org.edrodev.itunessearcher.track.domain.di.trackDomainModule
import org.edrodev.itunessearcher.track.domain.repository.TrackRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

val trackDataModule = module {
    includes(trackDomainModule)
    single { get<Retrofit>().create<TrackApi>() }
    singleOf(::TrackCache)
    singleOf(::TrackRepositoryImpl) bind TrackRepository::class
}
