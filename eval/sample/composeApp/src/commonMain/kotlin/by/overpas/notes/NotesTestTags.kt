package by.overpas.notes

object NotesTestTags {

    const val NOTES_LIST = "notes_list"
    const val ADD_NOTE_BUTTON = "add_note_button"
    const val NEW_NOTE_FIELD = "new_note_field"
    const val SAVE_NOTE_BUTTON = "save_note_button"
    const val NOTE_CONTENT_FIELD = "note_content_field"
    const val BACK_BUTTON = "back_button"

    fun noteItem(id: Long): String =
        "note_item_$id"
}
