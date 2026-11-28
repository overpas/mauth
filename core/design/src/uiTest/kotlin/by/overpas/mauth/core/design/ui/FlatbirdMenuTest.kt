package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_edit
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdMenuTest : ComposeUiTestBase() {

    @Test
    fun itemClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdMenu(isExpanded = true, onDismissRequest = {}) {
                        FlatbirdMenuItem(
                            text = "Edit account",
                            icon = Res.drawable.ic_edit,
                            onClick = { clicks += "edit" },
                            modifier = Modifier.testTag("edit-item"),
                        )
                    }
                }
            }

            hasTestTag("edit-item").click()

            assertEquals(listOf("edit"), clicks)
        }
}
