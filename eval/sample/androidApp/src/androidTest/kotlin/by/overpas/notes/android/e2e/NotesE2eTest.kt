package by.overpas.notes.android.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.notes.android.MainActivity
import by.overpas.notes.feature.add.note.ui.AddNotePage
import by.overpas.notes.feature.note.detail.ui.NoteDetailPage
import by.overpas.notes.feature.note.list.ui.NoteListPage
import com.atiurin.ultron.allure.step.step
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class NotesE2eTest {

    @Test
    fun noteIsListedAfterItIsAdded() =
        runE2eTest<MainActivity> {
            step("Click Add button") {
                NoteListPage.clickAddButton()
            }

            step("Enter note content") {
                AddNotePage.typeContent("Buy milk")
            }

            step("Click Save button") {
                AddNotePage.clickSave()
            }

            step("Assert non-empty note is listed") {
                NoteListPage.assertNoteIsNotEmpty(index = 0)
            }
        }

    @Test
    fun noteIsListedAfterItIsEdited() =
        runE2eTest<MainActivity> {
            step("Add a note") {
                NoteListPage.clickAddButton()
                AddNotePage.typeContent("Draft")
                AddNotePage.clickSave()
            }

            step("Open the note") {
                NoteListPage.clickNote(index = 0)
            }

            step("Replace note content") {
                NoteDetailPage.replaceContent("Final")
            }

            step("Click Back button") {
                NoteDetailPage.clickBack()
            }

            step("Assert non-empty note is listed") {
                NoteListPage.assertNoteIsNotEmpty(index = 0)
            }
        }
}
