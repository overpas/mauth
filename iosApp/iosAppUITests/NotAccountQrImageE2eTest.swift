import XCTest

final class NotAccountQrImageE2eTest: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
    }

    func testNotAnAccountSheetShowsForOtherQrCode() throws {
        let id = try GalleryImage.add(named: "other-qr.png")
        addTeardownBlock { GalleryImage.remove(id: id) }
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuImageItemIsDisplayed()
        }

        step("Click Choose QR image and pick a QR code that is not for an account") {
            AccountsPage.clickAddMenuImageItem()
            PhotoPicker.pickNewestImage()
            AccountsPage.assertImageProblemTitleEquals("This QR code is not for an account")
        }
    }
}
