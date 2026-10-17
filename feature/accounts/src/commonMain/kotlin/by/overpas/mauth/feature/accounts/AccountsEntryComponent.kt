package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.add.AccountAddStoreFactory
import by.overpas.mauth.feature.add.scan.ScanComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn

interface AccountsEntryComponent :
    AccountsEntryChoiceComponent,
    AccountsEntryPermissionComponent {

    val state: StateFlow<AccountsEntryState>

    val scanSlot: Value<ChildSlot<*, ScanComponent>>

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            navigateToAddManually: () -> Unit,
            onAccountAdded: (String) -> Unit,
        ): AccountsEntryComponent
    }
}

@AssistedInject
internal class DefaultAccountsEntryComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted private val navigateToAddManually: () -> Unit,
    @Assisted onAccountAdded: (String) -> Unit,
    storeFactory: AccountAddStoreFactory,
    scanComponentFactory: ScanComponent.Factory,
) : AccountsEntryComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        storeFactory.create(autoInit = true)
    }

    private val scanNavigation = SlotNavigation<AccountsScanConfig>()

    private val scanNavigator = AccountsScanNavigator(
        scanNavigation = scanNavigation,
        onManualEntry = navigateToAddManually,
        onAdded = onAccountAdded,
    )

    private val cameraAccessRequestChannel = Channel<Unit>(Channel.BUFFERED)

    private val closeMenuCallback = BackCallback(isEnabled = false) { onAddMenuDismiss() }

    override val state: StateFlow<AccountsEntryState> = store.stateFlow
        .map { storeState -> AccountsEntryState(isMenuOpen = storeState.isMenuOpen, sheet = storeState.sheet) }
        .stateIn(instanceScope, componentSharing, AccountsEntryState())

    override val scanSlot: Value<ChildSlot<*, ScanComponent>> = childSlot(
        source = scanNavigation,
        serializer = AccountsScanConfig.serializer(),
        handleBackButton = false,
        childFactory = { _, childContext -> scanComponentFactory.create(childContext, scanNavigator) },
    )

    override val cameraAccessRequests: Flow<Unit> = cameraAccessRequestChannel.receiveAsFlow()

    init {
        backHandler.register(closeMenuCallback)
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
            store.stateFlow
                .onEach { storeState -> closeMenuCallback.isEnabled = storeState.isMenuOpen }
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: AccountAddStore.Label) {
        when (label) {
            AccountAddStore.Label.NavigateToAddManually -> {
                navigateToAddManually()
            }

            AccountAddStore.Label.OpenScanner -> {
                scanNavigation.activate(AccountsScanConfig)
            }

            AccountAddStore.Label.RequestCameraAccess -> {
                cameraAccessRequestChannel.trySend(Unit)
            }
        }
    }

    override fun onAddClick() {
        store.accept(AccountAddStore.Intent.OnAddButtonClick)
    }

    override fun onAddMenuDismiss() {
        store.accept(AccountAddStore.Intent.OnAddMenuDismiss)
    }

    override fun onScanClick() {
        store.accept(AccountAddStore.Intent.OnScanClick)
    }

    override fun onEnterManuallyClick() {
        store.accept(AccountAddStore.Intent.OnEnterManuallyClick)
    }

    override fun onCameraSheetDismiss() {
        store.accept(AccountAddStore.Intent.OnCameraSheetDismiss)
    }

    override fun onUseCameraClick() {
        store.accept(AccountAddStore.Intent.OnUseCameraClick)
    }

    override fun onCameraAccessResult(isGranted: Boolean) {
        store.accept(AccountAddStore.Intent.OnCameraAccessResult(isGranted))
    }

    override fun onOpenSettingsClick() {
        store.accept(AccountAddStore.Intent.OnOpenSettingsClick)
    }

    @AssistedFactory
    internal abstract class Factory : AccountsEntryComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            navigateToAddManually: () -> Unit,
            onAccountAdded: (String) -> Unit,
        ): DefaultAccountsEntryComponent
    }
}
