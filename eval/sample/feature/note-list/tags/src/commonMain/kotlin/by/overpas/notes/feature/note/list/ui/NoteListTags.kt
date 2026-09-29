package by.overpas.notes.feature.note.list.ui

object NoteListTags {

    private const val TAG_PREFIX = "note-list"

    const val ROOT_CONTAINER = "$TAG_PREFIX-root-container"

    const val LIST = "$TAG_PREFIX-list"

    const val ADD_BUTTON = "$TAG_PREFIX-add-button"

    fun note(index: Int): String =
        "$TAG_PREFIX-note-$index"
}
