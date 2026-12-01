plugins {
    id("itunessearcher.android.library")
    id("itunessearcher.compose")
}

android {
    namespace = "org.edrodev.itunessearcher.core.ui"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))

    // Exposed as `api` so both `:presentation` modules share the same design-system surface.
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)
    api(libs.coil.compose)

    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.coil.network.okhttp)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
