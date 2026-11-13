package by.overpas.notes.feature.add.note.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.notes.core.strings.Res
import by.overpas.notes.core.strings.add_note_content_placeholder
import by.overpas.notes.core.strings.add_note_save_button_label
import by.overpas.notes.feature.add.note.AddNoteComponent
import by.overpas.notes.feature.add.note.AddNoteState
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddNoteUi(
    component: AddNoteComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    AddNoteContent(
        state = state,
        onContentChange = component::onContentChange,
        onSaveClick = component::onSaveClick,
        onDismiss = component::onDismiss,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddNoteContent(
    state: AddNoteState,
    onContentChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag(AddNoteTags.ROOT_CONTAINER),
    ) {
        Column(modifier = Modifier.padding(Dimens.spacingMedium)) {
            TextField(
                value = state.content,
                onValueChange = onContentChange,
                placeholder = {
                    Text(
                        text = stringResource(Res.string.add_note_content_placeholder),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(AddNoteTags.CONTENT_FIELD),
            )
            Button(
                onClick = onSaveClick,
                enabled = state.isSaveEnabled,
                modifier = Modifier
                    .padding(top = Dimens.spacingMedium)
                    .testTag(AddNoteTags.SAVE_BUTTON),
            ) {
                Text(text = stringResource(Res.string.add_note_save_button_label))
            }
        }
    }
}
