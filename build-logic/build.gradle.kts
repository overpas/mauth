import org.gradle.plugin.use.PluginDependency

plugins {
    `kotlin-dsl`
}

dependencies {
    // Exposes the `libs` version catalog to the precompiled script plugins
    // via the generated `LibrariesForLibs` accessor.
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

    // Plugin markers so the precompiled script plugins can apply these by id.
    // Versions come solely from the version catalog.
    implementation(libs.plugins.kotlinMultiplatform.toDep())
    implementation(libs.plugins.androidMultiplatformLibrary.toDep())
    implementation(libs.plugins.composeMultiplatform.toDep())
    implementation(libs.plugins.composeCompiler.toDep())
}

fun Provider<PluginDependency>.toDep() = map {
    "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}"
}
