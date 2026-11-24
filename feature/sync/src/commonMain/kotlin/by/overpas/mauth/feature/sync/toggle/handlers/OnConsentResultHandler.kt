package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnConsentResultHandler(private val googleSignIn: GoogleSignIn) :
    IntentHandler<State, Message, Action, Label, Intent.OnConsentResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnConsentResult,
    ) {
        dispatch(Message.SignInRequested(null))
        launch {
            val account = event.result.fold(
                onSuccess = { accessToken -> googleSignIn.complete(accessToken) },
                onFailure = { failure -> Result.failure(failure) },
            )
            safeForward(Action.CompleteSignIn(account))
        }
    }
}
