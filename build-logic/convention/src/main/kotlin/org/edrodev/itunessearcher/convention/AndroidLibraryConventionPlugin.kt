package org.edrodev.itunessearcher.convention

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention for Android library modules (core:ui, feature presentation layers).
 * Applies the Android library plugin and the shared Android configuration.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("com.android.library")

        extensions.configure<LibraryExtension> {
            compileSdk = ProjectConfig.COMPILE_SDK
            defaultConfig {
                minSdk = ProjectConfig.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = ProjectConfig.JAVA_VERSION
                targetCompatibility = ProjectConfig.JAVA_VERSION
            }
        }

        libs.findBundle("unit-test").get().get().forEach { dependency ->
            dependencies.add("testImplementation", dependency)
        }
        dependencies.add("androidTestImplementation", dependencies.platform(libs.findLibrary("androidx-compose-bom").get()))
        libs.findBundle("android-ui-test").get().get().forEach { dependency ->
            dependencies.add("androidTestImplementation", dependency)
        }
        dependencies.add("debugImplementation", libs.findLibrary("androidx-compose-ui-test-manifest").get())
    }
}
