package by.overpas.mauth

import by.overpass.mauth.feature.codes.CodesComponent
import by.overpass.mauth.feature.codes.DefaultCodesComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import kotlinx.serialization.Serializable

interface RootComponent {

    val stack: Value<ChildStack<*, Child>>

    sealed class Child {

        class MainMenu(
            val codesComponent: CodesComponent,
        ) : Child()
    }
}

class DefaultRootComponent(
    context: ComponentContext,
) : RootComponent, ComponentContext by context {

    private val nav = StackNavigation<Config>()

    override val stack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = nav,
        serializer = Config.serializer(),
        initialStack = { listOf(Config.MainMenu) },
        childFactory = ::child,
    )

    private fun child(config: Config, componentContext: ComponentContext): RootComponent.Child =
        when (config) {
            is Config.MainMenu -> {
                RootComponent.Child.MainMenu(
                    codesComponent = DefaultCodesComponent(),
                )
            }
        }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object MainMenu : Config
    }
}
