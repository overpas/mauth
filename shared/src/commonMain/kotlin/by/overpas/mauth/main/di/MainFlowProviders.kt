package by.overpas.mauth.main.di

import by.overpas.mauth.core.account.result.AccountResultStore
import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.core.account.result.StoreAccountResults
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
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
        factory: AccountResultStore.Factory,
    ): AccountResults =
        StoreAccountResults(componentContext.instanceKeeper.getStore { factory.create() })
}
