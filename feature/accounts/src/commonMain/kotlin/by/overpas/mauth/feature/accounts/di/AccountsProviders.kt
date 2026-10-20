package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.add.scan.di.ScanAppDependencies
import by.overpas.mauth.feature.add.scan.di.ScanGraph
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory

@BindingContainer
internal object AccountsProviders {

    @Provides
    @SingleIn(AccountsScope::class)
    fun scanComponentFactory(dependencies: AccountsAppDependencies): ScanComponent.Factory =
        createGraphFactory<ScanGraph.Factory>()
            .create(dependencies = dependencies as ScanAppDependencies)
            .componentFactory
}
