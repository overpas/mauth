package by.overpas.mauth.main.di

import by.overpas.mauth.feature.accounts.di.AccountsAppDependencies
import by.overpas.mauth.feature.add.importing.di.ImportAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import by.overpas.mauth.feature.add.scan.di.ScanAppDependencies
import by.overpas.mauth.feature.add.scan.di.ScanGraph
import by.overpas.mauth.feature.edit.di.EditAccountAppDependencies
import by.overpas.mauth.feature.export.di.ExportAppDependencies
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncAppDependencies
import by.overpas.mauth.main.DefaultMainFlowChildFactory
import by.overpas.mauth.main.MainFlowChildFactory
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory

internal interface MainFlowAppGraphProviders :
    MainFlowDependencies,
    AccountsAppDependencies,
    AddManualAppDependencies,
    ScanAppDependencies,
    ImportAppDependencies,
    EditAccountAppDependencies,
    ExportAppDependencies,
    GoogleDriveSyncAppDependencies,
    LockAppDependencies {

    @Binds
    val DefaultMainFlowChildFactory.bind: MainFlowChildFactory<MainFlowNavigationStore.Config>

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.Accounts::class)
    @SingleIn(AppScope::class)
    fun accountsChildBuilder(): MainFlowChildBuilder =
        AccountsChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.AddManual::class)
    @SingleIn(AppScope::class)
    fun addManualChildBuilder(): MainFlowChildBuilder =
        MainFlowChildBuilder { _, componentContext, mainFlowGraphProviders ->
            MainFlowComponent.Child.AddManual(
                component = createGraphFactory<AddManualGraph.Factory>()
                    .create(
                        dependencies = this,
                        flowDependencies = mainFlowGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.Scan::class)
    @SingleIn(AppScope::class)
    fun scanChildBuilder(): MainFlowChildBuilder =
        MainFlowChildBuilder { _, componentContext, mainFlowGraphProviders ->
            MainFlowComponent.Child.Scan(
                component = createGraphFactory<ScanGraph.Factory>()
                    .create(
                        dependencies = this,
                        flowDependencies = mainFlowGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.Import::class)
    @SingleIn(AppScope::class)
    fun importChildBuilder(): MainFlowChildBuilder =
        ImportChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.EditAccount::class)
    @SingleIn(AppScope::class)
    fun editAccountChildBuilder(): MainFlowChildBuilder =
        EditAccountChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.Export::class)
    @SingleIn(AppScope::class)
    fun exportChildBuilder(): MainFlowChildBuilder =
        ExportChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.GoogleDriveSync::class)
    @SingleIn(AppScope::class)
    fun googleDriveSyncChildBuilder(): MainFlowChildBuilder =
        GoogleDriveSyncChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(MainFlowNavigationStore.Config.AppLockSettings::class)
    @SingleIn(AppScope::class)
    fun appLockSettingsChildBuilder(): MainFlowChildBuilder =
        AppLockSettingsChildBuilder(dependencies = this)

    @Provides
    @SingleIn(AppScope::class)
    fun mainFlowDependencies(): MainFlowDependencies =
        this
}
