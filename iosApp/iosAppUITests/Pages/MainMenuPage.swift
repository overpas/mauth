import Shared
import XCTest

enum MainMenuPage {

    private static let rootContainer = Node(MainMenuTags.shared.ROOT_CONTAINER)
    private static let addButton = Node(MainMenuTags.shared.ADD_BUTTON)

    static func clickAddButton() {
        addButton.click()
    }

    static func assertMainMenuRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    static func assertAddButtonIsDisplayed() {
        addButton.assertIsDisplayed()
    }
}
