package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncAppDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class GoogleDriveSyncChildBuilder(
    private val dependencies: GoogleDriveSyncAppDependencies,
) : RootChildBuilder {

    override fun build(
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child {
        val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
            .create(
                dependencies = dependencies,
                rootDependencies = rootGraphProviders,
            )
        return RootComponent.Child.GoogleDriveSync(
            component = graph.componentFactory.create(componentContext),
        )
    }
}
