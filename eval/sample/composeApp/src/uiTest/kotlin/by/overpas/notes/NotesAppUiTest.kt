package by.overpas.notes

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.notes.db.Note
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NotesAppUiTest : NotesTestBase() {

    @Test
    fun existingNotesAreListed() =
        runComposeUiTest {
            setContent { NotesApp(FakeNotesRepository(listOf(Note(1L, "Buy milk")))) }

            onNodeWithTag(NotesTestTags.noteItem(1L)).assertIsDisplayed()
            onNodeWithText("Buy milk").assertIsDisplayed()
        }

    @Test
    fun noteAddedFromBottomSheetAppearsInList() =
        runComposeUiTest {
            setContent { NotesApp(FakeNotesRepository()) }

            onNodeWithTag(NotesTestTags.ADD_NOTE_BUTTON).performClick()
            onNodeWithTag(NotesTestTags.NEW_NOTE_FIELD).performTextInput("Call mum")
            onNodeWithTag(NotesTestTags.SAVE_NOTE_BUTTON).performClick()

            waitUntil { onAllNodesWithText("Call mum").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Call mum").assertIsDisplayed()
        }

    @Test
    fun editedNoteIsShownInList() =
        runComposeUiTest {
            setContent { NotesApp(FakeNotesRepository(listOf(Note(1L, "Draft")))) }

            onNodeWithTag(NotesTestTags.noteItem(1L)).performClick()
            onNodeWithTag(NotesTestTags.NOTE_CONTENT_FIELD).assertTextEquals("Draft")
            onNodeWithTag(NotesTestTags.NOTE_CONTENT_FIELD).performTextReplacement("Final")
            onNodeWithTag(NotesTestTags.BACK_BUTTON).performClick()

            onNodeWithText("Final").assertIsDisplayed()
        }
}
