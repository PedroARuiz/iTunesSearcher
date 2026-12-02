package org.edrodev.itunessearcher.core.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit

/** Base URL of the public iTunes Search API. */
private const val ITUNES_BASE_URL: String = "https://itunes.apple.com/"

/**
 * Koin module providing the shared HTTP stack: a lenient [Json], an [OkHttpClient]
 * with request logging and a [Retrofit] instance pointed at the iTunes Search API.
 *
 * Feature `:data` modules consume the [Retrofit] single to create their own service
 * interfaces via `retrofit.create(...)`.
 */
val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
        }
    }

    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    single {
        val json = get<Json>()
        Retrofit.Builder()
            .baseUrl(ITUNES_BASE_URL)
            .client(get())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }
}
