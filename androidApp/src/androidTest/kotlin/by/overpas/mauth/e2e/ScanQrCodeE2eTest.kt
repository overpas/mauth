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
    val cameraPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.CAMERA,
    )

    @Test
    fun accountIsAddedAfterQrCodeIsScanned() =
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
                AccountsPage.typeSearch("QR Scan Test")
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

    @Test
    fun alreadyAddedNoticeIsDisplayedWhenAddedAccountIsScanned() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuManualItemIsDisplayed() }
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem {
                    AddManualPage.assertAddManualRootContainerIsDisplayed()
                }
            }

            step("Enter account data") {
                AddManualPage.typeName("scan@example.com")
                AddManualPage.typeIssuer("QR Scan Test")
                AddManualPage.typeSecret("GEZDGNBVGY3TQOJQ")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Click Add account button again") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuScanItemIsDisplayed() }
            }

            step("Click Scan QR code") {
                AccountsPage.clickAddMenuScanItem { ScanPage.assertNoticeIsNotEmpty() }
            }

            step("Click close button") {
                ScanPage.clickCloseButton { AccountsPage.assertRootContainerIsDisplayed() }
            }

            step("Search the added account") {
                AccountsPage.typeSearch("QR Scan Test")
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click added account") {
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

    @Test
    fun manualScreenOpensFromScannerAfterAlreadyAddedNotice() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuManualItemIsDisplayed() }
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem {
                    AddManualPage.assertAddManualRootContainerIsDisplayed()
                }
            }

            step("Enter account data") {
                AddManualPage.typeName("scan@example.com")
                AddManualPage.typeIssuer("QR Scan Test")
                AddManualPage.typeSecret("GEZDGNBVGY3TQOJQ")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Click Add account button again") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuScanItemIsDisplayed() }
            }

            step("Click Scan QR code") {
                AccountsPage.clickAddMenuScanItem { ScanPage.assertNoticeIsNotEmpty() }
            }

            step("Click Enter manually") {
                ScanPage.clickEnterManuallyButton {
                    AddManualPage.assertAddManualRootContainerIsDisplayed()
                }
            }

            step("Press system back") {
                SystemNavigation.pressBack(requireNotNull(activity))
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Search the added account") {
                AccountsPage.typeSearch("QR Scan Test")
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click added account") {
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
