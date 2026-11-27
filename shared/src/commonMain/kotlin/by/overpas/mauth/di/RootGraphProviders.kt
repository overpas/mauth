package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.DefaultRootComponent.LockConfig
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootLockNavigator
import by.overpas.mauth.RootLockSlotNavigator
import by.overpas.mauth.RootNavigator
import by.overpas.mauth.RootStackNavigator
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.feature.accounts.di.AccountsRootDependencies
import by.overpas.mauth.feature.add.importing.di.ImportRootDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualRootDependencies
import by.overpas.mauth.feature.add.scan.di.ScanRootDependencies
import by.overpas.mauth.feature.export.di.ExportRootDependencies
import by.overpas.mauth.feature.lock.di.LockRootDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncRootDependencies
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

internal interface RootGraphProviders :
    AccountsRootDependencies,
    AddManualRootDependencies,
    ScanRootDependencies,
    ImportRootDependencies,
    ExportRootDependencies,
    GoogleDriveSyncRootDependencies,
    LockRootDependencies {

    @Provides
    @SingleIn(RootScope::class)
    fun rootNavigator(
        componentContext: ComponentContext,
        childFactory: RootChildFactory<DefaultRootComponent.Config>,
        stackNavigation: StackNavigation<DefaultRootComponent.Config>,
    ): RootNavigator =
        RootStackNavigator(
            componentContext = componentContext,
            rootGraphProviders = this,
            childFactory = childFactory,
            stackNavigation = stackNavigation,
        )

    @Provides
    @SingleIn(RootScope::class)
    fun rootLockNavigator(
        componentContext: ComponentContext,
        appLock: AppLock,
        lockChildBuilder: LockChildBuilder,
        slotNavigation: SlotNavigation<LockConfig>,
        @MainDispatcher mainDispatcher: CoroutineDispatcher,
    ): RootLockNavigator =
        RootLockSlotNavigator(
            componentContext = componentContext,
            rootGraphProviders = this,
            appLock = appLock,
            lockChildBuilder = lockChildBuilder,
            slotNavigation = slotNavigation,
            mainDispatcher = mainDispatcher,
        )
}
