package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.feature.accounts.image.AccountImageStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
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

interface AccountsImageComponent {

    val state: StateFlow<AccountsImageState>

    fun onLaunch()

    fun onPicked(image: PickedImage?)

    fun onProblemDismiss()

    fun onChooseAnotherClick()

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            store: Store<
                AccountImageStore.Intent,
                AccountImageStore.State,
                AccountImageStore.Label,
                >,
            notificationStore: Store<
                AccountNotificationStore.Intent,
                AccountNotificationStore.State,
                Nothing,
                >,
        ): AccountsImageComponent
    }
}

@AssistedInject
internal class DefaultAccountsImageComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val store: Store<
        AccountImageStore.Intent,
        AccountImageStore.State,
        AccountImageStore.Label,
        >,
    @Assisted
    private val notificationStore: Store<
        AccountNotificationStore.Intent,
        AccountNotificationStore.State,
        Nothing,
        >,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsImageComponent,
    ComponentContext by componentContext {

    override val state: StateFlow<AccountsImageState> =
        store.stateFlow
            .map { storeState ->
                AccountsImageState(
                    isPickerRequested = storeState.isPickerRequested,
                    isReading = storeState.isReading,
                    isReadingShown = storeState.isReadingShown,
                    problem = storeState.problem,
                )
            }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = AccountsImageState(),
            )

    init {
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: AccountImageStore.Label) {
        when (label) {
            is AccountImageStore.Label.AccountAdded -> {
                notificationStore.accept(
                    AccountNotificationStore.Intent.Post(
                        AccountsNotification.AccountAdded(label.accountId),
                    ),
                )
            }
        }
    }

    override fun onLaunch() {
        store.accept(AccountImageStore.Intent.OnPickerLaunch)
    }

    override fun onPicked(image: PickedImage?) {
        store.accept(AccountImageStore.Intent.OnImagePicked(image))
    }

    override fun onProblemDismiss() {
        store.accept(AccountImageStore.Intent.OnProblemDismiss)
    }

    override fun onChooseAnotherClick() {
        store.accept(AccountImageStore.Intent.OnChooseAnotherClick)
    }

    @AssistedFactory
    internal abstract class Factory : AccountsImageComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            store: Store<
                AccountImageStore.Intent,
                AccountImageStore.State,
                AccountImageStore.Label,
                >,
            notificationStore: Store<
                AccountNotificationStore.Intent,
                AccountNotificationStore.State,
                Nothing,
                >,
        ): DefaultAccountsImageComponent
    }
}
