package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.hasTestTag
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.withAssertion

object ExportPickPage {

    private val rootContainer = hasTestTag(ExportTags.PICK_ROOT_CONTAINER)
    private val closeButton = hasTestTag(ExportTags.PICK_CLOSE_BUTTON)
    private val title = hasTestTag(ExportTags.PICK_TITLE)
    private val intro = hasTestTag(ExportTags.PICK_INTRO)
    private val heading = hasTestTag(ExportTags.PICK_HEADING)
    private val codesItem = hasTestTag(ExportTags.PICK_CODES_ITEM)
    private val singleItem = hasTestTag(ExportTags.PICK_SINGLE_ITEM)
    private val fileItem = hasTestTag(ExportTags.PICK_FILE_ITEM)

    fun assertIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertIntroEquals(text: String) {
        intro.assertTextEquals(text)
    }

    fun assertHeadingEquals(text: String) {
        heading.assertTextEquals(text)
    }

    fun assertCloseDescriptionEquals(text: String) {
        closeButton.assertContentDescriptionEquals(text)
    }

    fun clickCloseButton() {
        closeButton.click()
    }

    fun clickCodesItem(assertion: () -> Unit = {}) {
        codesItem.withAssertion(block = assertion).click()
    }

    fun assertCodesItemContains(text: String) {
        codesItem.assertTextContains(text)
    }

    fun clickSingleItem(assertion: () -> Unit = {}) {
        singleItem.withAssertion(block = assertion).click()
    }

    fun assertSingleItemContains(text: String) {
        singleItem.assertTextContains(text)
    }

    fun clickFileItem() {
        fileItem.click()
    }

    fun assertFileItemContains(text: String) {
        fileItem.assertTextContains(text)
    }
}
