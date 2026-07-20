package by.overpass.mauth.core.arch

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class InstanceScopeTest {

    @Test
    fun testInstanceScopeCancelledOnDestroy() = runTest {
        val instanceScope = InstanceScope(Job())

        instanceScope.onDestroy()

        assertFalse(instanceScope.coroutineContext.isActive)
    }

    @Test
    fun testInstanceScopeCreatedOnce() {
        val componentContext = DefaultComponentContext(LifecycleRegistry())

        val instanceScope1 = componentContext.instanceScope
        val instanceScope2 = componentContext.instanceScope

        assertTrue { instanceScope1 === instanceScope2 }
    }

    @Test
    fun testInstanceScopeHasMainDispatcher() = runTest {
        val componentContext = DefaultComponentContext(LifecycleRegistry())

        val instanceScope = componentContext.instanceScope
        val dispatcher = instanceScope.coroutineContext[ContinuationInterceptor]

        assertIs<MainCoroutineDispatcher>(dispatcher)
    }
}
