package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object SyncToggleStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.OverviewLoaded -> copy(
                account = message.overview.account,
                status = message.overview.status,
                lastSync = message.overview.lastSync,
            )

            is Message.AccessRefusedChanged -> copy(isAccessRefused = message.isRefused)

            is Message.SheetChanged -> copy(sheet = message.sheet, isDeletionFailed = false)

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

        data class OnConsentResult(val result: Result<AccessToken>) : Intent

        data object OnKeepBackupClick : Intent

        data object OnDeleteBackupClick : Intent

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

        data class AccessRefusedChanged(val isRefused: Boolean) : Message

        data class SheetChanged(val sheet: SyncSheet?) : Message

        data class DeletingChanged(val isDeleting: Boolean) : Message

        data object DeletionFailed : Message

        data class SignInRequested(val request: SignInRequest?) : Message
    }

    internal sealed interface Label {

        data object Close : Label
    }

    internal data class State(
        val account: GoogleAccount? = null,
        val status: SyncStatus = SyncStatus(lastSync = null, error = null),
        val lastSync: LastSync? = null,
        val isAccessRefused: Boolean = false,
        val sheet: SyncSheet? = null,
        val isDeleting: Boolean = false,
        val isDeletionFailed: Boolean = false,
        val signInRequest: SignInRequest? = null,
    )

    @Inject
    @ContributesBinding(GoogleDriveSyncScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: SyncToggleExecutorFactory,
    ) : SyncToggleStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = SyncToggleStore::class.qualifiedName,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
