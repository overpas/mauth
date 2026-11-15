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
internal class OnCloseClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnCloseClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnCloseClick,
    ) {
        dispatch(Message.Cleared)
        publish(Label.Close)
    }
}
