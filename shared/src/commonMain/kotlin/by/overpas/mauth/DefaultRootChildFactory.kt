package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.deps.OtpDependenciesGraph
import by.overpass.mauth.feature.otp.di.OtpGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraph
import dev.zacsweers.metro.createGraphFactory

interface RootChildFactory<Config> : (Config, ComponentContext) -> RootComponent.Child

@Inject
internal class DefaultRootChildFactory : RootChildFactory<Config> {

    override fun invoke(
        config: Config,
        componentContext: ComponentContext
    ): RootComponent.Child {
        return when (config) {
            is Config.MainMenu -> {
                val otpGraph = createGraphFactory<OtpGraph.Factory>()
                    .create(
                        componentContext = componentContext,
                        dependencies = createGraph<OtpDependenciesGraph>(),
                    )
                RootComponent.Child.MainMenu(
                    otpComponent = otpGraph.component,
                )
            }
        }
    }
}
