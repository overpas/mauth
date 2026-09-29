package by.overpas.notes

import by.overpas.notes.di.RootDependencies
import by.overpas.notes.di.RootEntryPoint
import by.overpas.notes.di.RootGraphProviders
import by.overpas.notes.di.RootProviders
import by.overpas.notes.di.RootScope
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(RootScope::class, bindingContainers = [RootProviders::class])
internal interface TestRootNavigationGraph :
    RootEntryPoint,
    RootGraphProviders {

    fun inject(test: RootNoteListNavigatorTest)

    fun inject(test: RootNoteDetailNavigatorTest)

    fun inject(test: RootAddNoteNavigatorTest)

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes rootDependencies: RootDependencies,
        ): TestRootNavigationGraph
    }
}
