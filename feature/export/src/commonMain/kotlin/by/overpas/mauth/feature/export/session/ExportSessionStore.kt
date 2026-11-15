package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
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
                tickedIds = message.accounts
                    .filter(ExportAccount::isExportable)
                    .map(ExportAccount::id)
                    .toSet(),
                isLoaded = true,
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
                    .filter(ExportAccount::isExportable)
                    .map(ExportAccount::id)
                    .toSet()
                    .let { allIds -> if (tickedIds == allIds) emptySet() else allIds },
            )

            is Message.CodesBuilt -> copy(codes = message.codes, codeIndex = 0)

            is Message.CodeMoved -> copy(codeIndex = message.index)

            Message.Cleared -> State(accountsPerCode = accountsPerCode)
        }
    }

    sealed interface Intent {

        data class OnTickClick(val id: String) : Intent

        data object OnTickAllClick : Intent

        data object OnShowCodesClick : Intent

        data object OnConfirmWarningClick : Intent

        data object OnPreviousClick : Intent

        data object OnNextClick : Intent

        data object OnCloseClick : Intent
    }

    internal sealed interface Action {

        data object Load : Action
    }

    internal sealed interface Message {

        data class AccountsLoaded(val accounts: List<ExportAccount>) : Message

        data class TickToggled(val id: String) : Message

        data object AllTickToggled : Message

        data class CodesBuilt(val codes: List<ExportCode>) : Message

        data class CodeMoved(val index: Int) : Message

        data object Cleared : Message
    }

    sealed interface Label {

        data object OpenWarning : Label

        data object OpenCodes : Label

        data object Close : Label
    }

    data class State(
        val accountsPerCode: Int = 1,
        val isLoaded: Boolean = false,
        val accounts: List<ExportAccount> = emptyList(),
        val tickedIds: Set<String> = emptySet(),
        val codes: List<ExportCode> = emptyList(),
        val codeIndex: Int = 0,
    )

    @Inject
    @ContributesBinding(ExportScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: ExportSessionExecutorFactory,
        private val encoder: GoogleMigrationEncoder,
    ) : ExportSessionStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = ExportSessionStore::class.qualifiedName,
                initialState = State(accountsPerCode = encoder.accountsPerCode),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.Load)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
