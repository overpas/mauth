package by.overpas.mauth.main.di

import by.overpas.mauth.feature.edit.di.EditAccountAppDependencies
import by.overpas.mauth.feature.edit.di.EditAccountGraph
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class EditAccountChildBuilder(private val dependencies: EditAccountAppDependencies) :
    MainFlowChildBuilder {

    override fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child {
        check(config is Config.EditAccount)
        return MainFlowComponent.Child.EditAccount(
            component = createGraphFactory<EditAccountGraph.Factory>()
                .create(
                    accountId = config.accountId,
                    dependencies = dependencies,
                    flowDependencies = mainFlowGraphProviders,
                )
                .componentFactory
                .create(componentContext),
        )
    }
}
