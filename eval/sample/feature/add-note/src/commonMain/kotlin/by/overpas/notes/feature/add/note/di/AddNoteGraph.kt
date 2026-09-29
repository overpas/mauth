package by.overpas.notes.feature.add.note.di

import by.overpas.notes.feature.add.note.AddNoteComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(scope = AddNoteScope::class, bindingContainers = [AddNoteBindings::class])
interface AddNoteGraph {

    val componentFactory: AddNoteComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: AddNoteAppDependencies,
            @Includes rootDependencies: AddNoteRootDependencies,
        ): AddNoteGraph
    }
}
