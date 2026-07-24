package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.db.OtpEntriesDb
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory

object OtpStore {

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

    internal class Factory(
        private val storeFactory: StoreFactory,
        private val otpEntriesDb: OtpEntriesDb,
        private val otpGenerator: OtpGenerator<HotpConfig>,
    ) {

        fun create(): Store<Nothing, State, Nothing> {

            return storeFactory.create(
                name = OtpStore::class.qualifiedName,
                initialState = State(""),
                bootstrapper = coroutineBootstrapper {
                    dispatch(Action.ComputeOtp)
                },
                executorFactory = coroutineExecutorFactory {
                    onAction<Action.ComputeOtp> {

                    }
                },
                reducer = reducer,
            )
        }
    }
}
