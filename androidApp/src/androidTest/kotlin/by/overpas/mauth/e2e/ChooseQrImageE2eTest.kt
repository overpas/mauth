package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.gallery.GalleryImage
import by.overpas.mauth.core.ui.test.gallery.PhotoPicker
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class ChooseQrImageE2eTest {

    @get:Rule
    val galleryImage = GalleryImage("qr-image.png")

    @Test
    fun accountIsAddedFromPickedImage() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImageItemIsDisplayed()
            }

            step("Click Choose QR image and pick the image") {
                AccountsPage.clickAddMenuImageItem()
                AccountsPage.assertAddMenuImageItemDoesNotExist()
                PhotoPicker.pickNewestImage()
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Search the added account") {
                AccountsPage.typeSearch("QR Image Test")
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click added account") {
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
        }
}
