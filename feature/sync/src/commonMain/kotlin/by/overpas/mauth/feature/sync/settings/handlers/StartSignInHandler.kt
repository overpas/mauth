package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.google.signin.SignInStep
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class StartSignInHandler(private val googleSignIn: GoogleSignIn) :
    ActionHandler<State, Message, Action, Label, Action.StartSignIn> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.StartSignIn,
    ) {
        dispatch(Message.AccessRefusedChanged(isRefused = false))
        launch {
            googleSignIn.begin(event.loginHint)
                .onSuccess { step ->
                    when (step) {
                        SignInStep.ConsentNeeded -> {
                            safeDispatch(Message.SignInRequested(SignInRequest(event.loginHint)))
                        }

                        is SignInStep.SignedIn -> {
                            safeForward(Action.CompleteSignIn(Result.success(step.account)))
                        }
                    }
                }
                .onFailure { failure ->
                    safeForward(Action.CompleteSignIn(Result.failure(failure)))
                }
        }
    }
}
