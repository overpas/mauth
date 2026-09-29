package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.di.RootDependencies

internal class FakeRootDependencies(
    override val rootChildFactory: RootChildFactory<Config> = RootChildFactory { config, _, _ ->
        when (config) {
            Config.NoteList -> RootComponent.Child.NoteList(FakeNoteListComponent())
            is Config.NoteDetail -> RootComponent.Child.NoteDetail(FakeNoteDetailComponent())
        }
    },
    override val rootSheetChildFactory: RootSheetChildFactory = RootSheetChildFactory { _, _, _ ->
        RootComponent.SheetChild.AddNote(FakeAddNoteComponent())
    },
) : RootDependencies
