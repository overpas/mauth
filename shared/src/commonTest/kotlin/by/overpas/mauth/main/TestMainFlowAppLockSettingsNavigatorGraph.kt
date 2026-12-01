package by.overpas.mauth.main

import by.overpas.mauth.core.account.result.AccountResultBindings
import by.overpas.mauth.main.di.MainFlowDependencies
import by.overpas.mauth.main.di.MainFlowEntryPoint
import by.overpas.mauth.main.di.MainFlowGraphProviders
import by.overpas.mauth.main.di.MainFlowProviders
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(
    MainFlowScope::class,
    bindingContainers = [MainFlowProviders::class, AccountResultBindings::class],
)
internal interface TestMainFlowAppLockSettingsNavigatorGraph :
    MainFlowEntryPoint,
    MainFlowGraphProviders {

    fun inject(test: MainFlowAppLockSettingsNavigatorTest)

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes mainFlowDependencies: MainFlowDependencies,
        ): TestMainFlowAppLockSettingsNavigatorGraph
    }
}
