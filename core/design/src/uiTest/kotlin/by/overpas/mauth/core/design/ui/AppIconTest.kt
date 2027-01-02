package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_app_icon
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppIconTest : ComposeUiTestBase() {

    @Test
    fun `the icon is clear at 32 px`() =
        runUltronUiTest {
            val sut = Res.drawable.ic_app_icon

            val pixels = AppIconPage.draw(test = this, drawable = sut, size = 32)

            AppIconPage.assertIconIsClear(pixels)
        }

    @Test
    fun `the icon is clear at 512 px`() =
        runUltronUiTest {
            val sut = Res.drawable.ic_app_icon

            val pixels = AppIconPage.draw(test = this, drawable = sut, size = 512)

            AppIconPage.assertIconIsClear(pixels)
        }
}
