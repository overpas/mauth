package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

fun createImageComponent(
    componentContext: ComponentContext,
    dependencies: FakeAccountsAppDependencies,
): AccountsComponent =
    createGraphFactory<AccountsGraph.Factory>()
        .create(
            dependencies = dependencies,
            rootDependencies = FakeAccountsRootDependencies(),
        )
        .componentFactory
        .create(componentContext)
