package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.camera.access.CameraAccessStore
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.image.AccountImageStore
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

private const val SCAN_REQUEST_KEY = "scan"

interface AccountsComponent :
    AccountsListComponent,
    AccountsSearchComponent,
    AccountsMenuComponent,
    AccountsAddComponent,
    AccountsPickerComponent {

    val state: StateFlow<AccountsState>

    fun onAccountAdded(accountId: String)

    fun onImported(count: Int)

    fun interface Factory {

        fun create(componentContext: ComponentContext): AccountsComponent
    }
}

@AssistedInject
internal class DefaultAccountsComponent(
    @Assisted componentContext: ComponentContext,
    storeFactories: AccountsStoreFactories,
    private val navigator: AccountsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsComponent,
    ComponentContext by componentContext {

    private val listStore = instanceKeeper.getStore {
        storeFactories.list.create(autoInit = true)
    }

    private val menuStore = instanceKeeper.getStore {
        storeFactories.menu.create(autoInit = true)
    }

    private val notificationStore = instanceKeeper.getStore {
        storeFactories.notification.create(autoInit = true)
    }

    private val addStore = instanceKeeper.getStore {
        storeFactories.add.create(autoInit = true)
    }

    private val cameraAccessStore = instanceKeeper.getStore {
        storeFactories.cameraAccess.create(autoInit = true)
    }

    private val imageStore = instanceKeeper.getStore {
        storeFactories.image.create(autoInit = true)
    }

    private val closeAddMenuCallback = BackCallback(isEnabled = false) { onNewAccountMenuDismiss() }

    override val state: StateFlow<AccountsState> =
        combine(
            flow = listStore.stateFlow,
            flow2 = menuStore.stateFlow,
            flow3 = notificationStore.stateFlow,
            flow4 = addStore.stateFlow,
            flow5 = combine(
                flow = cameraAccessStore.stateFlow,
                flow2 = imageStore.stateFlow,
                transform = ::Pair,
            ),
        ) { listState, menuState, notificationState, addState, (cameraAccessState, imageState) ->
            val notification = notificationState.notification?.content
            AccountsState(
                items = listState.foundItems,
                isLoaded = listState.isLoaded,
                hasAccounts = listState.hasAccounts,
                searchQuery = listState.query,
                trimmedSearchQuery = listState.trimmedQuery,
                isSearching = listState.isSearching,
                menuAccount = listState.items.find { item -> item.id == menuState.menuAccountId },
                confirmationAccount = listState.items.find { item ->
                    item.id == menuState.confirmationAccountId
                },
                notification = notification,
                markedAccountId = (notification as? AccountsNotification.AccountAdded)?.accountId,
                isAddMenuOpen = addState.isMenuOpen,
                isCameraAvailable = addState.isCameraAvailable,
                cameraAccessStep = cameraAccessState.step,
                isCameraAccessRequested = cameraAccessState.isAccessRequested,
                isImagePickerRequested = imageState.isPickerRequested,
                isImageReadingShown = imageState.isReadingShown,
                imageProblem = imageState.problem,
            )
        }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = AccountsState(items = emptyList()),
            )

    init {
        backHandler.register(closeAddMenuCallback)
        lifecycle.doOnCreate {
            listStore.labels
                .onEach(::handleListLabel)
                .launchIn(instanceScope)
            menuStore.labels
                .onEach(::handleMenuLabel)
                .launchIn(instanceScope)
            addStore.labels
                .onEach(::handleAddLabel)
                .launchIn(instanceScope)
            cameraAccessStore.labels
                .onEach(::handleCameraAccessLabel)
                .launchIn(instanceScope)
            imageStore.labels
                .onEach(::handleImageLabel)
                .launchIn(instanceScope)
            addStore.stateFlow
                .onEach { addState -> closeAddMenuCallback.isEnabled = addState.isMenuOpen }
                .launchIn(instanceScope)
            imageStore.stateFlow
                .onEach { imageState ->
                    addStore.accept(
                        AccountAddStore.Intent.OnReadingChange(imageState.isReading),
                    )
                }
                .launchIn(instanceScope)
        }
    }

    private fun handleListLabel(label: AccountListStore.Label) {
        when (label) {
            is AccountListStore.Label.Notify -> {
                notificationStore.accept(AccountNotificationStore.Intent.Post(label.notification))
            }
        }
    }

    private fun handleMenuLabel(label: AccountMenuStore.Label) {
        when (label) {
            is AccountMenuStore.Label.Notify -> {
                notificationStore.accept(AccountNotificationStore.Intent.Post(label.notification))
            }
        }
    }

    private fun handleAddLabel(label: AccountAddStore.Label) {
        when (label) {
            AccountAddStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }

            AccountAddStore.Label.NavigateToImport -> {
                navigator.navigateToImport()
            }

            AccountAddStore.Label.RequestScan -> {
                cameraAccessStore.accept(CameraAccessStore.Intent.OnScanClick(SCAN_REQUEST_KEY))
            }

            AccountAddStore.Label.RequestImage -> {
                imageStore.accept(AccountImageStore.Intent.OnImageRequest)
            }
        }
    }

    private fun handleImageLabel(label: AccountImageStore.Label) {
        when (label) {
            is AccountImageStore.Label.AccountAdded -> {
                onAccountAdded(label.accountId)
            }
        }
    }

    private fun handleCameraAccessLabel(label: CameraAccessStore.Label) {
        when (label) {
            is CameraAccessStore.Label.AccessGranted -> {
                navigator.navigateToScan()
            }

            CameraAccessStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    override fun onAccountClick(accountId: String) {
        listStore.accept(AccountListStore.Intent.OnAccountClick(accountId))
    }

    override fun onAccountLongClick(accountId: String) {
        menuStore.accept(AccountMenuStore.Intent.OnAccountLongClick(accountId))
    }

    override fun onDismiss() {
        menuStore.accept(AccountMenuStore.Intent.OnMenuDismiss)
    }

    override fun onNextCodeClick() {
        menuStore.accept(AccountMenuStore.Intent.OnNextCodeClick)
    }

    override fun onEditClick() {
        menuStore.accept(AccountMenuStore.Intent.OnEditClick)
    }

    override fun onRemoveClick() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveClick)
    }

    override fun onRemoveConfirm() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveConfirm)
    }

    override fun onRemoveCancel() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveCancel)
    }

    override fun onQueryChange(query: String) {
        listStore.accept(AccountListStore.Intent.OnSearchQueryChange(query))
    }

    override fun onClear() {
        listStore.accept(AccountListStore.Intent.OnSearchClear)
    }

    override fun onNewAccountClick() {
        addStore.accept(AccountAddStore.Intent.OnAddButtonClick)
    }

    override fun onNewAccountMenuDismiss() {
        addStore.accept(AccountAddStore.Intent.OnAddMenuDismiss)
    }

    override fun onImportClick() {
        addStore.accept(AccountAddStore.Intent.OnImportClick)
    }

    override fun onScanClick() {
        addStore.accept(AccountAddStore.Intent.OnScanClick)
    }

    override fun onEnterManuallyClick() {
        addStore.accept(AccountAddStore.Intent.OnEnterManuallyClick)
    }

    override fun onChooseImageClick() {
        addStore.accept(AccountAddStore.Intent.OnChooseImageClick)
    }

    override fun onImageLaunch() {
        imageStore.accept(AccountImageStore.Intent.OnPickerLaunch)
    }

    override fun onImagePicked(image: PickedImage?) {
        imageStore.accept(AccountImageStore.Intent.OnImagePicked(image))
    }

    override fun onImageProblemDismiss() {
        imageStore.accept(AccountImageStore.Intent.OnProblemDismiss)
    }

    override fun onChooseAnotherImageClick() {
        imageStore.accept(AccountImageStore.Intent.OnChooseAnotherClick)
    }

    override fun onCameraAccessStepDismiss() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnStepDismiss)
    }

    override fun onUseCameraClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnUseCameraClick)
    }

    override fun onCameraAccessResult(isGranted: Boolean) {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnAccessResult(isGranted))
    }

    override fun onOpenSettingsClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnOpenSettingsClick)
    }

    override fun onCameraOffManualClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnEnterManuallyClick)
    }

    override fun onAccountAdded(accountId: String) {
        notificationStore.accept(
            AccountNotificationStore.Intent.Post(AccountsNotification.AccountAdded(accountId)),
        )
    }

    override fun onImported(count: Int) {
        notificationStore.accept(
            AccountNotificationStore.Intent.Post(AccountsNotification.AccountsImported(count)),
        )
    }

    @AssistedFactory
    internal abstract class Factory : AccountsComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAccountsComponent
    }
}
