import Shared
import XCTest

enum AddNotePage {

    private static let contentField = Node(AddNoteTags.shared.CONTENT_FIELD)
    private static let saveButton = Node(AddNoteTags.shared.SAVE_BUTTON)

    static func typeContent(_ content: String) {
        contentField.typeText(content)
    }

    static func clickSave() {
        saveButton.click()
    }
}
