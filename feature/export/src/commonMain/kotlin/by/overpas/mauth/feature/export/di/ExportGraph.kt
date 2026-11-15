package by.overpas.mauth.feature.export.di

import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.export.session.ExportSessionStoreFactory
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = ExportScope::class,
    bindingContainers = [ExportBindings::class],
)
interface ExportGraph {

    val componentFactory: ExportComponent.Factory

    val sessionStoreFactory: ExportSessionStoreFactory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: ExportAppDependencies,
            @Includes rootDependencies: ExportRootDependencies,
        ): ExportGraph
    }
}
