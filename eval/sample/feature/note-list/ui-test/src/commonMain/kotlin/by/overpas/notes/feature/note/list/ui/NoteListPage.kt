package by.overpas.notes.feature.note.list.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.notes.feature.note.list.NoteListComponent
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click

object NoteListPage {

    private val addButton = hasTestTag(NoteListTags.ADD_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: NoteListComponent) {
        setContent {
            NoteListUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun clickAddButton() {
        addButton.click()
    }

    fun clickNote(index: Int) {
        hasTestTag(NoteListTags.note(index)).click()
    }

    fun assertNoteTextEquals(
        index: Int,
        text: String,
    ) {
        hasTestTag(NoteListTags.note(index))
            .assertIsDisplayed()
            .assertTextEquals(text)
    }

    fun assertNoteIsNotEmpty(index: Int) {
        (hasTestTag(NoteListTags.note(index)) and textIsNotEmpty()).assertExists()
    }
}
