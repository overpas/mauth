package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.feature.lock.di.LockGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class LockScreenChildBuilder(private val dependencies: LockAppDependencies) :
    LockChildBuilder {

    override fun build(
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.LockChild =
        RootComponent.LockChild(
            component = createGraphFactory<LockGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = rootGraphProviders,
                )
                .lockScreenComponentFactory
                .create(componentContext),
        )
}
