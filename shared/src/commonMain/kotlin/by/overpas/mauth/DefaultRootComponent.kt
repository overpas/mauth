package by.overpas.mauth

import by.overpas.mauth.feature.main.menu.MainMenuComponent
import by.overpas.mauth.feature.otp.OtpComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.serialization.Serializable

interface RootComponent {

    val stack: Value<ChildStack<*, Child>>

    sealed class Child {

        class MainMenu(
            val mainMenuComponent: MainMenuComponent,
            val otpComponent: OtpComponent,
        ) : Child()

        class AddManual : Child()
    }

    interface Factory {

        fun create(context: ComponentContext): RootComponent
    }
}

@AssistedInject
internal class DefaultRootComponent(
    @Assisted context: ComponentContext,
    childFactory: RootChildFactory<Any>,
) : RootComponent, ComponentContext by context {

    @AssistedFactory
    internal abstract class Factory : RootComponent.Factory {

        abstract override fun create(context: ComponentContext): DefaultRootComponent
    }

    private val nav = StackNavigation<Config>()

    override val stack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = nav,
        serializer = Config.serializer(),
        initialStack = { listOf(Config.MainMenu) },
        childFactory = childFactory,
    )

    @Serializable
    internal sealed interface Config {

        @Serializable
        data object MainMenu : Config

        @Serializable
        data object AddManual : Config
    }
}
