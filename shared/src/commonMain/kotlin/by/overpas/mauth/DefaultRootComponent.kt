package by.overpas.mauth

import by.overpass.mauth.feature.otp.DefaultOtpComponent
import by.overpass.mauth.feature.otp.OtpComponent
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
            val otpComponent: OtpComponent,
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
                    otpComponent = DefaultOtpComponent(
                        componentContext = componentContext,
                    ),
                )
            }
        }

    @Serializable
    private sealed interface Config {

        @Serializable
        data object MainMenu : Config
    }
}
