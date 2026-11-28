package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import by.overpas.mauth.core.camera.access.handlers.OnAccessResultHandler
import by.overpas.mauth.core.camera.access.handlers.OnEnterManuallyClickHandler
import by.overpas.mauth.core.camera.access.handlers.OnOpenSettingsClickHandler
import by.overpas.mauth.core.camera.access.handlers.OnScanClickHandler
import by.overpas.mauth.core.camera.access.handlers.OnStepDismissHandler
import by.overpas.mauth.core.camera.access.handlers.OnUseCameraClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
abstract class CameraAccessBindings {

    @Binds
    internal abstract val DefaultCameraAccessComponent.Factory.bind: CameraAccessComponent.Factory

    @Binds
    internal abstract val DefaultCameraAccessRequests.Factory.bind: CameraAccessRequests.Factory

    @Binds
    internal abstract val CameraAccessStore.Factory.bind: CameraAccessStoreFactory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnScanClick::class)
    internal abstract val OnScanClickHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnStepDismiss::class)
    internal abstract val OnStepDismissHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnUseCameraClick::class)
    internal abstract val OnUseCameraClickHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAccessResult::class)
    internal abstract val OnAccessResultHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnOpenSettingsClick::class)
    internal abstract val OnOpenSettingsClickHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnEnterManuallyClick::class)
    internal abstract val OnEnterManuallyClickHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>
}
