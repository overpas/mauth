package by.overpas.mauth.feature.accounts.more.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Intent
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Label
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Message
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnAppLockSettingsClickHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnAppLockSettingsClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnAppLockSettingsClick,
    ) {
        dispatch(Message.MenuClosed)
        publish(Label.NavigateToAppLockSettings)
    }
}
