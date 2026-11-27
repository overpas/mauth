package by.overpas.mauth

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.di.RootGraph
import by.overpas.mauth.feature.add.scan.ui.ScanPage
import by.overpas.mauth.feature.lock.ui.LockScreenPage
import by.overpas.mauth.ui.RootPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RootUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val rootGraph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = componentContext,
            rootDependencies = FakeRootDependencies(),
        )
    private val component = rootGraph.rootComponent

    @Test
    fun testRootIsDisplayed() =
        runUltronUiTest {
            with(RootPage) {
                setContent(component)

                assertChildrenDisplayed()
            }
        }

    @Test
    fun testScanIsDisplayed() =
        runUltronUiTest {
            rootGraph.navigator.navigateToScan()

            with(RootPage) {
                setContent(component)

                ScanPage.assertRootContainerIsDisplayed()
            }
        }

    @Test
    fun testLockScreenIsDisplayedInPlaceOfTheStackWhileLocked() =
        runUltronUiTest {
            val lockedGraph = createGraphFactory<RootGraph.Factory>()
                .create(
                    componentContext = DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                    rootDependencies = FakeRootDependencies(
                        appLock = FakeAppLock(AppLockState.Locked),
                    ),
                )

            with(RootPage) {
                setContent(lockedGraph.rootComponent)

                LockScreenPage.assertIsDisplayed()
                assertChildrenDoNotExist()
            }
        }

    @Test
    fun testStackReturnsAfterTheUnlock() =
        runUltronUiTest {
            val appLock = FakeAppLock(AppLockState.Locked)
            val lockedGraph = createGraphFactory<RootGraph.Factory>()
                .create(
                    componentContext = DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                    rootDependencies = FakeRootDependencies(appLock = appLock),
                )

            with(RootPage) {
                setContent(lockedGraph.rootComponent)
                LockScreenPage.assertIsDisplayed()

                appLock.unlock()

                assertChildrenDisplayed()
            }
        }

    @Test
    fun testLockScreenReturnsAfterTheAppLocksAgain() =
        runUltronUiTest {
            val appLock = FakeAppLock(AppLockState.Unlocked)
            val unlockedGraph = createGraphFactory<RootGraph.Factory>()
                .create(
                    componentContext = DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                    rootDependencies = FakeRootDependencies(appLock = appLock),
                )

            with(RootPage) {
                setContent(unlockedGraph.rootComponent)
                assertChildrenDisplayed()

                appLock.lock()

                LockScreenPage.assertIsDisplayed()
            }
        }

    @Test
    fun testSameScreenReturnsAfterTheLockAndTheUnlock() =
        runUltronUiTest {
            val appLock = FakeAppLock(AppLockState.Unlocked)
            val graph = createGraphFactory<RootGraph.Factory>()
                .create(
                    componentContext = DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                    rootDependencies = FakeRootDependencies(appLock = appLock),
                )
            val rootComponent = graph.rootComponent
            graph.navigator.navigateToScan()

            with(RootPage) {
                setContent(rootComponent)
                ScanPage.assertRootContainerIsDisplayed()

                appLock.lock()
                LockScreenPage.assertIsDisplayed()
                appLock.unlock()

                ScanPage.assertRootContainerIsDisplayed()
            }
        }
}
