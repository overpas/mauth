package by.overpas.notes.feature.note.list

interface NoteListNavigator {

    fun navigateToNoteDetail(noteId: Long)

    fun navigateToAddNote()
}
