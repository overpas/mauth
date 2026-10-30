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
class DuplicateQrImageE2eTest {

    @get:Rule
    val emptyDatabaseRule = EmptyDatabaseRule()

    @get:Rule
    val galleryImage = GalleryImage("duplicate-qr.png")

    @Test
    fun duplicateSheetShowsForKnownAccount() =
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

            step("Click Add account button again") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImageItemIsDisplayed()
            }

            step("Click Choose QR image and pick the same image again") {
                AccountsPage.clickAddMenuImageItem()
                AccountsPage.assertAddMenuImageItemDoesNotExist()
                PhotoPicker.pickNewestImage()
                AccountsPage.assertImageProblemTitleEquals("Duplicate Check is already in mAuth")
            }
        }
}
