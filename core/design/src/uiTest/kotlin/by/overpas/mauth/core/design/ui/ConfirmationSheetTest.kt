package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ConfirmationSheetTest : ComposeUiTestBase() {

    @Test
    fun confirmClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    ConfirmationSheet(
                        title = "Remove GitHub from mAuth?",
                        onDismissRequest = {},
                        actions = {
                            FlatbirdButton(
                                text = "Remove from mAuth",
                                onClick = { clicks += "confirm" },
                                modifier = Modifier.testTag("confirm"),
                                variant = FlatbirdButtonVariant.Danger,
                            )
                        },
                    ) {
                        FlatbirdText(text = "This can't be undone.")
                    }
                }
            }

            hasTestTag("confirm").click()

            assertEquals(listOf("confirm"), clicks)
        }
}
