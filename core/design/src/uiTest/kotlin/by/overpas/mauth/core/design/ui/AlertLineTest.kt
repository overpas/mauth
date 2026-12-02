package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertTextEquals
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AlertLineTest : ComposeUiTestBase() {

    @Test
    fun textIsDisplayedUnderTheTag() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    AlertLine(text = "Something is wrong", tag = "alert")
                }
            }

            hasTestTag("alert").assertTextEquals("Something is wrong")
        }
}
