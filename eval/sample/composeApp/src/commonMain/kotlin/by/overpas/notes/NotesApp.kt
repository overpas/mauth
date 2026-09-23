package by.overpas.notes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

@Composable
fun NotesApp(repository: NotesRepository) {
    val scope = rememberCoroutineScope()
    val notes by remember(repository) { repository.notes() }.collectAsState(emptyList())
    var openNoteId by remember { mutableStateOf<Long?>(null) }
    var isAddSheetVisible by remember { mutableStateOf(false) }

    MaterialTheme {
        val openNote = notes.firstOrNull { it.id == openNoteId }
        if (openNote == null) {
            NotesListScreen(
                notes = notes,
                onNoteClick = { openNoteId = it.id },
                onAddClick = { isAddSheetVisible = true },
            )
        } else {
            NoteDetailScreen(
                note = openNote,
                onContentChange = { scope.launch { repository.update(openNote.id, it) } },
                onBack = { openNoteId = null },
            )
        }
        if (isAddSheetVisible) {
            AddNoteSheet(
                onSave = { content ->
                    scope.launch { repository.add(content) }
                    isAddSheetVisible = false
                },
                onDismiss = { isAddSheetVisible = false },
            )
        }
    }
}
