package by.overpas.mauth.main

import by.overpas.mauth.FakeAccountsAddComponent
import by.overpas.mauth.FakeAccountsComponent
import by.overpas.mauth.FakeAccountsImageComponent
import by.overpas.mauth.FakeAddManualComponent
import by.overpas.mauth.FakeAppLockSettingsComponent
import by.overpas.mauth.FakeCameraAccessComponent
import by.overpas.mauth.FakeConfirmationComponent
import by.overpas.mauth.FakeEditAccountComponent
import by.overpas.mauth.FakeExportComponent
import by.overpas.mauth.FakeGoogleDriveSyncComponent
import by.overpas.mauth.FakeImportComponent
import by.overpas.mauth.FakeImportScannerComponent
import by.overpas.mauth.FakeScanComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import by.overpas.mauth.main.di.MainFlowGraphProviders
import com.arkivanov.decompose.ComponentContext

internal class FakeDefaultMainFlowChildFactory : MainFlowChildFactory<Config> {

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
                component = FakeAccountsComponent(),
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

            is Config.EditAccount -> MainFlowComponent.Child.EditAccount(
                component = FakeEditAccountComponent(
                    navigator = mainFlowGraphProviders.editAccountNavigator,
                ),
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
