package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.clickTopCenter

object GoogleDriveSyncTurnOffPage {

    private val title = hasTestTag(GoogleDriveSyncTags.TURN_OFF_TITLE)
    private val message = hasTestTag(GoogleDriveSyncTags.TURN_OFF_MESSAGE)
    private val keepButton = hasTestTag(GoogleDriveSyncTags.TURN_OFF_KEEP_BUTTON)
    private val deleteButton = hasTestTag(GoogleDriveSyncTags.TURN_OFF_DELETE_BUTTON)
    private val cancelButton = hasTestTag(GoogleDriveSyncTags.TURN_OFF_CANCEL_BUTTON)
    private val scrim = hasContentDescription("Close sheet")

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

    fun assertKeepButtonTextEquals(text: String) {
        keepButton.assertTextEquals(text)
    }

    fun assertDeleteButtonTextEquals(text: String) {
        deleteButton.assertTextEquals(text)
    }

    fun assertCancelButtonTextEquals(text: String) {
        cancelButton.assertTextEquals(text)
    }

    fun clickKeepButton() {
        keepButton.click()
    }

    fun clickDeleteButton() {
        deleteButton.click()
    }

    fun clickCancelButton() {
        cancelButton.click()
    }

    fun clickOutside() {
        scrim.clickTopCenter()
    }
}
