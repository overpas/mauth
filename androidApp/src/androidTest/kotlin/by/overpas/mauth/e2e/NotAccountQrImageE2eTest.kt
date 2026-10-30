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
class NotAccountQrImageE2eTest {

    @get:Rule
    val emptyDatabaseRule = EmptyDatabaseRule()

    @get:Rule
    val galleryImage = GalleryImage("other-qr.png")

    @Test
    fun notAnAccountSheetShowsForOtherQrCode() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImageItemIsDisplayed()
            }

            step("Click Choose QR image and pick a QR code that is not for an account") {
                AccountsPage.clickAddMenuImageItem()
                AccountsPage.assertAddMenuImageItemDoesNotExist()
                PhotoPicker.pickNewestImage()
                AccountsPage.assertImageProblemTitleEquals("This QR code is not for an account")
            }
        }
}
