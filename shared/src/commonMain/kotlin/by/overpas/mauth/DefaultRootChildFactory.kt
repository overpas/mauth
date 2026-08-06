package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.AppGraphProviders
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
                val otpGraph = createGraphFactory<OtpGraph.Factory>()
                    .create(
                        dependencies = appGraphProviders,
                    )
                RootComponent.Child.MainMenu(
                    otpComponent = otpGraph.componentFactory.create(componentContext),
                )
            }
        }
    }
}
