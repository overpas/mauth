package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object SyncToggleStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.AccountChanged -> copy(email = message.email)
            is Message.StatusChanged -> copy(status = message.status, lastSync = message.lastSync)
            is Message.AccessRefusedChanged -> copy(isAccessRefused = message.isRefused)
            is Message.SheetChanged -> copy(sheet = message.sheet)
            is Message.DeletingChanged -> copy(isDeleting = message.isDeleting)
            is Message.SignInRequested -> copy(signInRequest = message.request)
        }
    }

    internal sealed interface Intent {

        data object OnBackClick : Intent

        data object OnSwitchClick : Intent

        data object OnSignInAgainClick : Intent

        data class OnSignInResult(val result: Result<String>) : Intent

        data object OnKeepCopyClick : Intent

        data object OnDeleteCopyClick : Intent

        data object OnDeleteConfirmClick : Intent

        data object OnDismiss : Intent

        data object OnResume : Intent
    }

    internal sealed interface Action {

        data object Observe : Action
    }

    internal sealed interface Message {

        data class AccountChanged(val email: String?) : Message

        data class StatusChanged(
            val status: SyncStatus,
            val lastSync: LastSync?,
        ) : Message

        data class AccessRefusedChanged(val isRefused: Boolean) : Message

        data class SheetChanged(val sheet: SyncSheet?) : Message

        data class DeletingChanged(val isDeleting: Boolean) : Message

        data class SignInRequested(val request: SignInRequest?) : Message
    }

    internal sealed interface Label {

        data object Close : Label
    }

    internal data class State(
        val email: String? = null,
        val status: SyncStatus = SyncStatus(lastSync = null, error = null),
        val lastSync: LastSync? = null,
        val isAccessRefused: Boolean = false,
        val sheet: SyncSheet? = null,
        val isDeleting: Boolean = false,
        val signInRequest: SignInRequest? = null,
    )

    @Inject
    @ContributesBinding(GoogleDriveSyncScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: SyncToggleExecutorFactory,
    ) : SyncToggleStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = SyncToggleStore::class.qualifiedName,
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.Observe)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
