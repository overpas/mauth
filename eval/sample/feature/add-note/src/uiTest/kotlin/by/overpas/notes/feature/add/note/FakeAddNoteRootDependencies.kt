package by.overpas.notes.feature.add.note

import by.overpas.notes.feature.add.note.di.AddNoteRootDependencies

class FakeAddNoteRootDependencies(
    override val addNoteNavigator: AddNoteNavigator = FakeAddNoteNavigator(),
) : AddNoteRootDependencies
