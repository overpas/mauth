package by.overpass.mauth.feature.otp

import by.overpass.mauth.feature.otp.di.OtpScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

object OtpStore {

    data class State(
        val otp: String,
    )

    @Inject
    @SingleIn(OtpScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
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
            )
        }
    }

    internal sealed interface Action {

        data object ComputeOtp : Action
    }
}
