package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.camera.access.CameraAccessOutcome
import by.overpas.mauth.core.camera.access.CameraAccessRequests
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.add.AccountAddStoreFactory
import by.overpas.mauth.feature.accounts.image.AccountImageStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

private const val SCAN_REQUEST_KEY = "scan"

interface AccountsAddComponent {

    val state: StateFlow<AccountsAddState>

    fun onNewAccountClick()

    fun onNewAccountMenuDismiss()

    fun onScanClick()

    fun onEnterManuallyClick()

    fun onImportClick()

    fun onChooseImageClick()

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            cameraAccessRequests: CameraAccessRequests,
            imageStore: Store<
                AccountImageStore.Intent,
                AccountImageStore.State,
                AccountImageStore.Label,
                >,
        ): AccountsAddComponent
    }
}

@AssistedInject
internal class DefaultAccountsAddComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val cameraAccessRequests: CameraAccessRequests,
    @Assisted
    private val imageStore: Store<
        AccountImageStore.Intent,
        AccountImageStore.State,
        AccountImageStore.Label,
        >,
    storeFactory: AccountAddStoreFactory,
    private val navigator: AccountsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsAddComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        storeFactory.create(autoInit = true)
    }

    private val closeMenuCallback = BackCallback(isEnabled = false) { onNewAccountMenuDismiss() }

    override val state: StateFlow<AccountsAddState> =
        store.stateFlow
            .map { storeState ->
                AccountsAddState(
                    isMenuOpen = storeState.isMenuOpen,
                    isCameraAvailable = storeState.isCameraAvailable,
                )
            }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = AccountsAddState(),
            )

    init {
        backHandler.register(closeMenuCallback)
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
            cameraAccessRequests.outcomes
                .onEach(::handleCameraAccessOutcome)
                .launchIn(instanceScope)
            store.stateFlow
                .onEach { storeState -> closeMenuCallback.isEnabled = storeState.isMenuOpen }
                .launchIn(instanceScope)
            imageStore.stateFlow
                .onEach { imageState ->
                    store.accept(AccountAddStore.Intent.OnReadingChange(imageState.isReading))
                }
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: AccountAddStore.Label) {
        when (label) {
            AccountAddStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }

            AccountAddStore.Label.NavigateToImport -> {
                navigator.navigateToImport()
            }

            AccountAddStore.Label.RequestScan -> {
                cameraAccessRequests.request(SCAN_REQUEST_KEY)
            }

            AccountAddStore.Label.RequestImage -> {
                imageStore.accept(AccountImageStore.Intent.OnImageRequest)
            }
        }
    }

    private fun handleCameraAccessOutcome(outcome: CameraAccessOutcome) {
        when (outcome) {
            is CameraAccessOutcome.Granted -> {
                navigator.navigateToScan()
            }

            CameraAccessOutcome.EnterManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    override fun onNewAccountClick() {
        store.accept(AccountAddStore.Intent.OnAddButtonClick)
    }

    override fun onNewAccountMenuDismiss() {
        store.accept(AccountAddStore.Intent.OnAddMenuDismiss)
    }

    override fun onScanClick() {
        store.accept(AccountAddStore.Intent.OnScanClick)
    }

    override fun onEnterManuallyClick() {
        store.accept(AccountAddStore.Intent.OnEnterManuallyClick)
    }

    override fun onImportClick() {
        store.accept(AccountAddStore.Intent.OnImportClick)
    }

    override fun onChooseImageClick() {
        store.accept(AccountAddStore.Intent.OnChooseImageClick)
    }

    @AssistedFactory
    internal abstract class Factory : AccountsAddComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            cameraAccessRequests: CameraAccessRequests,
            imageStore: Store<
                AccountImageStore.Intent,
                AccountImageStore.State,
                AccountImageStore.Label,
                >,
        ): DefaultAccountsAddComponent
    }
}
