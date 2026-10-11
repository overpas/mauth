import Shared
import XCTest

enum AddManualPage {

    private static let rootContainer = Node(AddManualTags.shared.ROOT_CONTAINER)
    private static let banner = Node(AddManualTags.shared.BANNER)
    private static let nameField = Node(AddManualTags.shared.NAME_FIELD)
    private static let issuerField = Node(AddManualTags.shared.ISSUER_FIELD)
    private static let secretField = Node(AddManualTags.shared.SECRET_FIELD)
    private static let additionalPropertiesLabel = Node(AddManualTags.shared.ADDITIONAL_PROPERTIES_LABEL)
    private static let hotpTypeOption = Node(AddManualTags.shared.TYPE_OPTION_HOTP)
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

    static func clickAdditionalProperties() {
        additionalPropertiesLabel.click()
    }

    static func clickHotpType() {
        hotpTypeOption.click()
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

    static func assertBannerIsDisplayed() {
        banner.assertIsDisplayed()
    }

    static func assertBannerIsNotDisplayed() {
        banner.assertDoesNotExist()
    }
}
