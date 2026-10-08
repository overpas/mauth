package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext

internal class FakeDefaultRootChildFactory : RootChildFactory<Config> {

    override fun create(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child =
        when (config) {
            is Config.AddManual -> RootComponent.Child.AddManual(
                component = FakeAddManualComponent(),
            )

            is Config.Accounts -> RootComponent.Child.Accounts(
                component = FakeAccountsComponent(),
            )
        }

    companion object {

        fun create(): RootChildFactory<Config> =
            FakeDefaultRootChildFactory()
    }
}
