package by.overpas.mauth.feature.edit.di

import by.overpas.mauth.feature.edit.EditAccountComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(scope = EditAccountScope::class, bindingContainers = [EditAccountBindings::class])
interface EditAccountGraph {

    val componentFactory: EditAccountComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Provides @EditedAccountId accountId: String,
            @Includes dependencies: EditAccountAppDependencies,
            @Includes flowDependencies: EditAccountFlowDependencies,
        ): EditAccountGraph
    }
}
