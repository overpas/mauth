import XCTest

final class NoQrCodeImageE2eTest: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
    }

    func testNoCodeSheetShowsForImageWithoutQrCode() throws {
        let id = try GalleryImage.add(named: "no-qr.png")
        addTeardownBlock { GalleryImage.remove(id: id) }
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuImageItemIsDisplayed()
        }

        step("Click Choose QR image and pick an image with no QR code") {
            AccountsPage.clickAddMenuImageItem()
            PhotoPicker.pickNewestImage()
            AccountsPage.assertImageProblemTitleEquals("No QR code in this image")
        }
    }
}
