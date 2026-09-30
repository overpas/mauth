package by.overpas.notes.di

import by.overpas.notes.DefaultRootChildFactory
import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.RootChildBuilder
import by.overpas.notes.RootChildFactory
import by.overpas.notes.RootComponent
import by.overpas.notes.RootSheetChildFactory
import by.overpas.notes.feature.add.note.di.AddNoteAppDependencies
import by.overpas.notes.feature.add.note.di.AddNoteGraph
import by.overpas.notes.feature.note.detail.di.NoteDetailAppDependencies
import by.overpas.notes.feature.note.detail.di.NoteDetailGraph
import by.overpas.notes.feature.note.list.di.NoteListAppDependencies
import by.overpas.notes.feature.note.list.di.NoteListGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory

internal interface AppGraphProviders :
    RootDependencies,
    NoteListAppDependencies,
    NoteDetailAppDependencies,
    AddNoteAppDependencies {

    @Provides
    @SingleIn(AppScope::class)
    fun noteListChildBuilder(): RootChildBuilder<Config.NoteList> =
        RootChildBuilder { _, componentContext, rootGraphProviders ->
            RootComponent.Child.NoteList(
                component = createGraphFactory<NoteListGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @SingleIn(AppScope::class)
    fun noteDetailChildBuilder(): RootChildBuilder<Config.NoteDetail> =
        RootChildBuilder { config, componentContext, rootGraphProviders ->
            RootComponent.Child.NoteDetail(
                component = createGraphFactory<NoteDetailGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext, config.noteId),
            )
        }

    @Provides
    @SingleIn(AppScope::class)
    fun rootChildFactory(
        noteListChildBuilder: RootChildBuilder<Config.NoteList>,
        noteDetailChildBuilder: RootChildBuilder<Config.NoteDetail>,
    ): RootChildFactory<Config> =
        DefaultRootChildFactory(
            noteListChildBuilder = noteListChildBuilder,
            noteDetailChildBuilder = noteDetailChildBuilder,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun rootSheetChildFactory(): RootSheetChildFactory =
        RootSheetChildFactory { _, componentContext, rootGraphProviders ->
            RootComponent.SheetChild.AddNote(
                component = createGraphFactory<AddNoteGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
