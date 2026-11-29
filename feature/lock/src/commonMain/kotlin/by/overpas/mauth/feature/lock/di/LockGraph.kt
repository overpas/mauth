package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = LockScope::class,
    bindingContainers = [LockSettingsBindings::class],
)
interface LockGraph {

    val settingsComponentFactory: AppLockSettingsComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: LockAppDependencies,
            @Includes rootDependencies: LockRootDependencies,
        ): LockGraph
    }
}
