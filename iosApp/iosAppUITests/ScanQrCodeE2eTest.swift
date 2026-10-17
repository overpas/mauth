import XCTest

final class ScanQrCodeE2eTest: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
        XCUIApplication().resetAuthorizationStatus(for: .camera)
    }

    func testScannerShowsCameraErrorWhenCameraIsAllowed() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuScanItemIsDisplayed()
        }

        step("Click Scan QR code") {
            AccountsPage.clickAddMenuScanItem()
            AccountsPage.assertCameraRationaleIsDisplayed()
        }

        step("Click Use the camera") {
            AccountsPage.clickCameraRationaleConfirmButton()
            CameraPermissionAlert.allow()
            ScanPage.assertRootContainerIsDisplayed()
        }

        step("Assert camera error is displayed") {
            ScanPage.assertTitleIsNotEmpty()
            ScanPage.assertNoticeIsNotEmpty()
        }
    }

    func testCameraOffSheetIsDisplayedWhenCameraIsDenied() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuScanItemIsDisplayed()
        }

        step("Click Scan QR code") {
            AccountsPage.clickAddMenuScanItem()
            AccountsPage.assertCameraRationaleIsDisplayed()
        }

        step("Click Use the camera and deny") {
            AccountsPage.clickCameraRationaleConfirmButton()
            CameraPermissionAlert.deny()
            AccountsPage.assertCameraOffIsDisplayed()
        }
    }

    func testManualScreenOpensFromTheScanner() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuScanItemIsDisplayed()
        }

        step("Click Scan QR code") {
            AccountsPage.clickAddMenuScanItem()
            AccountsPage.assertCameraRationaleIsDisplayed()
            AccountsPage.clickCameraRationaleConfirmButton()
            CameraPermissionAlert.allow()
            ScanPage.assertRootContainerIsDisplayed()
        }

        step("Click Enter manually") {
            ScanPage.clickEnterManuallyButton()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }
    }
}
