package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsNotSelected
import com.atiurin.ultron.extensions.assertIsSelected
import com.atiurin.ultron.extensions.longClick
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SelectableRowTest : ComposeUiTestBase() {

    @Test
    fun longClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    SelectableRow(
                        isSelected = false,
                        onClick = {},
                        onLongClick = { clicks += "long" },
                        modifier = Modifier.testTag("row"),
                    ) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").longClick()

            assertEquals(listOf("long"), clicks)
        }

    @Test
    fun selectedRowIsExposedAsSelected() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SelectableRow(
                        isSelected = true,
                        onClick = {},
                        onLongClick = {},
                        modifier = Modifier.testTag("row"),
                    ) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").assertIsSelected()
        }

    @Test
    fun unselectedRowIsExposedAsNotSelected() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SelectableRow(
                        isSelected = false,
                        onClick = {},
                        onLongClick = {},
                        modifier = Modifier.testTag("row"),
                    ) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").assertIsNotSelected()
        }
}
