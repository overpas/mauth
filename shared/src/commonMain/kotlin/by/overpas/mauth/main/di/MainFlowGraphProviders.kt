package by.overpas.mauth.main.di

import by.overpas.mauth.feature.accounts.di.AccountsFlowDependencies
import by.overpas.mauth.feature.add.importing.di.ImportFlowDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualFlowDependencies
import by.overpas.mauth.feature.add.scan.di.ScanFlowDependencies
import by.overpas.mauth.feature.edit.di.EditAccountFlowDependencies
import by.overpas.mauth.feature.export.di.ExportFlowDependencies
import by.overpas.mauth.feature.lock.di.LockFlowDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncFlowDependencies
import by.overpas.mauth.main.MainFlowChildFactory
import by.overpas.mauth.main.MainFlowNavigationStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface MainFlowGraphProviders :
    AccountsFlowDependencies,
    AddManualFlowDependencies,
    ScanFlowDependencies,
    ImportFlowDependencies,
    EditAccountFlowDependencies,
    ExportFlowDependencies,
    GoogleDriveSyncFlowDependencies,
    LockFlowDependencies {

    @Provides
    @SingleIn(MainFlowScope::class)
    fun mainFlowNavigationStore(
        componentContext: ComponentContext,
        childFactory: MainFlowChildFactory<MainFlowNavigationStore.Config>,
        stackNavigation: StackNavigation<MainFlowNavigationStore.Config>,
    ): MainFlowNavigationStore =
        MainFlowNavigationStore(
            componentContext = componentContext,
            mainFlowGraphProviders = this,
            childFactory = childFactory,
            stackNavigation = stackNavigation,
        )
}
