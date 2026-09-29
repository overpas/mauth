package by.overpas.notes.feature.note.list.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.notes.core.strings.Res
import by.overpas.notes.core.strings.note_list_title
import by.overpas.notes.feature.note.list.NoteListComponent
import by.overpas.notes.feature.note.list.NoteListState
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoteListUi(
    component: NoteListComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    NoteListContent(
        state = state,
        onNoteClick = component::onNoteClick,
        onAddClick = component::onAddClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteListContent(
    state: NoteListState,
    onNoteClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag(NoteListTags.ROOT_CONTAINER),
        topBar = { TopAppBar(title = { Text(text = stringResource(Res.string.note_list_title)) }) },
        floatingActionButton = { AddButton(onClick = onAddClick) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag(NoteListTags.LIST),
        ) {
            itemsIndexed(state.notes, key = { _, note -> note.id }) { index, note ->
                NoteRow(
                    content = note.content,
                    onClick = { onNoteClick(note.id) },
                    modifier = Modifier.testTag(NoteListTags.note(index)),
                )
            }
        }
    }
}
