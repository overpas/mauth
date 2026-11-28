package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.getNodeConfigProperty
import com.atiurin.ultron.extensions.replaceText
import com.atiurin.ultron.extensions.withUseUnmergedTree
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdTextFieldTest : ComposeUiTestBase() {

    @Test
    fun hintIsDisplayed() =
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

            hasTestTag("field")
                .assertMatches(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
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

            hasTestTag("field")
                .assertMatches(SemanticsMatcher.keyNotDefined(SemanticsProperties.Password))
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
                        content = {
                            FlatbirdText(
                                text = "eye",
                                modifier = Modifier.testTag("trailing"),
                            )
                        },
                    )
                }
            }

            hasTestTag("trailing").assertIsDisplayed()
        }

    @Test
    fun fieldIsDescribedByItsLabel() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Issuer",
                        fieldTag = "field",
                        errorTag = "error",
                    )
                }
            }

            hasTestTag("field").assertContentDescriptionEquals("Issuer")
        }

    @Test
    fun multilinePlaceholderWrapsUpToTheKindLines() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "",
                        onValueChange = {},
                        label = "Note (optional)",
                        fieldTag = "field",
                        modifier = Modifier.width(160.dp),
                        kind = FlatbirdTextFieldKind.Multiline(lines = 3),
                        placeholder = "Anything you want to remember about this account",
                    )
                }
            }
            val layouts = mutableListOf<TextLayoutResult>()

            hasText("Anything you want to remember about this account")
                .withUseUnmergedTree(true)
                .getNodeConfigProperty(SemanticsActions.GetTextLayoutResult)
                .action
                ?.invoke(layouts)

            assertEquals(3, layouts.last().lineCount)
        }

    @Test
    fun numberKindUsesTabularDigits() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "42",
                        onValueChange = {},
                        label = "Counter",
                        fieldTag = "field",
                        kind = FlatbirdTextFieldKind.Number,
                    )
                }
            }
            val layouts = mutableListOf<TextLayoutResult>()

            hasTestTag("field")
                .getNodeConfigProperty(SemanticsActions.GetTextLayoutResult)
                .action
                ?.invoke(layouts)

            assertEquals("tnum", layouts.last().layoutInput.style.fontFeatureSettings)
        }

    @Test
    fun typedTextStaysWhenAnOlderValueArrives() =
        runUltronUiTest {
            var value by mutableStateOf("")
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = value,
                        onValueChange = {},
                        label = "Issuer",
                        fieldTag = "field",
                    )
                }
            }
            hasTestTag("field").replaceText("a")
            hasTestTag("field").replaceText("ab")

            value = "a"

            hasTestTag("field").assertTextEquals("ab")
        }

    @Test
    fun newValueReplacesTypedText() =
        runUltronUiTest {
            var value by mutableStateOf("")
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = value,
                        onValueChange = {},
                        label = "Issuer",
                        fieldTag = "field",
                    )
                }
            }
            hasTestTag("field").replaceText("a")

            value = "z"

            hasTestTag("field").assertTextEquals("z")
        }

    @Test
    fun rejectedInputLeavesTheText() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "old",
                        onValueChange = {},
                        label = "Issuer",
                        fieldTag = "field",
                        normalizeInput = { null },
                    )
                }
            }

            hasTestTag("field").replaceText("new")

            hasTestTag("field").assertTextEquals("old")
        }

    @Test
    fun normalizedInputIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTextField(
                        value = "7",
                        onValueChange = {},
                        label = "Counter",
                        fieldTag = "field",
                        normalizeInput = { input -> input.trimStart('0') },
                    )
                }
            }

            hasTestTag("field").replaceText("05")

            hasTestTag("field").assertTextEquals("5")
        }
}
