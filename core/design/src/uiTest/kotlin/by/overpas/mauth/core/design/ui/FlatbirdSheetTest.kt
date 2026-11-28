package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_camera
import by.overpas.mauth.core.design.ic_info
import by.overpas.mauth.core.design.ic_warning
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdSheetTest : ComposeUiTestBase() {

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSheet(
                        title = "Let mAuth use the camera?",
                        onDismissRequest = {},
                        actions = {},
                        icon = Res.drawable.ic_camera,
                        titleTag = "title",
                    ) {
                        FlatbirdText(text = "Body")
                    }
                }
            }

            hasTestTag("title").assertTextEquals("Let mAuth use the camera?")
        }

    @Test
    fun contentIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSheet(
                        title = "Title",
                        onDismissRequest = {},
                        actions = {},
                    ) {
                        FlatbirdText(text = "Body", modifier = Modifier.testTag("body"))
                    }
                }
            }

            hasTestTag("body").assertIsDisplayed()
        }

    @Test
    fun actionClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdSheet(
                        title = "Title",
                        onDismissRequest = {},
                        actions = {
                            FlatbirdButton(
                                text = "Use the camera",
                                onClick = { clicks += "use" },
                                modifier = Modifier.testTag("use"),
                            )
                        },
                    ) {}
                }
            }

            hasTestTag("use").click()

            assertEquals(listOf("use"), clicks)
        }

    @Test
    fun titleIsDisplayedWithAWarningIcon() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSheet(
                        title = "No QR code in this image",
                        onDismissRequest = {},
                        actions = {},
                        icon = Res.drawable.ic_warning,
                        iconTone = FlatbirdTone.Warning,
                        titleTag = "title",
                    ) {}
                }
            }

            hasTestTag("title").assertTextEquals("No QR code in this image")
        }

    @Test
    fun titleIsDisplayedWithAnInfoIcon() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSheet(
                        title = "GitHub is already in mAuth",
                        onDismissRequest = {},
                        actions = {},
                        icon = Res.drawable.ic_info,
                        iconTone = FlatbirdTone.Info,
                        titleTag = "title",
                    ) {}
                }
            }

            hasTestTag("title").assertTextEquals("GitHub is already in mAuth")
        }
}
