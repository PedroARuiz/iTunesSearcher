package org.edrodev.itunessearcher.convention

import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/**
 * Central place for the SDK and Java levels shared across every module, so a bump happens
 * in a single location. Android config is applied per concrete extension in the plugins,
 * since AGP 9's base `CommonExtension` no longer exposes `defaultConfig`/`compileOptions`.
 */
internal object ProjectConfig {
    const val COMPILE_SDK = 37
    const val MIN_SDK = 31
    const val TARGET_SDK = 37
    val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_17
}

/**
 * Accessor for the `libs` version catalog from inside convention plugins, where the
 * type-safe `libs.*` accessors are not generated.
 */
internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")
