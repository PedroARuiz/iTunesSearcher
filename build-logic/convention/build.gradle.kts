plugins {
    `kotlin-dsl`
}

group = "org.edrodev.itunessearcher.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("jvmLibrary") {
            id = "itunessearcher.jvm.library"
            implementationClass = "org.edrodev.itunessearcher.convention.JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "itunessearcher.android.library"
            implementationClass = "org.edrodev.itunessearcher.convention.AndroidLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "itunessearcher.android.application"
            implementationClass = "org.edrodev.itunessearcher.convention.AndroidApplicationConventionPlugin"
        }
        register("compose") {
            id = "itunessearcher.compose"
            implementationClass = "org.edrodev.itunessearcher.convention.ComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "itunessearcher.android.feature"
            implementationClass = "org.edrodev.itunessearcher.convention.AndroidFeatureConventionPlugin"
        }
    }
}
