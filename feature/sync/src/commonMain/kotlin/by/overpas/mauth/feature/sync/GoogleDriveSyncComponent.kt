package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.arch.lifecycleScope
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.lock.confirmation.ConfirmationRequests
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore
import by.overpas.mauth.feature.sync.settings.SyncSettingsStoreFactory
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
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

private const val TURN_ON_REQUEST_KEY = "sync-on"
private const val DELETE_REQUEST_KEY = "sync-delete"

interface GoogleDriveSyncComponent {

    val state: StateFlow<GoogleDriveSyncState>

    fun onBackClick()

    fun onSwitchClick()

    fun onSignInAgainClick()

    fun onConsentShown()

    fun onConsentResult(result: Result<AccessToken>)

    fun onKeepBackupClick()

    fun onDeleteBackupClick()

    fun onDeleteConfirmClick()

    fun onDismiss()

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            confirmationRequests: ConfirmationRequests,
        ): GoogleDriveSyncComponent
    }
}

@AssistedInject
internal class DefaultGoogleDriveSyncComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted private val confirmationRequests: ConfirmationRequests,
    storeFactory: SyncSettingsStoreFactory,
    private val navigator: GoogleDriveSyncNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    @MainDispatcher mainDispatcher: CoroutineDispatcher,
) : GoogleDriveSyncComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore { storeFactory.create() }

    private val backCallback = BackCallback(isEnabled = false) {
        store.accept(SyncSettingsStore.Intent.OnDismiss)
    }

    override val state: StateFlow<GoogleDriveSyncState> =
        store.stateFlow
            .map(SyncSettingsStore.State::toGoogleDriveSyncState)
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = GoogleDriveSyncState(),
            )

    init {
        backHandler.register(backCallback)
        lifecycle.doOnResume {
            store.accept(SyncSettingsStore.Intent.OnResume)
        }
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(lifecycleScope(mainDispatcher))
            confirmationRequests.confirmedRequestKeys
                .onEach(::handleConfirmed)
                .launchIn(lifecycleScope(mainDispatcher))
            store.stateFlow
                .onEach { storeState -> backCallback.isEnabled = storeState.turnOffStep != null }
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: SyncSettingsStore.Label) {
        when (label) {
            SyncSettingsStore.Label.Close -> {
                navigator.close()
            }

            SyncSettingsStore.Label.RequestTurnOnConfirmation -> {
                confirmationRequests.request(TURN_ON_REQUEST_KEY)
            }
        }
    }

    private fun handleConfirmed(requestKey: String) {
        when (requestKey) {
            TURN_ON_REQUEST_KEY -> store.accept(SyncSettingsStore.Intent.OnTurnOnConfirmed)
            DELETE_REQUEST_KEY -> store.accept(SyncSettingsStore.Intent.OnDeleteConfirmed)
        }
    }

    override fun onBackClick() {
        store.accept(SyncSettingsStore.Intent.OnBackClick)
    }

    override fun onSwitchClick() {
        store.accept(SyncSettingsStore.Intent.OnSwitchClick)
    }

    override fun onSignInAgainClick() {
        store.accept(SyncSettingsStore.Intent.OnSignInAgainClick)
    }

    override fun onConsentShown() {
        store.accept(SyncSettingsStore.Intent.OnConsentShown)
    }

    override fun onConsentResult(result: Result<AccessToken>) {
        store.accept(SyncSettingsStore.Intent.OnConsentResult(result))
    }

    override fun onKeepBackupClick() {
        store.accept(SyncSettingsStore.Intent.OnKeepBackupClick)
    }

    override fun onDeleteBackupClick() {
        store.accept(SyncSettingsStore.Intent.OnDeleteBackupClick)
    }

    override fun onDeleteConfirmClick() {
        confirmationRequests.request(DELETE_REQUEST_KEY)
    }

    override fun onDismiss() {
        store.accept(SyncSettingsStore.Intent.OnDismiss)
    }

    @AssistedFactory
    internal abstract class Factory : GoogleDriveSyncComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            confirmationRequests: ConfirmationRequests,
        ): DefaultGoogleDriveSyncComponent
    }
}
