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
    val cameraPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.CAMERA)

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
                ImportPage.assertReviewImportButtonTextEquals("Import 2 accounts")
            }

            step("Click Import 2 accounts") {
                ImportPage.clickReviewImportButton()
                AccountsPage.assertToastTextEquals("2 accounts imported")
            }

            step("Search the imported accounts") {
                AccountsPage.typeSearch("Google Import")
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click first imported account") {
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

            step("Long click second imported account") {
                AccountsPage.assertFirstAccountIsNotEmpty()
                AccountsPage.longClickFirstAccount()
                AccountsPage.assertRemoveMenuItemIsDisplayed()
            }

            step("Click Remove from mAuth menu item again") {
                AccountsPage.clickRemoveMenuItem()
                AccountsPage.assertRemoveConfirmButtonIsDisplayed()
            }

            step("Click Remove from mAuth confirm button again") {
                AccountsPage.clickRemoveConfirmButton()
                AccountsPage.assertRemoveConfirmButtonDoesNotExist()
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
