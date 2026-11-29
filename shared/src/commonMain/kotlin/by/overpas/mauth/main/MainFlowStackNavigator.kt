package by.overpas.mauth.main

import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowGraphProviders
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value

internal interface MainFlowNavigator {

    val stack: Value<ChildStack<*, MainFlowComponent.Child>>
}

internal class MainFlowStackNavigator(
    componentContext: ComponentContext,
    mainFlowGraphProviders: MainFlowGraphProviders,
    private val childFactory: MainFlowChildFactory<Config>,
    stackNavigation: StackNavigation<Config>,
) : MainFlowNavigator {

    override val stack: Value<ChildStack<*, MainFlowComponent.Child>> =
        componentContext.childStack(
            source = stackNavigation,
            serializer = Config.serializer(),
            initialStack = { listOf(Config.Accounts) },
            handleBackButton = true,
            childFactory = { config, componentContext ->
                childFactory.create(
                    config = config,
                    componentContext = componentContext,
                    mainFlowGraphProviders = mainFlowGraphProviders,
                )
            },
        )
}
