package by.overpas.notes.feature.add.note.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.notes.feature.add.note.AddNoteComponent
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.typeText

object AddNotePage {

    private val contentField = hasTestTag(AddNoteTags.CONTENT_FIELD)
    private val saveButton = hasTestTag(AddNoteTags.SAVE_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: AddNoteComponent) {
        setContent {
            AddNoteUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun typeContent(content: String) {
        contentField.typeText(content)
    }

    fun clickSave() {
        saveButton.click()
    }

    fun assertSaveButtonIsEnabled() {
        saveButton.assertIsEnabled()
    }

    fun assertSaveButtonIsDisabled() {
        saveButton.assertIsNotEnabled()
    }
}
