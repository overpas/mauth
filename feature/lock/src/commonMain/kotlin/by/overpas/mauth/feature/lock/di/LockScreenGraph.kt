package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.feature.lock.LockScreenComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = LockScreenScope::class,
    bindingContainers = [LockScreenBindings::class],
)
interface LockScreenGraph {

    val lockScreenComponentFactory: LockScreenComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(@Includes dependencies: LockAppDependencies): LockScreenGraph
    }
}
