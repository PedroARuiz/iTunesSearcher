plugins {
    id("itunessearcher.jvm.library")
}

dependencies {
    // Exposed as `api` so feature `:data` modules get the HTTP stack transitively.
    api(libs.retrofit)
    api(libs.okhttp)
    api(libs.kotlinx.serialization.json)

    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit.kotlinx.serialization.converter)
}
