package by.overpas.mauth.core.lock.confirmation

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.lock.FakeDeviceAuthPrompt
import by.overpas.mauth.core.lock.confirmation.ConfirmationPage.setContent
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_prompt_confirm_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ConfirmationUiTest : ComposeUiTestBase() {

    @Test
    fun promptShowsWithTheConfirmTitleWhenRequested() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val expected = listOf(getString(Res.string.lock_prompt_confirm_title))

            setContent(FakeConfirmationComponent(isPromptRequested = true), prompt)
            val actual = prompt.titles.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun promptDoesNotShowWhenNotRequested() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val expected = emptyList<String>()

            setContent(FakeConfirmationComponent(isPromptRequested = false), prompt)
            val actual = prompt.titles.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun confirmedResultGoesToTheComponent() =
        runUltronUiTest {
            val component = FakeConfirmationComponent(isPromptRequested = true)
            val expected = listOf(DeviceAuthResult.Confirmed)

            setContent(component, FakeDeviceAuthPrompt(DeviceAuthResult.Confirmed))
            val actual = component.results.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun cancelledResultGoesToTheComponent() =
        runUltronUiTest {
            val component = FakeConfirmationComponent(isPromptRequested = true)
            val expected = listOf(DeviceAuthResult.Cancelled)

            setContent(component, FakeDeviceAuthPrompt(DeviceAuthResult.Cancelled))
            val actual = component.results.toList()

            assertEquals(expected, actual)
        }
}
