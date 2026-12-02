package org.edrodev.itunessearcher

import androidx.lifecycle.SavedStateHandle
import org.edrodev.itunessearcher.core.network.networkModule
import org.edrodev.itunessearcher.search.data.di.searchDataModule
import org.edrodev.itunessearcher.search.presentation.di.searchPresentationModule
import org.edrodev.itunessearcher.track.data.di.trackDataModule
import org.edrodev.itunessearcher.track.presentation.di.trackPresentationModule
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import org.junit.Test

class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `app Koin graph resolves every dependency`() {
        module {
            includes(
                networkModule,
                trackDataModule,
                trackPresentationModule,
                searchDataModule,
                searchPresentationModule,
            )
        }.verify(extraTypes = listOf(SavedStateHandle::class))
    }
}
