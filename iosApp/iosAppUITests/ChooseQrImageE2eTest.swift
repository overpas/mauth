import XCTest

final class ChooseQrImageE2eTest: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
    }

    func testAccountIsAddedFromPickedImage() throws {
        let id = try GalleryImage.add(named: "qr-image.png")
        addTeardownBlock { GalleryImage.remove(id: id) }
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuImageItemIsDisplayed()
        }

        step("Click Choose QR image and pick the image") {
            AccountsPage.clickAddMenuImageItem()
            PhotoPicker.pickNewestImage()
            AccountsPage.assertFirstAccountIsNotEmpty()
        }

        step("Search the added account") {
            AccountsPage.typeSearch("QR Image Test")
            AccountsPage.assertFirstAccountIsNotEmpty()
        }

        step("Long click added account") {
            AccountsPage.longClickFirstAccount()
            AccountsPage.assertRemoveMenuItemIsDisplayed()
        }

        step("Click Remove from mAuth menu item") {
            AccountsPage.clickRemoveMenuItem()
            AccountsPage.assertRemoveConfirmButtonIsDisplayed()
        }

        step("Click Remove from mAuth confirm button") {
            AccountsPage.clickRemoveConfirmButton()
            AccountsPage.assertRemoveConfirmButtonDoesNotExist()
        }
    }
}
