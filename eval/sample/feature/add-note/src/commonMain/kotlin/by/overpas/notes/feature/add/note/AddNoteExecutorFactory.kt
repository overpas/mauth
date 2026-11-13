package by.overpas.notes.feature.add.note

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.notes.feature.add.note.AddNoteStore.Intent
import by.overpas.notes.feature.add.note.AddNoteStore.Label
import by.overpas.notes.feature.add.note.AddNoteStore.Message
import by.overpas.notes.feature.add.note.AddNoteStore.State
import by.overpas.notes.feature.add.note.di.AddNoteScope
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(AddNoteScope::class)
internal class AddNoteExecutorFactory(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers:
    Map<KClass<*>, IntentHandler<State, Message, Nothing, Label, Intent>>,
) : () -> Executor<Intent, Nothing, State, Message, Label> {

    override fun invoke(): Executor<Intent, Nothing, State, Message, Label> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(mainDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
        )
}
