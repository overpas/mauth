import Shared
import XCTest

enum OtpPage {

    private static let otpText = Node(OtpTags.shared.OTP_TEXT)

    static func assertOtpIsNotEmpty() {
        otpText.assertTextIsNotEmpty()
    }
}
