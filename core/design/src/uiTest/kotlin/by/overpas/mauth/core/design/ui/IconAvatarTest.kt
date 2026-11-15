package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class IconAvatarTest : ComposeUiTestBase() {

    @Test
    fun avatarIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    IconAvatar(
                        icon = Res.drawable.ic_qr_code,
                        modifier = Modifier.testTag("avatar"),
                    )
                }
            }

            hasTestTag("avatar").assertIsDisplayed()
        }
}
