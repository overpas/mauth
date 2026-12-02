package by.overpas.mauth.main.di

import by.overpas.mauth.core.account.result.AccountResultStoreFactory
import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
internal object MainFlowProviders {

    @Provides
    @SingleIn(MainFlowScope::class)
    fun stackNavigation(): StackNavigation<Config> =
        StackNavigation()

    @Provides
    @SingleIn(MainFlowScope::class)
    fun accountResults(
        componentContext: ComponentContext,
        storeFactory: AccountResultStoreFactory,
        factory: AccountResults.Factory,
    ): AccountResults =
        factory.create(componentContext.instanceKeeper.getStore { storeFactory.create() })
}
