package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.otp.di.OtpScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal fun interface OtpStoreFactory {

    fun create(autoInit: Boolean): Store<Nothing, OtpStore.State, Nothing>
}

internal object OtpStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.OtpsUpdated -> {
                copy(otps = message.otps)
            }
        }
    }

    internal sealed interface Action {

        data object ComputeOtp : Action
    }

    internal sealed interface Message {

        data class OtpsUpdated(val otps: List<OtpItem>) : Message
    }

    data class State(val otps: List<OtpItem>)

    @Inject
    @ContributesBinding(OtpScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: OtpExecutorFactory,
    ) : OtpStoreFactory {

        override fun create(autoInit: Boolean): Store<Nothing, State, Nothing> =
            storeFactory.create(
                name = OtpStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(emptyList()),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.ComputeOtp)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
