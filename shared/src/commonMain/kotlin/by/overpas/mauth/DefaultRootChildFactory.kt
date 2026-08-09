package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.RootComponent.Child.AddManual
import by.overpas.mauth.RootComponent.Child.MainMenu
import by.overpas.mauth.di.AppGraphProviders
import by.overpas.mauth.feature.main.menu.di.MainMenuGraph
import by.overpas.mauth.feature.otp.di.OtpGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

interface RootChildFactory<Config> : (Config, ComponentContext) -> RootComponent.Child

internal class DefaultRootChildFactory(
    private val appGraphProviders: AppGraphProviders,
) : RootChildFactory<Config> {

    override fun invoke(
        config: Config,
        componentContext: ComponentContext
    ): RootComponent.Child {
        return when (config) {
            is Config.MainMenu -> {
                val mainMenuGraph = createGraphFactory<MainMenuGraph.Factory>()
                    .create(
                        dependencies = appGraphProviders,
                    )
                val otpGraph = createGraphFactory<OtpGraph.Factory>()
                    .create(
                        dependencies = appGraphProviders,
                    )
                MainMenu(
                    mainMenuComponent = mainMenuGraph.componentFactory.create(componentContext),
                    otpComponent = otpGraph.componentFactory.create(componentContext),
                )
            }

            is Config.AddManual -> {
                AddManual()
            }
        }
    }
}
