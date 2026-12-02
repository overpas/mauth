package by.overpas.mauth.feature.lock.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_open_settings_button
import by.overpas.mauth.core.strings.lock_prompt_confirm_title
import by.overpas.mauth.core.strings.lock_settings_back_description
import by.overpas.mauth.core.strings.lock_settings_intro
import by.overpas.mauth.core.strings.lock_settings_no_screen_lock_notice
import by.overpas.mauth.core.strings.lock_settings_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.lock.FakeAppLock
import by.overpas.mauth.feature.lock.FakeDeviceAuthPrompt
import by.overpas.mauth.feature.lock.FakeLockAppDependencies
import by.overpas.mauth.feature.lock.FakeLockFlowDependencies
import by.overpas.mauth.feature.lock.FakeScreenLock
import by.overpas.mauth.feature.lock.di.AppLockSettingsGraph
import by.overpas.mauth.feature.lock.ui.AppLockSettingsPage.setContent
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AppLockSettingsUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @Test
    fun backButtonIsNamedBack() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockFlowDependencies())
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertBackButtonDescriptionEquals(
                    getString(Res.string.lock_settings_back_description),
                )
            }
        }

    @Test
    fun titleIsAppLock() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockFlowDependencies())
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertTitleEquals(getString(Res.string.lock_settings_title))
            }
        }

    @Test
    fun introTellsWhatTheLockDoes() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockFlowDependencies())
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertIntroEquals(getString(Res.string.lock_settings_intro))
            }
        }

    @Test
    fun switchIsOffAndActiveWithTheLockOff() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockFlowDependencies())
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertSwitchIsOff()
                assertSwitchIsEnabled()
                assertNoticeDoesNotExist()
                assertOpenSettingsButtonDoesNotExist()
            }
        }

    @Test
    fun switchIsOnWithTheLockOn() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(appLock = FakeAppLock(isOn = true)),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertSwitchIsOn()
            }
        }

    @Test
    fun turningOnAsksTheConfirmPrompt() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockFlowDependencies())
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = listOf(getString(Res.string.lock_prompt_confirm_title))

                clickSwitch()
                waitForIdle()
                val actual = prompt.titles.toList()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun confirmedPromptTurnsTheLockOn() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Confirmed)
            val appLock = FakeAppLock()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(appLock = appLock),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = true to listOf(true)

                clickSwitch()
                assertSwitchIsOn()
                val actual = appLock.isOn to appLock.writtenValues.toList()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun cancelledPromptKeepsTheSwitchOff() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Cancelled)
            val appLock = FakeAppLock()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(appLock = appLock),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = 0

                clickSwitch()
                assertSwitchIsOff()
                val actual = appLock.writtenValues.size

                assertEquals(expected, actual)
            }
        }

    @Test
    fun failedPromptKeepsTheSwitchOff() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Failed)
            val appLock = FakeAppLock()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(appLock = appLock),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = 0

                clickSwitch()
                assertSwitchIsOff()
                val actual = appLock.writtenValues.size

                assertEquals(expected, actual)
            }
        }

    @Test
    fun confirmedPromptTurnsTheLockOff() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Confirmed)
            val appLock = FakeAppLock(isOn = true)
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(appLock = appLock),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = false to listOf(false)

                clickSwitch()
                assertSwitchIsOff()
                val actual = appLock.isOn to appLock.writtenValues.toList()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun noScreenLockMakesTheSwitchOffAndInactive() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(screenLock = FakeScreenLock(isScreenLockSet = false)),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertSwitchIsOff()
                assertSwitchIsNotEnabled()
            }
        }

    @Test
    fun lockOnWithNoScreenLockKeepsTheSwitchOnAndInactive() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(
                        appLock = FakeAppLock(isOn = true),
                        screenLock = FakeScreenLock(isScreenLockSet = false),
                    ),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertSwitchIsOn()
                assertSwitchIsNotEnabled()
                assertNoticeEquals(getString(Res.string.lock_settings_no_screen_lock_notice))
                assertOpenSettingsButtonTextEquals(getString(Res.string.lock_open_settings_button))
            }
        }

    @Test
    fun noScreenLockShowsTheNoticeAndOpenSettings() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(screenLock = FakeScreenLock(isScreenLockSet = false)),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertNoticeEquals(getString(Res.string.lock_settings_no_screen_lock_notice))
                assertOpenSettingsButtonTextEquals(getString(Res.string.lock_open_settings_button))
            }
        }

    @Test
    fun openSettingsOpensTheSystemSettings() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val screenLock = FakeScreenLock(isScreenLockSet = false)
            val component = createGraphFactory<AppLockSettingsGraph.Factory>()
                .create(
                    FakeLockAppDependencies(screenLock = screenLock),
                    FakeLockFlowDependencies(),
                )
                .settingsComponentFactory
                .create(componentContext)

            with(AppLockSettingsPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = 1

                clickOpenSettingsButton()
                val actual = screenLock.openSettingsCount

                assertEquals(expected, actual)
            }
        }
}
