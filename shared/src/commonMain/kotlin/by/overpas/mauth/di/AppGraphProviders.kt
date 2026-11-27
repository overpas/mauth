package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootChildFactory
import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.accounts.di.AccountsAppDependencies
import by.overpas.mauth.feature.add.importing.di.ImportAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import by.overpas.mauth.feature.add.scan.di.ScanAppDependencies
import by.overpas.mauth.feature.add.scan.di.ScanGraph
import by.overpas.mauth.feature.export.di.ExportAppDependencies
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncAppDependencies
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory

internal interface AppGraphProviders :
    RootDependencies,
    AccountsAppDependencies,
    AddManualAppDependencies,
    ScanAppDependencies,
    ImportAppDependencies,
    ExportAppDependencies,
    GoogleDriveSyncAppDependencies,
    LockAppDependencies {

    @Binds
    val DefaultRootChildFactory.bind: RootChildFactory<DefaultRootComponent.Config>

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.Accounts::class)
    @SingleIn(AppScope::class)
    fun accountsChildBuilder(): RootChildBuilder =
        AccountsChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.AddManual::class)
    @SingleIn(AppScope::class)
    fun addManualChildBuilder(): RootChildBuilder =
        RootChildBuilder { componentContext, rootGraphProviders ->
            RootComponent.Child.AddManual(
                component = createGraphFactory<AddManualGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.Scan::class)
    @SingleIn(AppScope::class)
    fun scanChildBuilder(): RootChildBuilder =
        RootChildBuilder { componentContext, rootGraphProviders ->
            RootComponent.Child.Scan(
                component = createGraphFactory<ScanGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.Import::class)
    @SingleIn(AppScope::class)
    fun importChildBuilder(): RootChildBuilder =
        ImportChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.Export::class)
    @SingleIn(AppScope::class)
    fun exportChildBuilder(): RootChildBuilder =
        ExportChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.GoogleDriveSync::class)
    @SingleIn(AppScope::class)
    fun googleDriveSyncChildBuilder(): RootChildBuilder =
        GoogleDriveSyncChildBuilder(dependencies = this)

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.AppLockSettings::class)
    @SingleIn(AppScope::class)
    fun appLockSettingsChildBuilder(): RootChildBuilder =
        AppLockSettingsChildBuilder(dependencies = this)

    @Provides
    @SingleIn(AppScope::class)
    fun lockChildBuilder(): LockChildBuilder =
        LockScreenChildBuilder(dependencies = this)

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
