package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.otp.di.OtpScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object OtpStore {

    data class State(
        val otp: String,
    )

    internal sealed interface Action {

        data object ComputeOtp : Action
    }

    internal sealed interface Message {

        data class OtpUpdated(
            val otp: String,
        ) : Message
    }

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.OtpUpdated -> {
                copy(otp = message.otp)
            }
        }
    }

    @Inject
    @ContributesBinding(OtpScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: OtpExecutorFactory,
    ): OtpStoreFactory {

        override fun create(): Store<Nothing, State, Nothing> {
            return storeFactory.create(
                name = OtpStore::class.qualifiedName,
                initialState = State(""),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.ComputeOtp)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
        }
    }
}

internal fun interface OtpStoreFactory {

    fun create(): Store<Nothing, OtpStore.State, Nothing>
}
