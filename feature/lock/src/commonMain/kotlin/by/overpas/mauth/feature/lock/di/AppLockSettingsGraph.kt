package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = AppLockSettingsScope::class,
    bindingContainers = [AppLockSettingsBindings::class],
)
interface AppLockSettingsGraph {

    val settingsComponentFactory: AppLockSettingsComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: LockAppDependencies,
            @Includes flowDependencies: LockFlowDependencies,
        ): AppLockSettingsGraph
    }
}
