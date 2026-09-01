import Shared
import XCTest

enum OtpPage {

    private static let otpText = Node(OtpTags.shared.TEXT)

    static func assertOtpIsNotEmpty() {
        otpText.assertTextIsNotEmpty()
    }
}
