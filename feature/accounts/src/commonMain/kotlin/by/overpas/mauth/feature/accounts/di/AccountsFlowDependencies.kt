package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.accounts.AccountsNavigator

interface AccountsFlowDependencies {

    val navigator: AccountsNavigator

    val accountResults: AccountResults
}
