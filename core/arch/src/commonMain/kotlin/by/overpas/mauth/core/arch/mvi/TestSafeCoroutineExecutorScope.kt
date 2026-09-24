package by.overpas.mauth.core.arch.mvi

import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutorScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

class TestSafeCoroutineExecutorScope<State : Any, Message : Any, Action : Any, Label : Any>(
    private val stateFlow: MutableStateFlow<State>,
    private val context: CoroutineContext,
) : SafeCoroutineExecutorScope<State, Message, Action, Label>,
    CoroutineExecutorScope<State, Message, Action, Label> {

    private val messages = mutableListOf<Message>()
    private val actions = mutableListOf<Action>()
    private val labels = mutableListOf<Label>()

    val dispatchedMessages: List<Message>
        get() = messages

    val forwardedActions: List<Action>
        get() = actions

    val publishedLabels: List<Label>
        get() = labels

    override val state: State
        get() =
            state()

    override val coroutineContext: CoroutineContext =
        context

    override fun state(): State =
        stateFlow.value

    override fun dispatch(message: Message) {
        messages += message
    }

    override fun forward(action: Action) {
        actions += action
    }

    override fun publish(label: Label) {
        labels += label
    }

    override suspend fun safeDispatch(message: Message) {
        withContext(context) {
            dispatch(message)
        }
    }

    override suspend fun safeForward(action: Action) {
        withContext(context) {
            forward(action)
        }
    }

    override suspend fun safePublish(label: Label) {
        withContext(context) {
            publish(label)
        }
    }

    fun <Event : Any> CoroutineHandler<State, Message, Action, Label, Event>.runWith(event: Event) {
        handleInScope(this@TestSafeCoroutineExecutorScope, event)
    }
}
