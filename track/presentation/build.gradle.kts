plugins {
    id("itunessearcher.android.feature")
}

android {
    namespace = "org.edrodev.itunessearcher.track.presentation"
}

dependencies {
    implementation(project(":track:domain"))
}
