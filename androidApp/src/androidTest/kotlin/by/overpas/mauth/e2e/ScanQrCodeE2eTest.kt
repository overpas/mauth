package by.overpas.mauth.e2e

import android.Manifest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.test.rule.GrantPermissionRule
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.add.scan.ui.ScanPage
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class ScanQrCodeE2eTest {

    @get:Rule
    val cameraPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.CAMERA)

    @Test
    fun scannerOpensWhenCameraIsAllowed() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuScanItemIsDisplayed()
            }

            step("Click Scan QR code") {
                AccountsPage.clickAddMenuScanItem()
                ScanPage.assertRootContainerIsDisplayed()
            }

            step("Assert scanner is displayed") {
                ScanPage.assertTitleIsNotEmpty()
            }

            step("Click Close button") {
                ScanPage.clickCloseButton()
                AccountsPage.assertRootContainerIsDisplayed()
            }
        }

    @Test
    fun manualScreenOpensFromTheScanner() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuScanItemIsDisplayed()
            }

            step("Click Scan QR code") {
                AccountsPage.clickAddMenuScanItem()
                ScanPage.assertRootContainerIsDisplayed()
            }

            step("Click Enter manually") {
                ScanPage.clickEnterManuallyButton()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }
        }
}
