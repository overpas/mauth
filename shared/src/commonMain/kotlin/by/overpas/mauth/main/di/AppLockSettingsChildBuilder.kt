package by.overpas.mauth.main.di

import by.overpas.mauth.feature.lock.di.AppLockSettingsGraph
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class AppLockSettingsChildBuilder(private val dependencies: LockAppDependencies) :
    MainFlowChildBuilder {

    override fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child =
        MainFlowComponent.Child.AppLockSettings(
            component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = mainFlowGraphProviders,
                )
                .settingsComponentFactory
                .create(componentContext),
        )
}
