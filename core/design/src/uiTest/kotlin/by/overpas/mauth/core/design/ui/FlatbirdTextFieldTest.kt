package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.replaceText
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdTextFieldTest : ComposeUiTestBase() {

    @Test
    fun labelAndHintAreDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Issuer",
                        fieldTag = "field",
                        errorTag = "error",
                        hint = "The site or service.",
                    )
                }
            }

            hasText("Issuer").assertIsDisplayed()
            hasText("The site or service.").assertIsDisplayed()
        }

    @Test
    fun placeholderIsDisplayedWhenEmpty() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Issuer",
                        fieldTag = "field",
                        errorTag = "error",
                        placeholder = "e.g. GitHub",
                    )
                }
            }

            hasText("e.g. GitHub").assertIsDisplayed()
        }

    @Test
    fun errorReplacesHint() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Name",
                        fieldTag = "field",
                        errorTag = "error",
                        hint = "The account these codes sign in to.",
                        error = "Enter a name.",
                    )
                }
            }

            hasTestTag("error").assertTextEquals("Enter a name.")
            hasText("The account these codes sign in to.").assertDoesNotExist()
        }

    @Test
    fun errorDoesNotExistWithoutError() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Name",
                        fieldTag = "field",
                        errorTag = "error",
                    )
                }
            }

            hasTestTag("error").assertDoesNotExist()
        }

    @Test
    fun typedTextIsReported() =
        runUltronUiTest {
            val reported = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "seed",
                        onValueChange = { reported += it },
                        label = "Name",
                        fieldTag = "field",
                        errorTag = "error",
                    )
                }
            }

            hasTestTag("field").replaceText("git")

            assertEquals(listOf("git"), reported)
        }

    @Test
    fun secretIsMasked() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "abc",
                        onValueChange = {},
                        label = "Secret key",
                        fieldTag = "field",
                        errorTag = "error",
                        kind = FlatbirdTextFieldKind.Secret(isRevealed = false),
                    )
                }
            }

            hasTestTag("field").assertMatches(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
        }

    @Test
    fun secretIsRevealed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "abc",
                        onValueChange = {},
                        label = "Secret key",
                        fieldTag = "field",
                        errorTag = "error",
                        kind = FlatbirdTextFieldKind.Secret(isRevealed = true),
                    )
                }
            }

            hasTestTag("field").assertMatches(SemanticsMatcher.keyNotDefined(SemanticsProperties.Password))
        }

    @Test
    fun trailingContentIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Secret key",
                        fieldTag = "field",
                        errorTag = "error",
                        trailing = { FlatbirdText(text = "eye", modifier = Modifier.testTag("trailing")) },
                    )
                }
            }

            hasTestTag("trailing").assertIsDisplayed()
        }
}
