package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootChildFactory
import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.accounts.di.AccountsAppDependencies
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.add.importing.di.ImportAppDependencies
import by.overpas.mauth.feature.add.importing.di.ImportGraph
import by.overpas.mauth.feature.add.manual.di.AddManualAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import by.overpas.mauth.feature.add.scan.di.ScanAppDependencies
import by.overpas.mauth.feature.add.scan.di.ScanGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import kotlin.reflect.KClass

internal interface AppGraphProviders :
    RootDependencies,
    AccountsAppDependencies,
    AddManualAppDependencies,
    ScanAppDependencies,
    ImportAppDependencies {

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.Accounts::class)
    @SingleIn(AppScope::class)
    fun accountsChildBuilder(): RootChildBuilder =
        RootChildBuilder { componentContext, rootGraphProviders ->
            RootComponent.Child.Accounts(
                component = createGraphFactory<AccountsGraph.Factory>()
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
        RootChildBuilder { componentContext, rootGraphProviders ->
            RootComponent.Child.Import(
                component = createGraphFactory<ImportGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @SingleIn(AppScope::class)
    fun rootChildFactory(
        childBuilders: Map<KClass<*>, RootChildBuilder>,
    ): RootChildFactory<DefaultRootComponent.Config> =
        DefaultRootChildFactory(
            childBuilders = childBuilders,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
