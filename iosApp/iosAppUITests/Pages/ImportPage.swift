import Shared
import XCTest

enum ImportPage {

    private static let pickRootContainer = Node(ImportTags.shared.PICK_ROOT_CONTAINER)
    private static let pickGoogleItem = Node(ImportTags.shared.PICK_GOOGLE_ITEM)
    private static let stepsRootContainer = Node(ImportTags.shared.STEPS_ROOT_CONTAINER)
    private static let stepsScanButton = Node(ImportTags.shared.STEPS_SCAN_BUTTON)
    private static let scannerRootContainer = Node(ImportTags.shared.SCANNER_ROOT_CONTAINER)
    private static let scannerNotice = Node(ImportTags.shared.SCANNER_NOTICE)
    private static let cameraRationaleTitle = Node(ImportTags.shared.CAMERA_RATIONALE_TITLE)
    private static let cameraRationaleConfirmButton = Node(ImportTags.shared.CAMERA_RATIONALE_CONFIRM_BUTTON)
    private static let cameraOffTitle = Node(ImportTags.shared.CAMERA_OFF_TITLE)

    static func assertPickIsDisplayed() {
        pickRootContainer.assertIsDisplayed()
    }

    static func clickPickGoogleItem() {
        pickGoogleItem.click()
    }

    static func assertStepsAreDisplayed() {
        stepsRootContainer.assertIsDisplayed()
    }

    static func clickStepsScanButton() {
        stepsScanButton.click()
    }

    static func assertScannerIsDisplayed() {
        scannerRootContainer.assertIsDisplayed()
    }

    static func assertScannerNoticeIsNotEmpty() {
        scannerNotice.assertTextIsNotEmpty()
    }

    static func assertCameraRationaleIsDisplayed() {
        cameraRationaleTitle.assertIsDisplayed()
    }

    static func clickCameraRationaleConfirmButton() {
        cameraRationaleConfirmButton.click()
    }

    static func assertCameraOffIsDisplayed() {
        cameraOffTitle.assertIsDisplayed()
    }
}
