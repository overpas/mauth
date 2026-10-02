package by.overpas.mauth.feature.otp.di

import by.overpas.mauth.feature.otp.OtpComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = OtpScope::class,
    bindingContainers = [OtpProviders::class, OtpBindings::class, DeleteOtpBindings::class],
)
interface OtpGraph {

    val componentFactory: OtpComponent.Factory

    @DependencyGraph.Factory
    interface Factory {

        fun create(@Includes dependencies: OtpDependencies): OtpGraph
    }
}
