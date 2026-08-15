package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.di.AddManualScope
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

object AddManualStore {

    data class State(
        val name: String = "",
        val issuer: String = "",
        val secret: String = "",
        val secretError: SecretError? = null,
        val showAdditionalProperties: Boolean = false,
        val type: OtpType = OtpType.TOTP,
        val hashingAlgorithm: HashingAlgorithm = HashingAlgorithm.SHA1,
        val period: Long = 30L,
        val counter: Int = 0,
        val digits: Int = 6,
    )

    sealed class Intent {

        data class OnNameChange(val name: String) : Intent()

        data class OnIssuerChange(val issuer: String) : Intent()

        data class OnSecretChange(val secret: String) : Intent()

        data object OnAdditionalPropsClick : Intent()

        data class OnTypeChange(val type: OtpType): Intent()

        data class OnHashingAlgorithmChange(val hashingAlgorithm: HashingAlgorithm): Intent()

        data class OnPeriodChange(val period: Long): Intent()

        data class OnCounterChange(val counter: Int): Intent()

        data class OnDigitsChange(val digits: Int): Intent()
    }

    internal sealed class Message {

        data class NameChanged(val name: String) : Message()

        data class IssuerChanged(val issuer: String) : Message()

        data class SecretChanged(val secret: String) : Message()

        data class SecretErrorChanged(val error: SecretError?) : Message()

        data object ToggleAdditionalProps : Message()

        data class TypeChanged(val type: OtpType): Message()

        data class HashingAlgorithmChanged(val hashingAlgorithm: HashingAlgorithm): Message()

        data class PeriodChanged(val period: Long): Message()

        data class CounterChanged(val counter: Int): Message()

        data class DigitsChanged(val digits: Int): Message()
    }

    internal val reducer = Reducer<State, Message> { msg ->
        when (msg) {
            is Message.NameChanged -> copy(name = msg.name)
            is Message.IssuerChanged -> copy(issuer = msg.issuer)
            is Message.SecretChanged -> copy(secret = msg.secret)
            is Message.SecretErrorChanged -> copy(secretError = msg.error)
            is Message.ToggleAdditionalProps -> copy(showAdditionalProperties = !showAdditionalProperties)
            is Message.TypeChanged -> copy(type = msg.type)
            is Message.HashingAlgorithmChanged -> copy(hashingAlgorithm = msg.hashingAlgorithm)
            is Message.PeriodChanged -> copy(period = msg.period)
            is Message.CounterChanged -> copy(counter = msg.counter)
            is Message.DigitsChanged -> copy(digits = msg.digits)
        }
    }

    @Inject
    @ContributesBinding(AddManualScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AddManualExecutorFactory,
    ) : AddManualStoreFactory {

        override fun create(): Store<Intent, State, Nothing> {
            return storeFactory.create(
                name = "AddManualStore",
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
        }
    }
}
