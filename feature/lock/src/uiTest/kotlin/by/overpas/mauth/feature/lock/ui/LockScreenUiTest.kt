package by.overpas.mauth.feature.lock.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.app_name
import by.overpas.mauth.core.strings.lock_open_settings_button
import by.overpas.mauth.core.strings.lock_prompt_unlock_title
import by.overpas.mauth.core.strings.lock_screen_no_screen_lock_text
import by.overpas.mauth.core.strings.lock_screen_text
import by.overpas.mauth.core.strings.lock_screen_title
import by.overpas.mauth.core.strings.lock_screen_unlock_button
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.lock.FakeAppLock
import by.overpas.mauth.feature.lock.FakeDeviceAuthPrompt
import by.overpas.mauth.feature.lock.FakeLockAppDependencies
import by.overpas.mauth.feature.lock.FakeLockRootDependencies
import by.overpas.mauth.feature.lock.FakeScreenLock
import by.overpas.mauth.feature.lock.di.LockGraph
import by.overpas.mauth.feature.lock.ui.LockScreenPage.setContent
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class LockScreenUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @Test
    fun nameIsTheAppName() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertNameEquals(getString(Res.string.app_name))
            }
        }

    @Test
    fun titleSaysTheAppIsLocked() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertTitleEquals(getString(Res.string.lock_screen_title))
            }
        }

    @Test
    fun textAsksForTheFingerprintFaceOrScreenLock() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertTextEquals(getString(Res.string.lock_screen_text))
            }
        }

    @Test
    fun unlockButtonIsShownWithAScreenLock() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertUnlockButtonTextEquals(getString(Res.string.lock_screen_unlock_button))
                assertOpenSettingsButtonDoesNotExist()
            }
        }

    @Test
    fun promptShowsAtOnceWithTheUnlockTitle() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = listOf(getString(Res.string.lock_prompt_unlock_title))

                assertIsDisplayed()
                val actual = prompt.titles.toList()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun confirmedPromptUnlocksTheApp() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Confirmed)
            val appLock = FakeAppLock()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(appLock = appLock), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)
            val expected = AppLockState.Unlocked

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                assertIsDisplayed()
            }
            val actual = appLock.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun cancelledPromptKeepsTheLockScreen() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Cancelled)
            val appLock = FakeAppLock()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(appLock = appLock), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)
            val expected = AppLockState.Locked

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                assertIsDisplayed()
            }
            val actual = appLock.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun unlockButtonShowsThePromptAgainAfterACancel() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt(DeviceAuthResult.Cancelled)
            val component = createGraphFactory<LockGraph.Factory>()
                .create(FakeLockAppDependencies(), FakeLockRootDependencies())
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = 2

                clickUnlockButton()
                waitForIdle()
                val actual = prompt.titles.size

                assertEquals(expected, actual)
            }
        }

    @Test
    fun noScreenLockShowsTheNoScreenLockTextAndOpenSettings() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(
                    FakeLockAppDependencies(screenLock = FakeScreenLock(isScreenLockSet = false)),
                    FakeLockRootDependencies(),
                )
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertTextEquals(getString(Res.string.lock_screen_no_screen_lock_text))
                assertOpenSettingsButtonTextEquals(getString(Res.string.lock_open_settings_button))
                assertUnlockButtonDoesNotExist()
            }
        }

    @Test
    fun noScreenLockShowsNoPrompt() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(
                    FakeLockAppDependencies(screenLock = FakeScreenLock(isScreenLockSet = false)),
                    FakeLockRootDependencies(),
                )
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = emptyList<String>()

                assertIsDisplayed()
                val actual = prompt.titles.toList()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun openSettingsOpensTheSystemSettings() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val screenLock = FakeScreenLock(isScreenLockSet = false)
            val component = createGraphFactory<LockGraph.Factory>()
                .create(
                    FakeLockAppDependencies(screenLock = screenLock),
                    FakeLockRootDependencies(),
                )
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }
                val expected = 1

                clickOpenSettingsButton()
                val actual = screenLock.openSettingsCount

                assertEquals(expected, actual)
            }
        }

    @Test
    fun nothingShowsWhileTheLockChecks() =
        runUltronUiTest {
            val prompt = FakeDeviceAuthPrompt()
            val component = createGraphFactory<LockGraph.Factory>()
                .create(
                    FakeLockAppDependencies(appLock = FakeAppLock(AppLockState.Checking)),
                    FakeLockRootDependencies(),
                )
                .lockScreenComponentFactory
                .create(componentContext)

            with(LockScreenPage) {
                setContent(component) { onResult -> prompt.remember(onResult) }

                assertRootContainerIsDisplayed()
                assertNameDoesNotExist()
            }
        }
}
