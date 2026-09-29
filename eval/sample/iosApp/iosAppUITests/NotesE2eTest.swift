import XCTest

final class NotesE2eTest: XCTestCase {

    func testNoteIsListedAfterItIsAdded() {
        XCUIApplication().launch()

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
            NoteListPage.assertNoteIsNotEmpty(index: 0)
        }
    }

    func testNoteIsListedAfterItIsEdited() {
        XCUIApplication().launch()

        step("Add a note") {
            NoteListPage.clickAddButton()
            AddNotePage.typeContent("Draft")
            AddNotePage.clickSave()
        }

        step("Open the note") {
            NoteListPage.clickNote(index: 0)
        }

        step("Replace note content") {
            NoteDetailPage.replaceContent("Final")
        }

        step("Click Back button") {
            NoteDetailPage.clickBack()
        }

        step("Assert non-empty note is listed") {
            NoteListPage.assertNoteIsNotEmpty(index: 0)
        }
    }
}
