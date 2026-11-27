package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.LockScreenComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = LockScope::class,
    bindingContainers = [LockBindings::class],
)
interface LockGraph {

    val settingsComponentFactory: AppLockSettingsComponent.Factory

    val lockScreenComponentFactory: LockScreenComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: LockAppDependencies,
            @Includes rootDependencies: LockRootDependencies,
        ): LockGraph
    }
}
