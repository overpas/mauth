package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.arch.stateInComponent
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import com.arkivanov.decompose.ComponentContext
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
import kotlin.time.Duration

interface AddManualComponent {

    val state: StateFlow<AddManualState>

    fun onNameChanged(name: String)

    fun onIssuerChanged(issuer: String)

    fun onSecretChanged(secret: String)

    fun onNoteChanged(note: String)

    fun onAdditionalPropertiesClick()

    fun onSelectType(type: OtpType)

    fun onSelectHashingAlgorithm(hashingAlgorithm: HashingAlgorithm)

    fun onPeriodChanged(period: Duration)

    fun onCounterChanged(counter: Long?)

    fun onDigitsChanged(digits: Int)

    fun onSaveClick()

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
) : AddManualComponent, ComponentContext by componentContext {

    @AssistedFactory
    abstract class Factory : AddManualComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAddManualComponent
    }

    private val store = instanceKeeper.getStore {
        storeFactory.create()
    }

    override val state: StateFlow<AddManualState> = store.stateFlow
        .map(::AddManualState)
        .stateInComponent(AddManualState())

    init {
        store.labels
            .onEach(::handleLabel)
            .launchIn(instanceScope)
    }

    private fun handleLabel(label: AddManualStore.Label) {
        when (label) {
            AddManualStore.Label.OnSaved -> {
                navigator.navigateToMainMenu()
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
        store.accept(AddManualStore.Intent.OnAdditionalPropsClick)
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

    override fun onCounterChanged(counter: Long?) {
        store.accept(AddManualStore.Intent.OnCounterChange(counter))
    }

    override fun onDigitsChanged(digits: Int) {
        store.accept(AddManualStore.Intent.OnDigitsChange(digits))
    }

    override fun onSaveClick() {
        store.accept(AddManualStore.Intent.OnSaveClick)
    }
}

class PreviewAddManualComponent : AddManualComponent {

    override val state: StateFlow<AddManualState> = MutableStateFlow(AddManualState())

    override fun onNameChanged(name: String) {
        TODO("Not yet implemented")
    }

    override fun onIssuerChanged(issuer: String) {
        TODO("Not yet implemented")
    }

    override fun onSecretChanged(secret: String) {
        TODO("Not yet implemented")
    }

    override fun onNoteChanged(note: String) {
        TODO("Not yet implemented")
    }

    override fun onAdditionalPropertiesClick() {
        TODO("Not yet implemented")
    }

    override fun onSelectType(type: OtpType) {
        TODO("Not yet implemented")
    }

    override fun onSelectHashingAlgorithm(hashingAlgorithm: HashingAlgorithm) {
        TODO("Not yet implemented")
    }

    override fun onPeriodChanged(period: Duration) {
        TODO("Not yet implemented")
    }

    override fun onCounterChanged(counter: Long?) {
        TODO("Not yet implemented")
    }

    override fun onDigitsChanged(digits: Int) {
        TODO("Not yet implemented")
    }

    override fun onSaveClick() {
        TODO("Not yet implemented")
    }
}
