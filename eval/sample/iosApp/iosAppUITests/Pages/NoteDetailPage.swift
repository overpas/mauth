import Shared
import XCTest

enum NoteDetailPage {

    private static let contentField = Node(NoteDetailTags.shared.CONTENT_FIELD)
    private static let backButton = Node(NoteDetailTags.shared.BACK_BUTTON)

    static func replaceContent(_ content: String) {
        contentField.replaceText(content)
    }

    static func clickBack() {
        backButton.click()
    }
}
