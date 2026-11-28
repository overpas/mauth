package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EnumDropdownFieldTest : ComposeUiTestBase() {

    @Test
    fun testSelectedItemIsDisplayed() =
        runUltronUiTest {
            setContent {
                EnumDropdownField(
                    selectedItem = "SHA1",
                    allItems = listOf("SHA1", "SHA256", "SHA512"),
                    fieldTag = "field",
                    menuTag = "menu",
                    itemTag = { item -> "item-$item" },
                )
            }

            hasTestTag("field").assertTextContains("SHA1")
        }

    @Test
    fun testMenuIsNotDisplayedBeforeTheFieldIsClicked() =
        runUltronUiTest {
            setContent {
                EnumDropdownField(
                    selectedItem = "SHA1",
                    allItems = listOf("SHA1", "SHA256", "SHA512"),
                    fieldTag = "field",
                    menuTag = "menu",
                    itemTag = { item -> "item-$item" },
                )
            }

            hasTestTag("item-SHA256").assertDoesNotExist()
        }

    @Test
    fun testEveryItemIsDisplayedWhenTheFieldIsClicked() =
        runUltronUiTest {
            setContent {
                EnumDropdownField(
                    selectedItem = "SHA1",
                    allItems = listOf("SHA1", "SHA256", "SHA512"),
                    fieldTag = "field",
                    menuTag = "menu",
                    itemTag = { item -> "item-$item" },
                )
            }

            hasTestTag("field").click()

            hasTestTag("item-SHA1").assertIsDisplayed()
            hasTestTag("item-SHA256").assertIsDisplayed()
            hasTestTag("item-SHA512").assertIsDisplayed()
        }

    @Test
    fun testSelectingAnItemIsReported() =
        runUltronUiTest {
            val selected = mutableListOf<String>()
            setContent {
                EnumDropdownField(
                    selectedItem = "SHA1",
                    allItems = listOf("SHA1", "SHA256", "SHA512"),
                    fieldTag = "field",
                    menuTag = "menu",
                    itemTag = { item -> "item-$item" },
                    onSelectItem = { selected += it },
                )
            }

            hasTestTag("field").click()
            hasTestTag("item-SHA256").click()

            assertEquals(listOf("SHA256"), selected)
        }

    @Test
    fun testMenuClosesAfterAnItemIsSelected() =
        runUltronUiTest {
            setContent {
                EnumDropdownField(
                    selectedItem = "SHA1",
                    allItems = listOf("SHA1", "SHA256", "SHA512"),
                    fieldTag = "field",
                    menuTag = "menu",
                    itemTag = { item -> "item-$item" },
                )
            }

            hasTestTag("field").click()
            hasTestTag("item-SHA256").click()

            hasTestTag("item-SHA256").assertDoesNotExist()
        }
}
