import Shared
import XCTest

enum NoteListPage {

    private static let addButton = Node(NoteListTags.shared.ADD_BUTTON)

    static func clickAddButton() {
        addButton.click()
    }

    static func clickNote(index: Int32) {
        Node(NoteListTags.shared.note(index: index)).click()
    }

    static func assertNoteIsNotEmpty(index: Int32) {
        Node(NoteListTags.shared.note(index: index)).assertTextIsNotEmpty()
    }
}
