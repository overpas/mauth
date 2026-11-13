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
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import kotlin.reflect.KClass

internal interface AppGraphProviders :
    RootDependencies,
    NoteListAppDependencies,
    NoteDetailAppDependencies,
    AddNoteAppDependencies {

    @Provides
    @IntoMap
    @ClassKey(Config.NoteList::class)
    @SingleIn(AppScope::class)
    fun noteListChildBuilder(): RootChildBuilder =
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
    @IntoMap
    @ClassKey(Config.NoteDetail::class)
    @SingleIn(AppScope::class)
    fun noteDetailChildBuilder(): RootChildBuilder =
        RootChildBuilder { config, componentContext, rootGraphProviders ->
            check(config is Config.NoteDetail)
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
        childBuilders: Map<KClass<*>, RootChildBuilder>,
    ): RootChildFactory<Config> =
        DefaultRootChildFactory(
            childBuilders = childBuilders,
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
