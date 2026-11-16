import Shared
import XCTest

enum ExportCodesPage {

    private static let qr = Node(ExportTags.shared.CODES_QR)

    static func assertQrIsDisplayed() {
        qr.assertIsDisplayed()
    }
}
