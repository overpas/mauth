package by.overpas.mauth.core.arch.mvi

interface CoroutineHandler<State : Any, Message : Any, Action : Any, Label : Any, Event : Any> {

    fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Event)

    fun handleInScope(
        scope: SafeCoroutineExecutorScope<State, Message, Action, Label>,
        event: Event,
    ) {
        scope.handle(event)
    }
}
