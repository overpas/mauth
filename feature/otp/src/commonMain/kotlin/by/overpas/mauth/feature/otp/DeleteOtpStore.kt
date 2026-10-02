package by.overpas.mauth.feature.otp

import by.overpas.mauth.feature.otp.di.OtpScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal fun interface DeleteOtpStoreFactory {

    fun create(): Store<DeleteOtpStore.Intent, DeleteOtpStore.State, Nothing>
}

internal object DeleteOtpStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.MenuOpened -> {
                State.Menu(message.otpId)
            }

            is Message.ConfirmationOpened -> {
                State.Confirmation(message.otpId)
            }

            Message.Closed -> {
                State.Idle
            }
        }
    }

    internal sealed interface Intent {

        data class OnLongClick(val otpId: String) : Intent

        data object OnDeleteClick : Intent

        data object OnDeleteConfirm : Intent

        data object OnDismiss : Intent
    }

    internal sealed interface Message {

        data class MenuOpened(val otpId: String) : Message

        data class ConfirmationOpened(val otpId: String) : Message

        data object Closed : Message
    }

    sealed interface State {

        data object Idle : State

        data class Menu(val otpId: String) : State

        data class Confirmation(val otpId: String) : State
    }

    @Inject
    @ContributesBinding(OtpScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: DeleteOtpExecutorFactory,
    ) : DeleteOtpStoreFactory {

        override fun create(): Store<Intent, State, Nothing> =
            storeFactory.create(
                name = DeleteOtpStore::class.qualifiedName,
                initialState = State.Idle,
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
