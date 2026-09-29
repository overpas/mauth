package by.overpas.notes.feature.note.list.di

import by.overpas.notes.feature.note.list.NoteListComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(scope = NoteListScope::class, bindingContainers = [NoteListBindings::class])
interface NoteListGraph {

    val componentFactory: NoteListComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: NoteListAppDependencies,
            @Includes rootDependencies: NoteListRootDependencies,
        ): NoteListGraph
    }
}
