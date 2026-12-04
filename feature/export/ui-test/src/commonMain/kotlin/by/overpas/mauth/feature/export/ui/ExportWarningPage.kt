package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.clickTopCenter
import com.atiurin.ultron.extensions.withAssertion

object ExportWarningPage {

    private val title = hasTestTag(ExportTags.WARNING_TITLE)
    private val message = hasTestTag(ExportTags.WARNING_MESSAGE)
    private val confirmButton = hasTestTag(ExportTags.WARNING_CONFIRM_BUTTON)
    private val cancelButton = hasTestTag(ExportTags.WARNING_CANCEL_BUTTON)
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

    fun assertConfirmButtonTextEquals(text: String) {
        confirmButton.assertTextEquals(text)
    }

    fun assertCancelButtonTextEquals(text: String) {
        cancelButton.assertTextEquals(text)
    }

    fun clickConfirmButton(assertion: () -> Unit = {}) {
        confirmButton.withAssertion(block = assertion).click()
    }

    fun clickCancelButton() {
        cancelButton.click()
    }

    fun clickOutside() {
        scrim.clickTopCenter()
    }
}
