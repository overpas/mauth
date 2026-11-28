package by.overpas.mauth.feature.add.scan.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.add.scan.DefaultScanComponent
import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import by.overpas.mauth.feature.add.scan.scan.handlers.OnCameraErrorHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.OnCloseClickHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.OnCodeReadHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.OnEnterManuallyClickHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.OnResumeHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.OnTorchAvailabilityChangeHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.OnTorchClickHandler
import by.overpas.mauth.feature.add.scan.scan.handlers.SaveAccountHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal interface ScanBindings {

    @Binds
    val DefaultScanComponent.Factory.bind: ScanComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCodeRead::class)
    val OnCodeReadHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTorchClick::class)
    val OnTorchClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTorchAvailabilityChange::class)
    val OnTorchAvailabilityChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCameraError::class)
    val OnCameraErrorHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnEnterManuallyClick::class)
    val OnEnterManuallyClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCloseClick::class)
    val OnCloseClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnResume::class)
    val OnResumeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Action.Save::class)
    val SaveAccountHandler.bind: ActionHandler<State, Message, Action, Label, Action>
}
