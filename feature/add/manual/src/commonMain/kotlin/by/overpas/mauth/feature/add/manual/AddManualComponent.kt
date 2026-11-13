package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.instancekeeper.InstanceKeeper
import com.arkivanov.essenty.instancekeeper.getOrCreate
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

interface AddManualComponent : AddManualFieldEditing {

    val state: StateFlow<AddManualState>

    fun onAdditionalPropertiesClick()

    fun onSecretRevealClick()

    fun onSaveClick()

    fun onBackClick()

    interface Factory {

        fun create(componentContext: ComponentContext): AddManualComponent
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
internal class DefaultAddManualComponent(
    @Assisted componentContext: ComponentContext,
    storeFactory: AddManualStoreFactory,
    private val navigator: AddManualNavigator,
) : AddManualComponent,
    ComponentContext by componentContext {

    private val savedInput = stateKeeper.consume(SAVED_INPUT_KEY, AddManualSavedInput.serializer())

    private val store = instanceKeeper.getStore {
        storeFactory.create(savedInput)
    }

    private val secretReveal = instanceKeeper.getOrCreate { SecretReveal() }

    override val state: StateFlow<AddManualState> = combine(
        store.stateFlow,
        secretReveal.revealed,
    ) { storeState, isSecretRevealed ->
        AddManualState(storeState).copy(isSecretRevealed = isSecretRevealed)
    }
        .stateIn(scope = instanceScope, started = componentSharing, initialValue = AddManualState())

    init {
        stateKeeper.register(SAVED_INPUT_KEY, AddManualSavedInput.serializer()) {
            AddManualSavedInput(store.state)
        }
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: AddManualStore.Label) {
        when (label) {
            AddManualStore.Label.OnSaved -> {
                navigator.navigateBack()
            }

            AddManualStore.Label.NavigateBack -> {
                navigator.navigateBack()
            }
        }
    }

    override fun onNameChanged(name: String) {
        store.accept(AddManualStore.Intent.OnNameChange(name))
    }

    override fun onIssuerChanged(issuer: String) {
        store.accept(AddManualStore.Intent.OnIssuerChange(issuer))
    }

    override fun onSecretChanged(secret: String) {
        store.accept(AddManualStore.Intent.OnSecretChange(secret))
    }

    override fun onNoteChanged(note: String) {
        store.accept(AddManualStore.Intent.OnNoteChange(note))
    }

    override fun onAdditionalPropertiesClick() {
        store.accept(AddManualStore.Intent.OnAdditionalPropertiesClick)
    }

    override fun onSelectType(type: OtpType) {
        store.accept(AddManualStore.Intent.OnTypeChange(type))
    }

    override fun onSelectHashingAlgorithm(hashingAlgorithm: HashingAlgorithm) {
        store.accept(AddManualStore.Intent.OnHashingAlgorithmChange(hashingAlgorithm))
    }

    override fun onPeriodChanged(period: Duration) {
        store.accept(AddManualStore.Intent.OnPeriodChange(period))
    }

    override fun onCounterChanged(counter: Long) {
        store.accept(AddManualStore.Intent.OnCounterChange(counter))
    }

    override fun onDigitsChanged(digits: Int) {
        store.accept(AddManualStore.Intent.OnDigitsChange(digits))
    }

    override fun onSecretRevealClick() {
        secretReveal.revealed.update { !it }
    }

    override fun onSaveClick() {
        store.accept(AddManualStore.Intent.OnSaveClick)
    }

    override fun onBackClick() {
        store.accept(AddManualStore.Intent.OnBackClick)
    }

    private companion object {

        const val SAVED_INPUT_KEY = "AddManualSavedInput"
    }

    private class SecretReveal : InstanceKeeper.Instance {

        val revealed = MutableStateFlow(false)
    }

    @AssistedFactory
    internal abstract class Factory : AddManualComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAddManualComponent
    }
}

class PreviewAddManualComponent : AddManualComponent {

    override val state: StateFlow<AddManualState> = MutableStateFlow(AddManualState())

    override fun onNameChanged(name: String) =
        Unit

    override fun onIssuerChanged(issuer: String) =
        Unit

    override fun onSecretChanged(secret: String) =
        Unit

    override fun onNoteChanged(note: String) =
        Unit

    override fun onAdditionalPropertiesClick() =
        Unit

    override fun onSelectType(type: OtpType) =
        Unit

    override fun onSelectHashingAlgorithm(hashingAlgorithm: HashingAlgorithm) =
        Unit

    override fun onPeriodChanged(period: Duration) =
        Unit

    override fun onCounterChanged(counter: Long) =
        Unit

    override fun onDigitsChanged(digits: Int) =
        Unit

    override fun onSecretRevealClick() =
        Unit

    override fun onSaveClick() =
        Unit

    override fun onBackClick() =
        Unit
}
