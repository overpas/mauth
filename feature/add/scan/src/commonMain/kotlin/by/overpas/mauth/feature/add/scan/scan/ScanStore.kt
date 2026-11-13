package by.overpas.mauth.feature.add.scan.scan

import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.di.ScanScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object ScanStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.CodeRead -> copy(lastReadText = message.text)

            Message.SavingStarted -> copy(isSaving = true)

            is Message.NoticeShown -> copy(notice = message.notice, isSaving = false)

            Message.SaveFailed -> copy(
                notice = ScanNotice.SaveFailed,
                isSaving = false,
                lastReadText = null,
            )

            Message.TorchToggled -> copy(isTorchOn = !isTorchOn)

            is Message.TorchAvailabilityChanged -> copy(
                isTorchAvailable = message.isAvailable,
                isTorchOn = isTorchOn && message.isAvailable,
            )
        }
    }

    internal sealed interface Intent {

        data class OnCodeRead(val text: String) : Intent

        data object OnTorchClick : Intent

        data class OnTorchAvailabilityChange(val isAvailable: Boolean) : Intent

        data object OnCameraError : Intent

        data object OnEnterManuallyClick : Intent

        data object OnCloseClick : Intent

        data object OnResume : Intent
    }

    internal sealed interface Action {

        data class Save(val account: OtpAuthUriResult.Account) : Action
    }

    internal sealed interface Message {

        data class CodeRead(val text: String) : Message

        data object SavingStarted : Message

        data class NoticeShown(val notice: ScanNotice) : Message

        data object SaveFailed : Message

        data object TorchToggled : Message

        data class TorchAvailabilityChanged(val isAvailable: Boolean) : Message
    }

    internal sealed interface Label {

        data class AccountAdded(val accountId: String) : Label

        data object NavigateToAddManually : Label

        data object Close : Label
    }

    internal data class State(
        val notice: ScanNotice? = null,
        val isTorchOn: Boolean = false,
        val isTorchAvailable: Boolean = false,
        val lastReadText: String? = null,
        val isSaving: Boolean = false,
    )

    @Inject
    @ContributesBinding(ScanScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: ScanExecutorFactory,
    ) : ScanStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = ScanStore::class.qualifiedName,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
