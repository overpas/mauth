package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.test.hasTestTag
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click

object GoogleDriveSyncDeletePage {

    private val title = hasTestTag(GoogleDriveSyncTags.DELETE_TITLE)
    private val message = hasTestTag(GoogleDriveSyncTags.DELETE_MESSAGE)
    private val error = hasTestTag(GoogleDriveSyncTags.DELETE_ERROR)
    private val confirmButton = hasTestTag(GoogleDriveSyncTags.DELETE_CONFIRM_BUTTON)
    private val cancelButton = hasTestTag(GoogleDriveSyncTags.DELETE_CANCEL_BUTTON)

    fun assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    fun assertDoesNotExist() {
        title.assertDoesNotExist()
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertMessageEquals(text: String) {
        message.assertTextEquals(text)
    }

    fun assertErrorEquals(text: String) {
        error.assertTextEquals(text)
    }

    fun assertErrorDoesNotExist() {
        error.assertDoesNotExist()
    }

    fun assertConfirmButtonIsEnabled() {
        confirmButton.assertIsEnabled()
    }

    fun assertConfirmButtonTextEquals(text: String) {
        confirmButton.assertTextEquals(text)
    }

    fun assertCancelButtonTextEquals(text: String) {
        cancelButton.assertTextEquals(text)
    }

    fun clickConfirmButton() {
        confirmButton.click()
    }

    fun clickCancelButton() {
        cancelButton.click()
    }
}
