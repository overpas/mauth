package by.overpas.mauth.main

import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowGraphProviders
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value

internal class MainFlowNavigationStore(
    componentContext: ComponentContext,
    mainFlowGraphProviders: MainFlowGraphProviders,
    childFactory: MainFlowChildFactory<Config>,
    stackNavigation: StackNavigation<Config>,
) {

    val stack: Value<ChildStack<*, MainFlowComponent.Child>> =
        componentContext.childStack(
            source = stackNavigation,
            serializer = Config.serializer(),
            initialStack = { listOf(Config.Accounts) },
            handleBackButton = true,
            childFactory = { config, childContext ->
                childFactory.create(
                    config = config,
                    componentContext = childContext,
                    mainFlowGraphProviders = mainFlowGraphProviders,
                )
            },
        )
}
