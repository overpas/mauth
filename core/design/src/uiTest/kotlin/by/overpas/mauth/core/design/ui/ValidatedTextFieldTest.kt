package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.replaceText
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ValidatedTextFieldTest : ComposeUiTestBase() {

    @Test
    fun testValueIsDisplayed() =
        runUltronUiTest {
            setContent {
                ValidatedTextField(
                    value = "issuer",
                    errorText = null,
                    onValueChange = {},
                    fieldTag = "field",
                    errorTag = "error",
                )
            }

            hasTestTag("field").assertTextEquals("issuer")
        }

    @Test
    fun testErrorIsNotDisplayedWhenThereIsNoError() =
        runUltronUiTest {
            setContent {
                ValidatedTextField(
                    value = "issuer",
                    errorText = null,
                    onValueChange = {},
                    fieldTag = "field",
                    errorTag = "error",
                )
            }

            hasTestTag("error").assertDoesNotExist()
        }

    @Test
    fun testErrorIsDisplayedWhenThereIsAnError() =
        runUltronUiTest {
            setContent {
                ValidatedTextField(
                    value = "",
                    errorText = "must not be empty",
                    onValueChange = {},
                    fieldTag = "field",
                    errorTag = "error",
                )
            }

            hasTestTag("error").assertIsDisplayed()
            hasTestTag("error").assertTextEquals("must not be empty")
        }

    @Test
    fun testTypedTextIsReported() =
        runUltronUiTest {
            val reported = mutableListOf<String>()
            setContent {
                ValidatedTextField(
                    value = "seed",
                    errorText = null,
                    onValueChange = { reported += it },
                    fieldTag = "field",
                    errorTag = "error",
                )
            }

            hasTestTag("field").replaceText("issuer")

            assertEquals(listOf("issuer"), reported)
        }
}
