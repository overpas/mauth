package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
        private val otpDb: OtpDb,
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
                        launch(Dispatchers.Default) {
                            otpDb.getAll()
                                .firstOrNull()
                                ?.config
                                ?.takeIf { it is HotpConfig }
                                ?.let { it as HotpConfig }
                                ?.let { config ->
                                    val otp = otpGenerator.generate(config)
                                    withContext(Dispatchers.Main.immediate) {
                                        dispatch(Message.OtpUpdated(otp))
                                    }
                                }
                        }
                    }
                },
                reducer = reducer,
            )
        }
    }
}
