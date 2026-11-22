package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class StartSignInHandler(private val signIn: GoogleSignIn) :
    ActionHandler<State, Message, Action, Label, Action.StartSignIn> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.StartSignIn,
    ) {
        dispatch(Message.AccessRefusedChanged(isRefused = false))
        if (signIn.isUiRequired) {
            dispatch(Message.SignInRequested(SignInRequest(event.loginHint)))
        } else {
            launch {
                safeForward(Action.CompleteSignIn(signIn.begin(event.loginHint)))
            }
        }
    }
}
