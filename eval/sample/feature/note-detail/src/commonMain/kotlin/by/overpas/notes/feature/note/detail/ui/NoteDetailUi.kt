package by.overpas.notes.feature.note.detail.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.notes.core.strings.Res
import by.overpas.notes.core.strings.note_detail_back_button_label
import by.overpas.notes.core.strings.note_detail_title
import by.overpas.notes.feature.note.detail.NoteDetailComponent
import by.overpas.notes.feature.note.detail.NoteDetailState
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoteDetailUi(
    component: NoteDetailComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    NoteDetailContent(
        state = state,
        onContentChange = component::onContentChange,
        onBackClick = component::onBackClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteDetailContent(
    state: NoteDetailState,
    onContentChange: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag(NoteDetailTags.ROOT_CONTAINER),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(Res.string.note_detail_title)) },
                navigationIcon = {
                    TextButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag(NoteDetailTags.BACK_BUTTON),
                    ) {
                        Text(text = stringResource(Res.string.note_detail_back_button_label))
                    }
                },
            )
        },
    ) { padding ->
        TextField(
            value = state.content,
            onValueChange = onContentChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(Dimens.spacingMedium)
                .testTag(NoteDetailTags.CONTENT_FIELD),
        )
    }
}
