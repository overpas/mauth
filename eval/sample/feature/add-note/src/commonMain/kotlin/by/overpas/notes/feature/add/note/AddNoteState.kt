package by.overpas.notes.feature.add.note

data class AddNoteState(
    val content: String = "",
    val isSaveEnabled: Boolean = false,
)
