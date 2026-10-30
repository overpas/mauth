import XCTest

final class DuplicateQrImageE2eTest: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
    }

    func testDuplicateSheetShowsForKnownAccount() throws {
        let secret = String((0..<26).map { _ in "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".randomElement()! })
        let file = try QrImage.write(
            content: "otpauth://totp/Duplicate%20Check:dup@example.com?secret=\(secret)&issuer=Duplicate%20Check",
            named: "duplicate-qr.png"
        )
        let id = try GalleryImage.add(fileAt: file)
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

        step("Click Add account button again") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuImageItemIsDisplayed()
        }

        step("Click Choose QR image and pick the same image again") {
            AccountsPage.clickAddMenuImageItem()
            PhotoPicker.pickNewestImage()
            AccountsPage.assertImageProblemTitleEquals("Duplicate Check is already in mAuth")
        }
    }
}
