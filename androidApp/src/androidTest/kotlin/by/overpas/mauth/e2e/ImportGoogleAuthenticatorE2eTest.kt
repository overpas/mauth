package by.overpas.mauth.e2e

import android.Manifest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.test.rule.GrantPermissionRule
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.camera.BackCamera
import by.overpas.mauth.core.ui.test.camera.BackCameraImage
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.importing.ui.ImportPage
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class ImportGoogleAuthenticatorE2eTest {

    @get:Rule
    val cameraPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.CAMERA,
    )

    @get:Rule
    val emptyDatabaseRule = EmptyDatabaseRule()

    @get:Rule
    val backCameraImage = BackCameraImage("back.png")

    @Test
    fun accountsAreImportedAfterTransferCodeIsScanned() =
        runE2eTest<MainActivity> {
            step("Show the transfer code to the camera") {
                BackCamera.show("google-transfer.png")
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImportItemIsDisplayed()
            }

            step("Click Import from another app") {
                AccountsPage.clickAddMenuImportItem()
                ImportPage.assertPickIsDisplayed()
            }

            step("Click Google Authenticator") {
                ImportPage.clickPickGoogleItem()
                ImportPage.assertStepsAreDisplayed()
            }

            step("Click Scan transfer codes") {
                ImportPage.clickStepsScanButton()
                ImportPage.assertScannerIsDisplayed()
            }

            step("Assert review opens after the transfer code is read") {
                ImportPage.assertReviewIsDisplayedAfterCodeRead()
                ImportPage.assertReviewImportButtonIsEnabled()
            }

            step("Click Import button") {
                ImportPage.clickReviewImportButton()
                AccountsPage.assertToastIsNotEmpty()
            }

            step("Search the imported accounts") {
                AccountsPage.typeSearch("Google Import")
                AccountsPage.assertFirstAccountIsNotEmpty()
            }
        }

    @Test
    fun reviewOpensAfterBothTransferCodesAreScanned() =
        runE2eTest<MainActivity> {
            step("Show the first of two transfer codes to the camera") {
                BackCamera.show("google-transfer-1-of-2.png")
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImportItemIsDisplayed()
            }

            step("Click Import from another app") {
                AccountsPage.clickAddMenuImportItem()
                ImportPage.assertPickIsDisplayed()
            }

            step("Click Google Authenticator") {
                ImportPage.clickPickGoogleItem()
                ImportPage.assertStepsAreDisplayed()
            }

            step("Click Scan transfer codes") {
                ImportPage.clickStepsScanButton()
                ImportPage.assertScannerIsDisplayed()
            }

            step("Assert progress shows after the first transfer code is read") {
                ImportPage.assertScannerProgressIsNotEmptyAfterCodeRead()
            }

            step("Show the second transfer code to the camera") {
                BackCamera.show("google-transfer-2-of-2.png")
                ImportPage.assertReviewIsDisplayedAfterCodeRead()
            }
        }

    @Test
    fun transferScannerShowsNoticeAfterItOpens() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImportItemIsDisplayed()
            }

            step("Click Import from another app") {
                AccountsPage.clickAddMenuImportItem()
                ImportPage.assertPickIsDisplayed()
            }

            step("Click Google Authenticator") {
                ImportPage.clickPickGoogleItem()
                ImportPage.assertStepsAreDisplayed()
            }

            step("Click Scan transfer codes") {
                ImportPage.clickStepsScanButton()
                ImportPage.assertScannerIsDisplayed()
            }

            step("Assert scanner shows a notice") {
                ImportPage.assertScannerNoticeIsNotEmpty()
            }
        }
}
