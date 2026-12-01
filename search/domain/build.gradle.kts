import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    // `api` so the shared `Track` entity is re-exported to `:search:data` and `:search:presentation`.
    api(project(":track:domain"))

    implementation(libs.kotlinx.coroutines.core)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
