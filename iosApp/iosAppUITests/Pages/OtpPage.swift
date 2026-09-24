import Shared
import XCTest

enum OtpPage {

    private static let firstOtpText = Node(OtpTags.shared.code(index: 0))

    static func assertOtpIsNotEmpty() {
        firstOtpText.assertTextIsNotEmpty()
    }
}
