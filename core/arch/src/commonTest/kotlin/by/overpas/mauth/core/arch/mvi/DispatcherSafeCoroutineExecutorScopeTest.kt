package by.overpas.mauth.core.arch.mvi

import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutorScope
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals

class DispatcherSafeCoroutineExecutorScopeTest {

    private val testDispatcher = StandardTestDispatcher()
    private val delegate = object : CoroutineExecutorScope<Unit, Unit, Unit, Unit> {

        val methodCalls = mutableMapOf<String, Int>()

        override fun dispatch(message: Unit) {
            methodCalls["dispatch"] = (methodCalls["dispatch"] ?: 0) + 1
        }

        override fun forward(action: Unit) {
            methodCalls["forward"] = (methodCalls["forward"] ?: 0) + 1
        }

        override fun publish(label: Unit) {
            methodCalls["publish"] = (methodCalls["publish"] ?: 0) + 1
        }

        override fun state() =
            Unit

        override val coroutineContext: CoroutineContext =
            testDispatcher
    }

    private val scope: SafeCoroutineExecutorScope<Unit, Unit, Unit, Unit> = delegate.safeIn(testDispatcher)

    @Test
    fun `post dispatch calls dispatch`() = runTest(testDispatcher) {
        scope.postDispatch(Unit)
        val actual = delegate.methodCalls["dispatch"]!!

        assertEquals(1, actual)
    }

    @Test
    fun `post forward calls forward`() = runTest(testDispatcher) {
        scope.postForward(Unit)
        val actual = delegate.methodCalls["forward"]!!

        assertEquals(1, actual)
    }

    @Test
    fun `post publish calls publish`() = runTest(testDispatcher) {
        scope.postPublish(Unit)
        val actual = delegate.methodCalls["publish"]!!

        assertEquals(1, actual)
    }

    @Test
    fun `gets state`() = runTest(testDispatcher) {
        val actual = scope.state

        assertEquals(Unit, actual)
    }
}
