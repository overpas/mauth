package by.overpas.mauth.core.arch

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class InstanceScopeTest {

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `instance scope cancelled on destroy`() = runTest {
        val instanceScope = InstanceScope(Job())

        instanceScope.onDestroy()

        assertFalse(instanceScope.coroutineContext.isActive)
    }

    @Test
    fun `instance scope created once`() {
        val componentContext = DefaultComponentContext(LifecycleRegistry())

        val instanceScope1 = componentContext.instanceScope
        val instanceScope2 = componentContext.instanceScope

        assertTrue { instanceScope1 === instanceScope2 }
    }

    @Test
    fun `instance scope has main dispatcher`() = runTest {
        val componentContext = DefaultComponentContext(LifecycleRegistry())

        val instanceScope = componentContext.instanceScope
        val dispatcher = instanceScope.coroutineContext[ContinuationInterceptor]

        assertIs<MainCoroutineDispatcher>(dispatcher)
    }
}
