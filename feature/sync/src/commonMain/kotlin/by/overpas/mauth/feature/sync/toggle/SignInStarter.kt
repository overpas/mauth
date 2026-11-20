package by.overpas.mauth.feature.sync.toggle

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
internal class SignInStarter(
    private val signIn: GoogleSignIn,
    private val completion: SignInCompletion,
) {

    fun SafeCoroutineExecutorScope<State, Message, Action, Label>.start(loginHint: String?) {
        dispatch(Message.AccessRefusedChanged(isRefused = false))
        if (signIn.isLauncherRequired) {
            dispatch(Message.SignInRequested(SignInRequest(loginHint)))
        } else {
            launch {
                completion.complete(signIn.begin(loginHint)) { message -> safeDispatch(message) }
            }
        }
    }
}
