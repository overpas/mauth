import Shared
import XCTest

enum EditAccountPage {

    private static let rootContainer = Node(EditAccountTags.shared.ROOT_CONTAINER)
    private static let nameField = Node(EditAccountTags.shared.NAME_FIELD)
    private static let saveButton = Node(EditAccountTags.shared.SAVE_BUTTON)

    static func typeName(_ name: String) {
        nameField.scrollTo(in: rootContainer).typeText(name)
    }

    static func clickSave() {
        saveButton.click()
    }

    static func assertSaveButtonIsEnabled() {
        saveButton.assertIsEnabled()
    }

    static func assertEditAccountRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }
}
