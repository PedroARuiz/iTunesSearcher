plugins {
    id("itunessearcher.jvm.library")
}

dependencies {
    // Exposed as `api` so feature `:data` modules get the HTTP stack transitively.
    api(libs.retrofit)
    api(libs.okhttp)
    api(libs.kotlinx.serialization.json)
    api(libs.koin.core)

    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit.kotlinx.serialization.converter)
}
