package by.overpas.notes.feature.note.detail

import by.overpas.notes.feature.note.detail.di.NoteDetailRootDependencies

class FakeNoteDetailRootDependencies(
    override val noteDetailNavigator: NoteDetailNavigator = FakeNoteDetailNavigator(),
) : NoteDetailRootDependencies
