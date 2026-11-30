package by.overpas.mauth.main

import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.lock.confirmation.ConfirmationComponent
import by.overpas.mauth.feature.accounts.AccountsAddComponent
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsImageComponent
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.serialization.Serializable

interface MainFlowComponent {

    val stack: Value<ChildStack<*, Child>>

    sealed interface Child {

        class Accounts(
            val component: AccountsComponent,
            val accountsAddComponent: AccountsAddComponent,
            val accountsImageComponent: AccountsImageComponent,
            val cameraAccessComponent: CameraAccessComponent,
            val confirmationComponent: ConfirmationComponent,
        ) : Child

        class AddManual(val component: AddManualComponent) : Child

        class Scan(val component: ScanComponent) : Child

        class Import(
            val component: ImportComponent,
            val importScannerComponent: ImportScannerComponent,
            val cameraAccessComponent: CameraAccessComponent,
        ) : Child

        class Export(val component: ExportComponent) : Child

        class GoogleDriveSync(
            val component: GoogleDriveSyncComponent,
            val confirmationComponent: ConfirmationComponent,
        ) : Child

        class AppLockSettings(val component: AppLockSettingsComponent) : Child
    }
}

@Inject
@ContributesBinding(MainFlowScope::class, binding<MainFlowComponent>())
internal class DefaultMainFlowComponent(
    context: ComponentContext,
    navigationStore: MainFlowNavigationStore,
) : MainFlowComponent,
    ComponentContext by context {

    override val stack: Value<ChildStack<*, MainFlowComponent.Child>> =
        navigationStore.stack

    @Serializable
    internal sealed interface Config {

        @Serializable
        data object Accounts : Config

        @Serializable
        data object AddManual : Config

        @Serializable
        data object Scan : Config

        @Serializable
        data object Import : Config

        @Serializable
        data object Export : Config

        @Serializable
        data object GoogleDriveSync : Config

        @Serializable
        data object AppLockSettings : Config
    }
}
