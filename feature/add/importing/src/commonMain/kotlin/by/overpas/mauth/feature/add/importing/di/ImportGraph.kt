package by.overpas.mauth.feature.add.importing.di

import by.overpas.mauth.core.camera.access.CameraAccessBindings
import by.overpas.mauth.feature.add.importing.ImportComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = ImportScope::class,
    bindingContainers = [ImportBindings::class, CameraAccessBindings::class],
)
interface ImportGraph {

    val componentFactory: ImportComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: ImportAppDependencies,
            @Includes rootDependencies: ImportRootDependencies,
        ): ImportGraph
    }
}
