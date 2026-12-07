package by.overpas.mauth.feature.edit

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.edit.account.EditAccountSavedInput
import by.overpas.mauth.feature.edit.account.EditAccountStore
import by.overpas.mauth.feature.edit.account.EditAccountStoreFactory
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

interface EditAccountComponent {

    val state: StateFlow<EditAccountState>

    fun onNameChanged(name: String)

    fun onIssuerChanged(issuer: String)

    fun onNoteChanged(note: String)

    fun onSaveClick()

    fun onBackClick()

    interface Factory {

        fun create(componentContext: ComponentContext): EditAccountComponent
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
internal class DefaultEditAccountComponent(
    @Assisted componentContext: ComponentContext,
    storeFactory: EditAccountStoreFactory,
    private val navigator: EditAccountNavigator,
    private val accountResults: AccountResults,
) : EditAccountComponent,
    ComponentContext by componentContext {

    private val savedInput =
        stateKeeper.consume(SAVED_INPUT_KEY, EditAccountSavedInput.serializer())

    private val store = instanceKeeper.getStore {
        storeFactory.create(savedInput)
    }

    override val state: StateFlow<EditAccountState> = store.stateFlow
        .map(::EditAccountState)
        .stateIn(
            scope = instanceScope,
            started = componentSharing,
            initialValue = EditAccountState(),
        )

    init {
        stateKeeper.register(SAVED_INPUT_KEY, EditAccountSavedInput.serializer()) {
            EditAccountSavedInput(store.state)
        }
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: EditAccountStore.Label) {
        when (label) {
            is EditAccountStore.Label.Saved -> {
                accountResults.post(AccountResult.Edited(label.accountId))
                navigator.navigateBack()
            }

            EditAccountStore.Label.NavigateBack -> {
                navigator.navigateBack()
            }
        }
    }

    override fun onNameChanged(name: String) {
        store.accept(EditAccountStore.Intent.OnNameChange(name))
    }

    override fun onIssuerChanged(issuer: String) {
        store.accept(EditAccountStore.Intent.OnIssuerChange(issuer))
    }

    override fun onNoteChanged(note: String) {
        store.accept(EditAccountStore.Intent.OnNoteChange(note))
    }

    override fun onSaveClick() {
        store.accept(EditAccountStore.Intent.OnSaveClick)
    }

    override fun onBackClick() {
        store.accept(EditAccountStore.Intent.OnBackClick)
    }

    private companion object {

        const val SAVED_INPUT_KEY = "EditAccountSavedInput"
    }

    @AssistedFactory
    internal abstract class Factory : EditAccountComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
        ): DefaultEditAccountComponent
    }
}

class PreviewEditAccountComponent : EditAccountComponent {

    override val state: StateFlow<EditAccountState> = MutableStateFlow(EditAccountState())

    override fun onNameChanged(name: String) =
        Unit

    override fun onIssuerChanged(issuer: String) =
        Unit

    override fun onNoteChanged(note: String) =
        Unit

    override fun onSaveClick() =
        Unit

    override fun onBackClick() =
        Unit
}
