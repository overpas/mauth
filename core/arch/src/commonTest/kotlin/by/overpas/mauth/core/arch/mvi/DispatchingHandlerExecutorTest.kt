package by.overpas.mauth.core.arch.mvi

import com.arkivanov.mvikotlin.core.store.Executor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private sealed interface TestIntent {

    data object First : TestIntent

    data object Second : TestIntent
}

private sealed interface TestAction {

    data object First : TestAction

    data object Second : TestAction
}

private class FakeCallbacks(override val state: String = "state") :
    Executor.Callbacks<String, String, TestAction, String> {

    val messages = mutableListOf<String>()
    val actions = mutableListOf<TestAction>()
    val labels = mutableListOf<String>()

    override fun onMessage(message: String) {
        messages += message
    }

    override fun onAction(action: TestAction) {
        actions += action
    }

    override fun onLabel(label: String) {
        labels += label
    }
}

class DispatchingHandlerExecutorTest {

    @Test
    fun `an intent goes to the handler registered for its own class`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
            intentHandlers = mapOf(
                TestIntent.First::class to object :
                    IntentHandler<String, String, TestAction, String, TestIntent> {
                    override fun SafeCoroutineExecutorScope<String, String, TestAction, String>.handle(
                        event: TestIntent,
                    ) {
                        dispatch("from first")
                    }
                },
                TestIntent.Second::class to object :
                    IntentHandler<String, String, TestAction, String, TestIntent> {
                    override fun SafeCoroutineExecutorScope<String, String, TestAction, String>.handle(
                        event: TestIntent,
                    ) {
                        dispatch("from second")
                    }
                },
            ),
        )
        val callbacks = FakeCallbacks()
        executor.init(callbacks)
        val expected = listOf("from second")

        executor.executeIntent(TestIntent.Second)

        assertEquals(expected, callbacks.messages)
    }

    @Test
    fun `an intent with no handler registered changes nothing`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
        )
        val callbacks = FakeCallbacks()
        executor.init(callbacks)
        val expected = emptyList<String>()

        executor.executeIntent(TestIntent.First)

        assertEquals(expected, callbacks.messages)
    }

    @Test
    fun `an action goes to the handler registered for its own class`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
            actionHandlers = mapOf(
                TestAction.First::class to ActionHandler { dispatch("from first") },
                TestAction.Second::class to ActionHandler { dispatch("from second") },
            ),
        )
        val callbacks = FakeCallbacks()
        executor.init(callbacks)
        val expected = listOf("from second")

        executor.executeAction(TestAction.Second)

        assertEquals(expected, callbacks.messages)
    }

    @Test
    fun `an action with no handler registered changes nothing`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
        )
        val callbacks = FakeCallbacks()
        executor.init(callbacks)
        val expected = emptyList<String>()

        executor.executeAction(TestAction.First)

        assertEquals(expected, callbacks.messages)
    }

    @Test
    fun `an action a handler forwards reaches the callbacks`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
            actionHandlers = mapOf(
                TestAction.First::class to ActionHandler { forward(TestAction.Second) },
            ),
        )
        val callbacks = FakeCallbacks()
        executor.init(callbacks)
        val expected = listOf<TestAction>(TestAction.Second)

        executor.executeAction(TestAction.First)

        assertEquals(expected, callbacks.actions)
    }

    @Test
    fun `a label a handler publishes reaches the callbacks`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
            actionHandlers = mapOf(
                TestAction.First::class to ActionHandler { publish("published") },
            ),
        )
        val callbacks = FakeCallbacks()
        executor.init(callbacks)
        val expected = listOf("published")

        executor.executeAction(TestAction.First)

        assertEquals(expected, callbacks.labels)
    }

    @Test
    fun `a handler reads the state the callbacks hold`() = runTest {
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = CoroutineScope(Dispatchers.Unconfined),
            mainDispatcher = Dispatchers.Unconfined,
            actionHandlers = mapOf(
                TestAction.First::class to ActionHandler { dispatch(state()) },
            ),
        )
        val callbacks = FakeCallbacks(state = "held state")
        executor.init(callbacks)
        val expected = listOf("held state")

        executor.executeAction(TestAction.First)

        assertEquals(expected, callbacks.messages)
    }

    @Test
    fun `disposing cancels the scope handlers run in`() = runTest {
        val executionScope = CoroutineScope(Dispatchers.Unconfined)
        val executor = dispatchingHandlerExecutor<TestIntent, TestAction, String, String, String>(
            executionScope = executionScope,
            mainDispatcher = Dispatchers.Unconfined,
        )
        executor.init(FakeCallbacks())

        executor.dispose()

        assertFalse(executionScope.isActive)
    }
}
