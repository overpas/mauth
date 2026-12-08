package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.export.di.ExportScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

object ExportSessionStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.AccountsLoaded -> copy(
                accounts = message.accounts,
                tickedIds = message.accounts.exportableIn(way).map(ExportAccount::id).toSet(),
            )

            is Message.WayChosen -> copy(
                way = message.way,
                step = Step.Choose,
                tickedIds = accounts.exportableIn(message.way).map(ExportAccount::id).toSet(),
            )

            is Message.TickToggled -> copy(
                tickedIds = if (message.id in tickedIds) {
                    tickedIds - message.id
                } else {
                    tickedIds + message.id
                },
            )

            Message.AllTickToggled -> copy(
                tickedIds = accounts
                    .exportableIn(way)
                    .map(ExportAccount::id)
                    .toSet()
                    .let { allIds -> if (tickedIds == allIds) emptySet() else allIds },
            )

            is Message.CodesBuilt -> copy(
                codes = message.codes,
                codeIndex = 0,
                step = Step.Codes,
                isWarningShown = false,
            )

            is Message.CodeMoved -> copy(codeIndex = message.index)

            is Message.StepChanged -> copy(step = message.step)

            Message.WarningOpened -> copy(isWarningShown = true)

            Message.WarningClosed -> copy(isWarningShown = false)
        }
    }

    sealed interface Intent {

        data object OnTransferCodesClick : Intent

        data object OnSingleCodesClick : Intent

        data object OnBackClick : Intent

        data class OnTickClick(val id: String) : Intent

        data object OnTickAllClick : Intent

        data object OnShowCodesClick : Intent

        data object OnConfirmWarningClick : Intent

        data object OnCancelWarningClick : Intent

        data object OnPreviousClick : Intent

        data object OnNextClick : Intent

        data object OnCloseClick : Intent

        data object OnDoneClick : Intent
    }

    internal sealed interface Action {

        data object Load : Action
    }

    internal sealed interface Message {

        data class AccountsLoaded(val accounts: List<ExportAccount>) : Message

        data class WayChosen(val way: Way) : Message

        data class TickToggled(val id: String) : Message

        data object AllTickToggled : Message

        data class CodesBuilt(val codes: List<ExportCode>) : Message

        data class CodeMoved(val index: Int) : Message

        data class StepChanged(val step: Step) : Message

        data object WarningOpened : Message

        data object WarningClosed : Message
    }

    sealed interface Label {

        data object Close : Label
    }

    data class State(
        val accounts: List<ExportAccount> = emptyList(),
        val tickedIds: Set<String> = emptySet(),
        val codes: List<ExportCode> = emptyList(),
        val codeIndex: Int = 0,
        val step: Step = Step.Pick,
        val way: Way = Way.TransferCodes,
        val isWarningShown: Boolean = false,
    )

    enum class Way {

        TransferCodes,
        SingleCodes,
    }

    enum class Step {

        Pick,
        Choose,
        Codes,
    }

    @Inject
    @ContributesBinding(ExportScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: ExportSessionExecutorFactory,
    ) : ExportSessionStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = ExportSessionStore::class.qualifiedName,
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.Load)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
