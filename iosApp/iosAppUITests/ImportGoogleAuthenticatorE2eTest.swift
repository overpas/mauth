import XCTest

final class ImportGoogleAuthenticatorE2eTest: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
        XCUIApplication().resetAuthorizationStatus(for: .camera)
    }

    func testTransferScannerShowsNoticeAfterItOpens() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuImportItemIsDisplayed()
        }

        step("Click Import from another app") {
            AccountsPage.clickAddMenuImportItem()
            ImportPage.assertPickIsDisplayed()
        }

        step("Click Google Authenticator") {
            ImportPage.clickPickGoogleItem()
            ImportPage.assertStepsAreDisplayed()
        }

        step("Click Scan transfer codes") {
            ImportPage.clickStepsScanButton()
            ImportPage.assertCameraRationaleIsDisplayed()
            ImportPage.clickCameraRationaleConfirmButton()
            CameraPermissionAlert.allow()
            ImportPage.assertScannerIsDisplayed()
        }

        step("Assert scanner shows a notice") {
            ImportPage.assertScannerNoticeIsNotEmpty()
        }
    }
}
