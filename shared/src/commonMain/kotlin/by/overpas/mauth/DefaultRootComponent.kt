package by.overpas.mauth

import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.core.lock.confirmation.ConfirmationComponent
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.accounts.AccountsAddComponent
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsImageComponent
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.serialization.Serializable

interface RootComponent {

    val stack: Value<ChildStack<*, Child>>

    val lock: Value<ChildSlot<*, LockChild>>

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

    data class LockChild(val component: LockScreenComponent)
}

@Inject
@ContributesBinding(RootScope::class, binding<RootComponent>())
internal class DefaultRootComponent(
    context: ComponentContext,
    rootNavigator: RootNavigator,
    rootLockNavigator: RootLockNavigator,
) : RootComponent,
    ComponentContext by context {

    override val stack: Value<ChildStack<*, RootComponent.Child>> =
        rootNavigator.stack

    override val lock: Value<ChildSlot<*, RootComponent.LockChild>> =
        rootLockNavigator.lock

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

    internal data object LockConfig {

        fun forState(state: AppLockState): LockConfig? =
            takeIf { state != AppLockState.Unlocked }
    }
}
