package org.edrodev.itunessearcher.convention

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Convention for feature presentation modules.
 *
 * Builds on the Android library + Compose conventions and bundles the dependencies every
 * presentation layer needs (design system, Compose tooling, ViewModel, Navigation, Koin,
 * coroutines), so a feature module only declares its own `:domain` dependency.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("itunessearcher.android.library")
                apply("itunessearcher.compose")
            }

            val composeBom = dependencies.platform(libs.findLibrary("androidx-compose-bom").get())

            dependencies.add("implementation", project(":core:ui"))
            dependencies.add("implementation", composeBom)
            libs.findBundle("feature").get().get().forEach { dependency ->
                dependencies.add("implementation", dependency)
            }
            dependencies.add("implementation", libs.findLibrary("androidx-compose-ui-tooling-preview").get())
            dependencies.add("debugImplementation", libs.findLibrary("androidx-compose-ui-tooling").get())
        }
    }
}
