package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.feature.lock.di.LockScreenGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

internal class LockScreenChildBuilder(private val dependencies: LockAppDependencies) :
    LockChildBuilder {

    override fun build(componentContext: ComponentContext): RootComponent.Child.Lock =
        RootComponent.Child.Lock(
            component = createGraphFactory<LockScreenGraph.Factory>()
                .create(dependencies = dependencies)
                .lockScreenComponentFactory
                .create(componentContext),
        )
}
