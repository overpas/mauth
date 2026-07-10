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

        class Codes(
            val component: CodesComponent,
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
        initialStack = { listOf(Config.Codes) },
        childFactory = ::child,
    )

    private fun child(config: Config, componentContext: ComponentContext): RootComponent.Child =
        when (config) {
            is Config.Codes -> {
                RootComponent.Child.Codes(
                    component = DefaultCodesComponent(),
                )
            }
        }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object Codes : Config

    }
}
