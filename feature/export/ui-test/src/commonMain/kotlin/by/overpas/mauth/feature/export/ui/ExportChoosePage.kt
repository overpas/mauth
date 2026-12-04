package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.withAssertion

object ExportChoosePage {

    private val rootContainer = hasTestTag(ExportTags.CHOOSE_ROOT_CONTAINER)
    private val backButton = hasTestTag(ExportTags.CHOOSE_BACK_BUTTON)
    private val title = hasTestTag(ExportTags.CHOOSE_TITLE)
    private val tickedLine = hasTestTag(ExportTags.CHOOSE_TICKED_LINE)
    private val tickAllButton = hasTestTag(ExportTags.CHOOSE_TICK_ALL_BUTTON)
    private val unavailableHeading = hasTestTag(ExportTags.CHOOSE_UNAVAILABLE_HEADING)
    private val unavailableMessage = hasTestTag(ExportTags.CHOOSE_UNAVAILABLE_MESSAGE)
    private val showButton = hasTestTag(ExportTags.CHOOSE_SHOW_BUTTON)
    private val hint = hasTestTag(ExportTags.CHOOSE_HINT)

    fun assertIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertDoesNotExist() {
        rootContainer.assertDoesNotExist()
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertBackDescriptionEquals(text: String) {
        backButton.assertContentDescriptionEquals(text)
    }

    fun clickBackButton() {
        backButton.click()
    }

    fun assertTickedLineEquals(text: String) {
        tickedLine.assertTextEquals(text)
    }

    fun assertTickAllButtonTextEquals(text: String) {
        tickAllButton.assertTextEquals(text)
    }

    fun clickTickAllButton() {
        tickAllButton.click()
    }

    fun clickItem(index: Int) {
        hasTestTag(ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, index)).click()
    }

    fun assertItemContains(
        index: Int,
        text: String,
    ) {
        hasTestTag(
            ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, index),
        ).assertTextContains(text)
    }

    fun assertItemDoesNotExist(index: Int) {
        hasTestTag(ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, index)).assertDoesNotExist()
    }

    fun assertUnavailableItemContains(
        index: Int,
        text: String,
    ) {
        val row = hasTestTag(ExportTags.indexed(ExportTags.CHOOSE_UNAVAILABLE_PREFIX, index))

        (row and hasAnyDescendant(hasText(text))).assertExists()
    }

    fun assertUnavailableHeadingEquals(text: String) {
        unavailableHeading.assertTextEquals(text)
    }

    fun assertUnavailableMessageEquals(text: String) {
        unavailableMessage.assertTextEquals(text)
    }

    fun assertUnavailableHeadingDoesNotExist() {
        unavailableHeading.assertDoesNotExist()
    }

    fun assertShowButtonTextEquals(text: String) {
        showButton.assertTextEquals(text)
    }

    fun assertShowButtonIsEnabled() {
        showButton.assertIsEnabled()
    }

    fun assertShowButtonIsNotEnabled() {
        showButton.assertIsNotEnabled()
    }

    fun clickShowButton(assertion: () -> Unit = {}) {
        showButton.withAssertion(block = assertion).click()
    }

    fun assertHintEquals(text: String) {
        hint.assertTextEquals(text)
    }

    fun assertHintDoesNotExist() {
        hint.assertDoesNotExist()
    }
}
