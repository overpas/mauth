package by.overpas.mauth.feature.otp.di

import by.overpas.mauth.feature.otp.OtpComponent
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(
    scope = OtpScope::class,
    bindingContainers = [OtpProviders::class, OtpBindings::class],
)
interface OtpGraph {

    val component: OtpComponent

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes dependencies: OtpDependencies,
        ): OtpGraph
    }
}
