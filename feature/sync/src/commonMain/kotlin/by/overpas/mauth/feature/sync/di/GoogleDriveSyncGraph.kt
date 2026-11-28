package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = GoogleDriveSyncScope::class,
    bindingContainers = [GoogleDriveSyncBindings::class],
)
interface GoogleDriveSyncGraph {

    val componentFactory: GoogleDriveSyncComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: GoogleDriveSyncAppDependencies,
            @Includes rootDependencies: GoogleDriveSyncRootDependencies,
        ): GoogleDriveSyncGraph
    }
}
