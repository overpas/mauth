package by.overpas.mauth.feature.accounts.image

import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.feature.accounts.di.AccountsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object AccountImageStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            Message.PickerRequested -> copy(isPickerRequested = true)
            Message.PickerAnswered -> copy(isPickerRequested = false)
            Message.ReadingStarted -> copy(isReading = true, problem = null)
            Message.ReadingShown -> if (isReading) copy(isReadingShown = true) else this
            Message.ReadingFinished -> copy(isReading = false, isReadingShown = false)
            is Message.ReadingFailed -> copy(isReading = false, isReadingShown = false, problem = message.problem)
            Message.ProblemCleared -> copy(problem = null)
        }
    }

    internal sealed interface Intent {

        data object OnImageRequest : Intent

        data class OnImagePicked(val image: PickedImage?) : Intent

        data object OnProblemDismiss : Intent

        data object OnChooseAnotherClick : Intent
    }

    internal sealed interface Action {

        data class Read(val image: PickedImage) : Action

        data class FindAccount(val texts: List<String>) : Action

        data class Save(val account: OtpAuthUriResult.Account) : Action

        data object ShowReading : Action
    }

    internal sealed interface Message {

        data object PickerRequested : Message

        data object PickerAnswered : Message

        data object ReadingStarted : Message

        data object ReadingShown : Message

        data object ReadingFinished : Message

        data class ReadingFailed(val problem: ImageProblem) : Message

        data object ProblemCleared : Message
    }

    internal sealed interface Label {

        data class AccountAdded(val accountId: String) : Label
    }

    internal data class State(
        val isPickerRequested: Boolean = false,
        val isReading: Boolean = false,
        val isReadingShown: Boolean = false,
        val problem: ImageProblem? = null,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AccountImageExecutorFactory,
    ) : AccountImageStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountImageStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
