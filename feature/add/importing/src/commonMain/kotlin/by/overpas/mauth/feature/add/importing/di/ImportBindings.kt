package by.overpas.mauth.feature.add.importing.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.add.importing.DefaultImportComponent
import by.overpas.mauth.feature.add.importing.DefaultImportScannerComponent
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.handlers.OnBackClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnCameraAccessGrantedHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnCameraErrorHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnCancelImportClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnCodeReadHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnGoogleClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnImportClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnResumeHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnReviewFoundClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnScanMissingClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnStopScanningHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnTickAllClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnTickClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnTorchAvailabilityChangeHandler
import by.overpas.mauth.feature.add.importing.session.handlers.OnTorchClickHandler
import by.overpas.mauth.feature.add.importing.session.handlers.PrepareReviewHandler
import by.overpas.mauth.feature.add.importing.session.handlers.StopScanningHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias SessionIntentHandler = IntentHandler<State, Message, Action, Label, Intent>

private typealias SessionActionHandler = ActionHandler<State, Message, Action, Label, Action>

@BindingContainer
internal interface ImportBindings {

    @Binds
    val DefaultImportComponent.Factory.bind: ImportComponent.Factory

    @Binds
    val DefaultImportScannerComponent.Factory.bind: ImportScannerComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnGoogleClick::class)
    val OnGoogleClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCameraAccessGranted::class)
    val OnCameraAccessGrantedHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCodeRead::class)
    val OnCodeReadHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTorchClick::class)
    val OnTorchClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTorchAvailabilityChange::class)
    val OnTorchAvailabilityChangeHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCameraError::class)
    val OnCameraErrorHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnResume::class)
    val OnResumeHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnStopScanning::class)
    val OnStopScanningHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnScanMissingClick::class)
    val OnScanMissingClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnReviewFoundClick::class)
    val OnReviewFoundClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCancelImportClick::class)
    val OnCancelImportClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTickClick::class)
    val OnTickClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTickAllClick::class)
    val OnTickAllClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnImportClick::class)
    val OnImportClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Action.PrepareReview::class)
    val PrepareReviewHandler.bind: SessionActionHandler

    @Binds
    @IntoMap
    @ClassKey(Action.StopScanning::class)
    val StopScanningHandler.bind: SessionActionHandler
}
