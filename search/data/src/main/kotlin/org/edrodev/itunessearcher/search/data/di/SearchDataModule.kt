package org.edrodev.itunessearcher.search.data.di

import org.edrodev.itunessearcher.search.data.cache.SearchCache
import org.edrodev.itunessearcher.search.data.remote.SearchApi
import org.edrodev.itunessearcher.search.data.repository.SearchRepositoryImpl
import org.edrodev.itunessearcher.search.domain.di.searchDomainModule
import org.edrodev.itunessearcher.search.domain.repository.SearchRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

val searchDataModule = module {
    includes(searchDomainModule)
    single { get<Retrofit>().create<SearchApi>() }
    singleOf(::SearchCache)
    singleOf(::SearchRepositoryImpl) bind SearchRepository::class
}
