package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.accounts.di.AccountsRootDependencies

class FakeAccountsRootDependencies(
    override val navigator: AccountsNavigator = FakeAccountsNavigator(),
    override val accountResults: AccountResults = FakeAccountResults(),
) : AccountsRootDependencies
