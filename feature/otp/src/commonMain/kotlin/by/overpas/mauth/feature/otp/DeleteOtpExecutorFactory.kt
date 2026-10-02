package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import by.overpas.mauth.feature.otp.di.OtpScope
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(OtpScope::class)
internal class DeleteOtpExecutorFactory(
    @ComputationDispatcher
    private val computationDispatcher: CoroutineDispatcher,
    @MainDispatcher
    private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers: Map<KClass<*>, IntentHandler<State, Message, Nothing, Nothing, Intent>>,
) : () -> Executor<Intent, Nothing, State, Message, Nothing> {

    override fun invoke(): Executor<Intent, Nothing, State, Message, Nothing> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(computationDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
        )
}
