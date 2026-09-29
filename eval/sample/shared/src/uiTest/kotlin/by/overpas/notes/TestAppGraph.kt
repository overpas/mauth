package by.overpas.notes

import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.core.db.di.DbProviders
import by.overpas.notes.di.AppEntryPoint
import by.overpas.notes.di.AppGraphProviders
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides

@DependencyGraph(AppScope::class, excludes = [DbProviders::class])
internal interface TestAppGraph :
    AppEntryPoint,
    AppGraphProviders {

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(@Provides notesDb: NotesDb): TestAppGraph
    }
}
