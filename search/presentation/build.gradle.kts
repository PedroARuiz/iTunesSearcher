plugins {
    id("itunessearcher.android.feature")
}

android {
    namespace = "org.edrodev.itunessearcher.search.presentation"
}

dependencies {
    // `:search:domain` re-exports `:track:domain`, so the `Track` entity is available here too.
    implementation(project(":search:domain"))
}
