package by.overpas.mauth.e2e

import android.Manifest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.test.rule.GrantPermissionRule
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.camera.BackCameraImage
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.scan.ui.ScanPage
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class SelectedCameraImageE2eTest {

    @get:Rule
    val cameraPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.CAMERA,
    )

    @get:Rule
    val backCameraImage = BackCameraImage("switch-b.png")

    @Test
    fun accountIsAddedAfterSelectedQrCodeIsScanned() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuScanItemIsDisplayed() }
            }

            step("Click Scan QR code") {
                AccountsPage.clickAddMenuScanItem { ScanPage.assertRootContainerIsDisplayed() }
            }

            step("Assert scanner closes after QR code is read") {
                ScanPage.assertRootContainerDoesNotExistAfterCodeRead()
            }

            step("Search the scanned account") {
                AccountsPage.typeSearch("Switch B")
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click scanned account") {
                AccountsPage.longClickFirstAccount()
                AccountsPage.assertRemoveMenuItemIsDisplayed()
            }

            step("Click Remove from mAuth menu item") {
                AccountsPage.clickRemoveMenuItem {
                    AccountsPage.assertRemoveConfirmButtonIsDisplayed()
                }
            }

            step("Click Remove from mAuth confirm button") {
                AccountsPage.clickRemoveConfirmButton {
                    AccountsPage.assertRemoveConfirmButtonDoesNotExist()
                }
            }
        }
}
