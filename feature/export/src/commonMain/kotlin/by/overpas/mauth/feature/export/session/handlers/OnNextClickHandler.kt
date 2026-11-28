package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnNextClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnNextClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnNextClick,
    ) {
        if (state.codeIndex < state.codes.lastIndex) {
            dispatch(Message.CodeMoved(state.codeIndex + 1))
        }
    }
}
