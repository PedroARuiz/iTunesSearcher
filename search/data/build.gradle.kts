plugins {
    id("itunessearcher.jvm.library")
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(project(":search:domain"))
    implementation(project(":core:network"))

    implementation(libs.kotlinx.coroutines.core)
}
