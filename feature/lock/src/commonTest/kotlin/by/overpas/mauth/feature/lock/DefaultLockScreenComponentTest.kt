package by.overpas.mauth.feature.lock

import by.overpas.mauth.feature.lock.di.LockGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultLockScreenComponentTest {

    private val lifecycle = LifecycleRegistry()
    private val backDispatcher = BackDispatcher()
    private val sut by lazy {
        createGraphFactory<LockGraph.Factory>()
            .create(FakeLockAppDependencies(), FakeLockRootDependencies())
            .lockScreenComponentFactory
            .create(DefaultComponentContext(lifecycle = lifecycle, backHandler = backDispatcher))
    }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `system back is consumed by the lock screen`() {
        lifecycle.create()

        val isConsumed = sut.run { backDispatcher.back() }

        assertTrue(isConsumed)
    }
}
