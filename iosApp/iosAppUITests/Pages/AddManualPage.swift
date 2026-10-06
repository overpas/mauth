import Shared
import XCTest

enum AddManualPage {

    private static let rootContainer = Node(AddManualTags.shared.ROOT_CONTAINER)
    private static let nameField = Node(AddManualTags.shared.NAME_FIELD)
    private static let issuerField = Node(AddManualTags.shared.ISSUER_FIELD)
    private static let secretField = Node(AddManualTags.shared.SECRET_FIELD)
    private static let saveButton = Node(AddManualTags.shared.SAVE_BUTTON)

    static func typeName(_ name: String) {
        nameField.typeText(name)
    }

    static func typeIssuer(_ issuer: String) {
        issuerField.typeText(issuer)
    }

    static func typeSecret(_ secret: String) {
        secretField.typeText(secret)
    }

    static func clickSave() {
        saveButton.click()
    }

    static func assertSaveButtonIsEnabled() {
        saveButton.assertIsEnabled()
    }

    static func assertAddManualRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }
}
