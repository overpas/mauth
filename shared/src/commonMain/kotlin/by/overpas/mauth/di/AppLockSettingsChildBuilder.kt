package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.feature.lock.di.LockGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class AppLockSettingsChildBuilder(private val dependencies: LockAppDependencies) :
    RootChildBuilder {

    override fun build(
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child =
        RootComponent.Child.AppLockSettings(
            component = createGraphFactory<LockGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = rootGraphProviders,
                )
                .settingsComponentFactory
                .create(componentContext),
        )
}
