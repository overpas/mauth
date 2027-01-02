package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.ui.AppIconPage.setContent
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppIconTest : ComposeUiTestBase() {

    @Test
    fun iconIsClearAt32Px() =
        runUltronUiTest {
            setContent(size = 32)

            AppIconPage.assertIconIsClear()
        }

    @Test
    fun iconIsClearAt512Px() =
        runUltronUiTest {
            setContent(size = 512)

            AppIconPage.assertIconIsClear()
        }
}
