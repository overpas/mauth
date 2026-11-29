package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowGraphProviders
import com.arkivanov.decompose.ComponentContext

internal class FakeDefaultMainFlowChildFactory(
    private val accountsComponent: AccountsComponent = FakeAccountsComponent(),
) : MainFlowChildFactory<Config> {

    override fun create(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child =
        when (config) {
            is Config.AddManual -> MainFlowComponent.Child.AddManual(
                component = FakeAddManualComponent(),
            )

            is Config.Accounts -> MainFlowComponent.Child.Accounts(
                component = accountsComponent,
                accountsAddComponent = FakeAccountsAddComponent(),
                accountsImageComponent = FakeAccountsImageComponent(),
                cameraAccessComponent = FakeCameraAccessComponent(),
                confirmationComponent = FakeConfirmationComponent(),
            )

            is Config.Scan -> MainFlowComponent.Child.Scan(
                component = FakeScanComponent(navigator = mainFlowGraphProviders.scanNavigator),
            )

            is Config.Import -> MainFlowComponent.Child.Import(
                component = FakeImportComponent(navigator = mainFlowGraphProviders.importNavigator),
                importScannerComponent = FakeImportScannerComponent(),
                cameraAccessComponent = FakeCameraAccessComponent(),
            )

            is Config.Export -> MainFlowComponent.Child.Export(
                component = FakeExportComponent(navigator = mainFlowGraphProviders.exportNavigator),
            )

            is Config.GoogleDriveSync -> MainFlowComponent.Child.GoogleDriveSync(
                component = FakeGoogleDriveSyncComponent(
                    navigator = mainFlowGraphProviders.googleDriveSyncNavigator,
                ),
                confirmationComponent = FakeConfirmationComponent(),
            )

            is Config.AppLockSettings -> MainFlowComponent.Child.AppLockSettings(
                component = FakeAppLockSettingsComponent(
                    navigator = mainFlowGraphProviders.appLockSettingsNavigator,
                ),
            )
        }

    companion object {

        fun create(): MainFlowChildFactory<Config> =
            FakeDefaultMainFlowChildFactory()
    }
}
