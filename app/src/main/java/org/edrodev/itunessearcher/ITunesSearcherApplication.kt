package org.edrodev.itunessearcher

import android.app.Application
import org.edrodev.itunessearcher.core.network.networkModule
import org.edrodev.itunessearcher.search.data.di.searchDataModule
import org.edrodev.itunessearcher.search.presentation.di.searchPresentationModule
import org.edrodev.itunessearcher.track.data.di.trackDataModule
import org.edrodev.itunessearcher.track.presentation.di.trackPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ITunesSearcherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ITunesSearcherApplication)
            modules(
                networkModule,
                trackDataModule,
                trackPresentationModule,
                searchDataModule,
                searchPresentationModule,
            )
        }
    }
}
