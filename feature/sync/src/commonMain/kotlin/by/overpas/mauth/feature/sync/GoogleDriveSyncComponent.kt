package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore
import by.overpas.mauth.feature.sync.toggle.SyncToggleStoreFactory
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

interface GoogleDriveSyncComponent {

    val state: StateFlow<GoogleDriveSyncState>

    fun onBackClick()

    fun onSwitchClick()

    fun onSignInAgainClick()

    fun onConsentResult(result: Result<AccessToken>)

    fun onKeepBackupClick()

    fun onDeleteBackupClick()

    fun onDeleteConfirmClick()

    fun onDismiss()

    fun interface Factory {

        fun create(componentContext: ComponentContext): GoogleDriveSyncComponent
    }
}

@AssistedInject
internal class DefaultGoogleDriveSyncComponent(
    @Assisted componentContext: ComponentContext,
    storeFactory: SyncToggleStoreFactory,
    private val navigator: GoogleDriveSyncNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : GoogleDriveSyncComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore { storeFactory.create() }

    private val backCallback = BackCallback(isEnabled = false) {
        store.accept(SyncToggleStore.Intent.OnDismiss)
    }

    override val state: StateFlow<GoogleDriveSyncState> =
        store.stateFlow
            .map(SyncToggleStore.State::toGoogleDriveSyncState)
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = GoogleDriveSyncState(),
            )

    init {
        backHandler.register(backCallback)
        lifecycle.doOnResume {
            store.accept(SyncToggleStore.Intent.OnResume)
        }
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
            store.stateFlow
                .onEach { storeState -> backCallback.isEnabled = storeState.sheet != null }
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: SyncToggleStore.Label) {
        when (label) {
            SyncToggleStore.Label.Close -> navigator.close()
        }
    }

    override fun onBackClick() {
        store.accept(SyncToggleStore.Intent.OnBackClick)
    }

    override fun onSwitchClick() {
        store.accept(SyncToggleStore.Intent.OnSwitchClick)
    }

    override fun onSignInAgainClick() {
        store.accept(SyncToggleStore.Intent.OnSignInAgainClick)
    }

    override fun onConsentResult(result: Result<AccessToken>) {
        store.accept(SyncToggleStore.Intent.OnConsentResult(result))
    }

    override fun onKeepBackupClick() {
        store.accept(SyncToggleStore.Intent.OnKeepBackupClick)
    }

    override fun onDeleteBackupClick() {
        store.accept(SyncToggleStore.Intent.OnDeleteBackupClick)
    }

    override fun onDeleteConfirmClick() {
        store.accept(SyncToggleStore.Intent.OnDeleteConfirmClick)
    }

    override fun onDismiss() {
        store.accept(SyncToggleStore.Intent.OnDismiss)
    }

    @AssistedFactory
    internal abstract class Factory : GoogleDriveSyncComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
        ): DefaultGoogleDriveSyncComponent
    }
}
