plugins {
    id("itunessearcher.jvm.library")
}

dependencies {
    // `api` so the shared `Track` entity is re-exported to `:search:data` and `:search:presentation`.
    api(project(":track:domain"))

    implementation(libs.kotlinx.coroutines.core)
}
