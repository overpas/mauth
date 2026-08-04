package by.overpas.mauth.core.arch.mvi

import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutorScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

class TestSafeCoroutineExecutorScope<State : Any, Message : Any, Action : Any, Label : Any>(
    val stateFlow: MutableStateFlow<State>,
    private val context: CoroutineContext,
) : SafeCoroutineExecutorScope<State, Message, Action, Label>,
    CoroutineExecutorScope<State, Message, Action, Label> {

    val dispatchedMessages = mutableListOf<Message>()
    val forwardedActions = mutableListOf<Action>()
    val publishedLabels = mutableListOf<Label>()

    override val state: State
        get() =
            state()

    override fun state(): State =
        stateFlow.value

    override fun dispatch(message: Message) {
        dispatchedMessages += message
    }

    override fun forward(action: Action) {
        forwardedActions += action
    }

    override fun publish(label: Label) {
        publishedLabels += label
    }

    override val coroutineContext: CoroutineContext =
        context

    override suspend fun safeDispatch(message: Message) = withContext(context) {
        dispatch(message)
    }

    override suspend fun safeForward(action: Action) = withContext(context) {
        forward(action)
    }

    override suspend fun safePublish(label: Label) = withContext(context) {
        publish(label)
    }

    fun <Event : Any> CoroutineHandler<State, Message, Action, Label, Event>.runWith(event: Event) {
        handleInScope(this@TestSafeCoroutineExecutorScope, event)
    }
}
