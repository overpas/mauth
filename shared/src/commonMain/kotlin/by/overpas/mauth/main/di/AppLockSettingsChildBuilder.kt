package by.overpas.mauth.main.di

import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.feature.lock.di.LockGraph
import by.overpas.mauth.main.MainFlowComponent
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class AppLockSettingsChildBuilder(private val dependencies: LockAppDependencies) :
    MainFlowChildBuilder {

    override fun build(
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child =
        MainFlowComponent.Child.AppLockSettings(
            component = createGraphFactory<LockGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = mainFlowGraphProviders,
                )
                .settingsComponentFactory
                .create(componentContext),
        )
}
