package by.overpas.notes.feature.note.list

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.notes.feature.note.list.NoteListStore.Action
import by.overpas.notes.feature.note.list.NoteListStore.Intent
import by.overpas.notes.feature.note.list.NoteListStore.Label
import by.overpas.notes.feature.note.list.NoteListStore.Message
import by.overpas.notes.feature.note.list.NoteListStore.State
import by.overpas.notes.feature.note.list.di.NoteListScope
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(NoteListScope::class)
internal class NoteListExecutorFactory(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers:
    Map<KClass<*>, IntentHandler<State, Message, Action, Label, Intent>>,
    private val actionHandlers:
    Map<KClass<*>, ActionHandler<State, Message, Action, Label, Action>>,
) : () -> Executor<Intent, Action, State, Message, Label> {

    override fun invoke(): Executor<Intent, Action, State, Message, Label> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(mainDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
            actionHandlers = actionHandlers,
        )
}
