package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.AccountsStore.Toast
import by.overpas.mauth.feature.accounts.AccountsToast

internal fun SafeCoroutineExecutorScope<State, Message, Action, Label>.showToast(message: AccountsToast) {
    val toast = Toast(id = state.lastToastId + 1, message = message)
    dispatch(Message.ToastShown(toast))
    forward(Action.HideToast(toast.id))
}
