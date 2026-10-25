package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.camera.access.CameraAccessBindings
import by.overpas.mauth.feature.accounts.AccountsComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = AccountsScope::class,
    bindingContainers = [AccountsBindings::class, CameraAccessBindings::class],
)
interface AccountsGraph {

    val componentFactory: AccountsComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: AccountsAppDependencies,
            @Includes rootDependencies: AccountsRootDependencies,
        ): AccountsGraph
    }
}
