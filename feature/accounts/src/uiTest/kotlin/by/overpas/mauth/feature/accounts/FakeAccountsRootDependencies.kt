package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.di.AccountsRootDependencies

class FakeAccountsRootDependencies(
    override val navigator: AccountsNavigator = FakeAccountsNavigator(),
) : AccountsRootDependencies
