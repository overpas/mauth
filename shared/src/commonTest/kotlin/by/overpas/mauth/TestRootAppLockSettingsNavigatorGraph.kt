package by.overpas.mauth

import by.overpas.mauth.di.RootDependencies
import by.overpas.mauth.di.RootEntryPoint
import by.overpas.mauth.di.RootGraphProviders
import by.overpas.mauth.di.RootProviders
import by.overpas.mauth.di.RootScope
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(RootScope::class, bindingContainers = [RootProviders::class])
internal interface TestRootAppLockSettingsNavigatorGraph :
    RootEntryPoint,
    RootGraphProviders {

    fun inject(test: RootAppLockSettingsNavigatorTest)

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes rootDependencies: RootDependencies,
        ): TestRootAppLockSettingsNavigatorGraph
    }
}
