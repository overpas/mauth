package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CountdownRingTest : ComposeUiTestBase() {

    @Test
    fun secondsLeftAreDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    CountdownRing(
                        secondsLeft = 18,
                        periodSeconds = 30,
                        contentDescription = "18 seconds left",
                    )
                }
            }

            hasText("18").assertIsDisplayed()
        }
}
