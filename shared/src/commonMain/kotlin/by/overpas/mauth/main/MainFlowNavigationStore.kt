package by.overpas.mauth.main

import by.overpas.mauth.main.di.MainFlowGraphProviders
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import kotlinx.serialization.Serializable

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

    @Serializable
    internal sealed interface Config {

        @Serializable
        data object Accounts : Config

        @Serializable
        data object AddManual : Config

        @Serializable
        data object Scan : Config

        @Serializable
        data object Import : Config

        @Serializable
        data class EditAccount(val accountId: String) : Config

        @Serializable
        data object Export : Config

        @Serializable
        data object GoogleDriveSync : Config

        @Serializable
        data object AppLockSettings : Config
    }
}
