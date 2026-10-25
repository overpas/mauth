package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import com.arkivanov.mvikotlin.core.store.Executor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

internal class CameraAccessExecutorFactory(
    private val computationDispatcher: CoroutineDispatcher,
    private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers: Map<KClass<*>, IntentHandler<State, Message, Nothing, Label, Intent>>,
) : () -> Executor<Intent, Nothing, State, Message, Label> {

    override fun invoke(): Executor<Intent, Nothing, State, Message, Label> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(computationDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
        )
}
