package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.di.AddManualScope
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal object AddManualStore {

    internal val reducer = Reducer<State, Message> { msg ->
        when (msg) {
            is Message.NameChanged -> copy(name = msg.name)

            is Message.NameErrorChanged -> copy(nameError = msg.error)

            is Message.IssuerChanged -> copy(issuer = msg.issuer)

            is Message.SecretChanged -> copy(secret = msg.secret)

            is Message.SecretErrorChanged -> copy(secretError = msg.error)

            is Message.NoteChanged -> copy(note = msg.note)

            is Message.ToggleAdditionalProperties -> copy(
                areAdditionalPropertiesShown = !areAdditionalPropertiesShown,
            )

            is Message.TypeChanged -> copy(type = msg.type)

            is Message.HashingAlgorithmChanged -> copy(hashingAlgorithm = msg.hashingAlgorithm)

            is Message.PeriodChanged -> copy(period = msg.period)

            is Message.CounterChanged -> copy(counter = msg.counter)

            is Message.DigitsChanged -> copy(digits = msg.digits)

            is Message.SaveFailed -> copy(failedSaveCount = failedSaveCount + 1)

            is Message.InputChecked -> copy(
                isSaveEnabled = msg.isSaveEnabled,
                isRequiredInputMissing = msg.isRequiredInputMissing,
            )
        }
    }

    sealed interface Intent {

        data class OnNameChange(val name: String) : Intent

        data class OnIssuerChange(val issuer: String) : Intent

        data class OnSecretChange(val secret: String) : Intent

        data class OnNoteChange(val note: String) : Intent

        data object OnAdditionalPropertiesClick : Intent

        data class OnTypeChange(val type: OtpType) : Intent

        data class OnHashingAlgorithmChange(val hashingAlgorithm: HashingAlgorithm) : Intent

        data class OnPeriodChange(val period: Duration) : Intent

        data class OnCounterChange(val counter: Long) : Intent

        data class OnDigitsChange(val digits: Int) : Intent

        data object OnSaveClick : Intent

        data object OnBackClick : Intent
    }

    internal sealed interface Action {

        data object CheckInput : Action

        data class CheckSecretLength(val secret: String) : Action
    }

    sealed interface Label {

        data object OnSaved : Label

        data object NavigateBack : Label
    }

    internal sealed interface Message {

        data class NameChanged(val name: String) : Message

        data class NameErrorChanged(val error: NameError?) : Message

        data class IssuerChanged(val issuer: String) : Message

        data class SecretChanged(val secret: String) : Message

        data class SecretErrorChanged(val error: SecretError?) : Message

        data class NoteChanged(val note: String) : Message

        data object ToggleAdditionalProperties : Message

        data class TypeChanged(val type: OtpType) : Message

        data class HashingAlgorithmChanged(val hashingAlgorithm: HashingAlgorithm) : Message

        data class PeriodChanged(val period: Duration) : Message

        data class CounterChanged(val counter: Long) : Message

        data class DigitsChanged(val digits: Int) : Message

        data object SaveFailed : Message

        data class InputChecked(
            val isSaveEnabled: Boolean,
            val isRequiredInputMissing: Boolean,
        ) : Message
    }

    data class State(
        val name: String = "",
        val nameError: NameError? = null,
        val issuer: String = "",
        val secret: String = "",
        val secretError: SecretError? = null,
        val note: String = "",
        val areAdditionalPropertiesShown: Boolean = false,
        val type: OtpType = OtpType.TOTP,
        val hashingAlgorithm: HashingAlgorithm = HashingAlgorithm.SHA1,
        val period: Duration = 30.seconds,
        val counter: Long = 0L,
        val digits: Int = 6,
        val failedSaveCount: Int = 0,
        val isSaveEnabled: Boolean = false,
        val isRequiredInputMissing: Boolean = true,
    )

    @Inject
    @ContributesBinding(AddManualScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AddManualExecutorFactory,
    ) : AddManualStoreFactory {

        override fun create(savedInput: AddManualSavedInput?): Store<Intent, State, Label> =
            storeFactory.create(
                name = "AddManualStore",
                initialState = savedInput?.toState() ?: State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
