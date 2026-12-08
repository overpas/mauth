package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Way
import dev.zacsweers.metro.Inject

@Inject
internal class OnSingleCodesClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnSingleCodesClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSingleCodesClick,
    ) {
        dispatch(Message.WayChosen(Way.SingleCodes))
    }
}
