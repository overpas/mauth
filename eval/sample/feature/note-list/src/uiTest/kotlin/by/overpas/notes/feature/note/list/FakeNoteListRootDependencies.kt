package by.overpas.notes.feature.note.list

import by.overpas.notes.feature.note.list.di.NoteListRootDependencies

class FakeNoteListRootDependencies(
    override val noteListNavigator: NoteListNavigator = FakeNoteListNavigator(),
) : NoteListRootDependencies
