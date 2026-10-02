package by.overpas.mauth.feature.otp.di

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import by.overpas.mauth.feature.otp.handlers.OnDeleteClickHandler
import by.overpas.mauth.feature.otp.handlers.OnDeleteConfirmHandler
import by.overpas.mauth.feature.otp.handlers.OnDismissHandler
import by.overpas.mauth.feature.otp.handlers.OnLongClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoMap

@BindingContainer
@ContributesTo(OtpScope::class)
internal interface DeleteOtpBindings {

    @Binds
    @IntoMap
    @ClassKey(Intent.OnLongClick::class)
    val OnLongClickHandler.bind: IntentHandler<State, Message, Nothing, Nothing, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDeleteClick::class)
    val OnDeleteClickHandler.bind: IntentHandler<State, Message, Nothing, Nothing, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDeleteConfirm::class)
    val OnDeleteConfirmHandler.bind: IntentHandler<State, Message, Nothing, Nothing, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDismiss::class)
    val OnDismissHandler.bind: IntentHandler<State, Message, Nothing, Nothing, Intent>
}
