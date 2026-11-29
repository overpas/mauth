package by.overpas.mauth.main.di

import by.overpas.mauth.feature.accounts.di.AccountsRootDependencies
import by.overpas.mauth.feature.add.importing.di.ImportRootDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualRootDependencies
import by.overpas.mauth.feature.add.scan.di.ScanRootDependencies
import by.overpas.mauth.feature.export.di.ExportRootDependencies
import by.overpas.mauth.feature.lock.di.LockRootDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncRootDependencies
import by.overpas.mauth.main.DefaultMainFlowComponent
import by.overpas.mauth.main.MainFlowChildFactory
import by.overpas.mauth.main.MainFlowNavigator
import by.overpas.mauth.main.MainFlowStackNavigator
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface MainFlowGraphProviders :
    AccountsRootDependencies,
    AddManualRootDependencies,
    ScanRootDependencies,
    ImportRootDependencies,
    ExportRootDependencies,
    GoogleDriveSyncRootDependencies,
    LockRootDependencies {

    @Provides
    @SingleIn(MainFlowScope::class)
    fun mainFlowNavigator(
        componentContext: ComponentContext,
        childFactory: MainFlowChildFactory<DefaultMainFlowComponent.Config>,
        stackNavigation: StackNavigation<DefaultMainFlowComponent.Config>,
    ): MainFlowNavigator =
        MainFlowStackNavigator(
            componentContext = componentContext,
            mainFlowGraphProviders = this,
            childFactory = childFactory,
            stackNavigation = stackNavigation,
        )
}
