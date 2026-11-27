package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object SyncSettingsStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.OverviewLoaded -> copy(
                overview = message.overview,
                signInFailure = signInFailure.takeIf {
                    overview?.account == message.overview.account &&
                        message.overview.isSignInOffered()
                },
            )

            is Message.SignInFailureChanged -> copy(
                signInFailure = message.failure.takeIf { overview?.isSignInOffered() != false },
            )

            is Message.TurnOffStepChanged -> copy(
                turnOffStep = message.step,
                isDeletionFailed = false,
            )

            is Message.DeletingChanged -> copy(
                isDeleting = message.isDeleting,
                isDeletionFailed = false,
            )

            Message.DeletionFailed -> copy(isDeletionFailed = true)

            is Message.SignInRequested -> copy(signInRequest = message.request)
        }
    }

    internal sealed interface Intent {

        data object OnBackClick : Intent

        data object OnSwitchClick : Intent

        data object OnSignInAgainClick : Intent

        data object OnConsentShown : Intent

        data class OnConsentResult(val result: Result<AccessToken>) : Intent

        data object OnKeepBackupClick : Intent

        data object OnDeleteBackupClick : Intent

        data object OnTurnOnConfirmed : Intent

        data object OnDeleteConfirmClick : Intent

        data object OnDismiss : Intent

        data object OnResume : Intent
    }

    internal sealed interface Action {

        data class StartSignIn(val loginHint: GoogleAccount?) : Action

        data class CompleteSignIn(val result: Result<GoogleAccount>) : Action
    }

    internal sealed interface Message {

        data class OverviewLoaded(val overview: SyncOverview) : Message

        data class SignInFailureChanged(val failure: SignInFailure?) : Message

        data class TurnOffStepChanged(val step: TurnOffStep?) : Message

        data class DeletingChanged(val isDeleting: Boolean) : Message

        data object DeletionFailed : Message

        data class SignInRequested(val request: SignInRequest?) : Message
    }

    internal sealed interface Label {

        data object Close : Label

        data object RequestTurnOnConfirmation : Label
    }

    internal data class State(
        val overview: SyncOverview? = null,
        val signInFailure: SignInFailure? = null,
        val turnOffStep: TurnOffStep? = null,
        val isDeleting: Boolean = false,
        val isDeletionFailed: Boolean = false,
        val signInRequest: SignInRequest? = null,
    )

    @Inject
    @ContributesBinding(GoogleDriveSyncScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: SyncSettingsExecutorFactory,
    ) : SyncSettingsStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = SyncSettingsStore::class.qualifiedName,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
