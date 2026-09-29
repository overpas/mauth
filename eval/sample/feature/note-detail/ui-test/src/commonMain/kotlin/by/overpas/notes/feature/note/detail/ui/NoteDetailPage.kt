package by.overpas.notes.feature.note.detail.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.notes.feature.note.detail.NoteDetailComponent
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.replaceText

object NoteDetailPage {

    private val contentField = hasTestTag(NoteDetailTags.CONTENT_FIELD)
    private val backButton = hasTestTag(NoteDetailTags.BACK_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: NoteDetailComponent) {
        setContent {
            NoteDetailUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun replaceContent(content: String) {
        contentField.replaceText(content)
    }

    fun clickBack() {
        backButton.click()
    }

    fun assertContentEquals(content: String) {
        contentField.assertTextEquals(content)
    }
}
