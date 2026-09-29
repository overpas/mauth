package by.overpas.notes.feature.note.detail.di

import by.overpas.notes.feature.note.detail.NoteDetailComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(scope = NoteDetailScope::class, bindingContainers = [NoteDetailBindings::class])
interface NoteDetailGraph {

    val componentFactory: NoteDetailComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: NoteDetailAppDependencies,
            @Includes rootDependencies: NoteDetailRootDependencies,
        ): NoteDetailGraph
    }
}
