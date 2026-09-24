package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.feature.otp.OtpStore.Action
import by.overpas.mauth.feature.otp.OtpStore.Message
import by.overpas.mauth.feature.otp.OtpStore.State
import by.overpas.mauth.feature.otp.di.OtpScope
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(OtpScope::class)
internal class OtpExecutorFactory(
    @ComputationDispatcher
    private val computationDispatcher: CoroutineDispatcher,
    @MainDispatcher
    private val mainDispatcher: CoroutineDispatcher,
    private val actionHandlers: Map<KClass<*>, ActionHandler<State, Message, Action, Nothing, Action>>,
) : () -> Executor<Nothing, Action, State, Message, Nothing> {

    override fun invoke(): Executor<Nothing, Action, State, Message, Nothing> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(computationDispatcher),
            mainDispatcher = mainDispatcher,
            actionHandlers = actionHandlers,
        )
}
