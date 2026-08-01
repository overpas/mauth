package by.overpass.mauth.core.arch.mvi

import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutorScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface SafeCoroutineExecutorScope<State : Any, Message : Any, Action : Any, Label : Any> : CoroutineExecutorScope<State, Message, Action, Label> {

    val state: State

    suspend fun postDispatch(message: Message)

    suspend fun postForward(action: Action)

    suspend fun postPublish(label: Label)
}

internal class DispatcherSafeCoroutineExecutorScope<State : Any, Message : Any, Action : Any, Label : Any>(
    private val dispatcher: CoroutineDispatcher,
    private val delegate: CoroutineExecutorScope<State, Message, Action, Label>,
) : SafeCoroutineExecutorScope<State, Message, Action, Label>,
    CoroutineExecutorScope<State, Message, Action, Label> by delegate {

    override val state: State
        get() =
            delegate.state()

    override suspend fun postDispatch(message: Message) = withContext(dispatcher) {
        delegate.dispatch(message)
    }

    override suspend fun postForward(action: Action) = withContext(dispatcher) {
        delegate.forward(action)
    }

    override suspend fun postPublish(label: Label) = withContext(dispatcher) {
        delegate.publish(label)
    }
}

fun <State : Any, Message : Any, Action : Any, Label : Any> CoroutineExecutorScope<State, Message, Action, Label>.safeIn(
    dispatcher: CoroutineDispatcher,
): SafeCoroutineExecutorScope<State, Message, Action, Label> =
    DispatcherSafeCoroutineExecutorScope(
        dispatcher = dispatcher,
        delegate = this,
    )
