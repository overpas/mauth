package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootGraphProviders
import by.overpas.mauth.feature.accounts.AccountsComponent
import com.arkivanov.decompose.ComponentContext

internal class FakeDefaultRootChildFactory(
    private val accountsComponent: AccountsComponent = FakeAccountsComponent(),
) : RootChildFactory<Config> {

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
                component = accountsComponent,
                accountsAddComponent = FakeAccountsAddComponent(),
                accountsImageComponent = FakeAccountsImageComponent(),
                cameraAccessComponent = FakeCameraAccessComponent(),
                confirmationComponent = FakeConfirmationComponent(),
            )

            is Config.Scan -> RootComponent.Child.Scan(
                component = FakeScanComponent(navigator = rootGraphProviders.scanNavigator),
            )

            is Config.Import -> RootComponent.Child.Import(
                component = FakeImportComponent(navigator = rootGraphProviders.importNavigator),
                importScannerComponent = FakeImportScannerComponent(),
                cameraAccessComponent = FakeCameraAccessComponent(),
            )

            is Config.Export -> RootComponent.Child.Export(
                component = FakeExportComponent(navigator = rootGraphProviders.exportNavigator),
            )

            is Config.GoogleDriveSync -> RootComponent.Child.GoogleDriveSync(
                component = FakeGoogleDriveSyncComponent(
                    navigator = rootGraphProviders.googleDriveSyncNavigator,
                ),
                confirmationComponent = FakeConfirmationComponent(),
            )

            is Config.AppLockSettings -> RootComponent.Child.AppLockSettings(
                component = FakeAppLockSettingsComponent(
                    navigator = rootGraphProviders.appLockSettingsNavigator,
                ),
            )
        }

    companion object {

        fun create(): RootChildFactory<Config> =
            FakeDefaultRootChildFactory()
    }
}
