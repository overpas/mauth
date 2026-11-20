package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.feature.sync.toggle.SignInCompletion
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnSignInResultHandler(
    private val signIn: GoogleSignIn,
    private val completion: SignInCompletion,
) : IntentHandler<State, Message, Action, Label, Intent.OnSignInResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSignInResult,
    ) {
        dispatch(Message.SignInRequested(null))
        launch {
            val email = event.result.fold(
                onSuccess = { token -> signIn.finish(token) },
                onFailure = { failure -> Result.failure(failure) },
            )
            completion.complete(email) { message -> safeDispatch(message) }
        }
    }
}
